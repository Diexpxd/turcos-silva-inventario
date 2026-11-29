package mx.turcossilva.inventario.service;

import mx.turcossilva.inventario.model.Insumo;
import mx.turcossilva.inventario.model.Movimiento;
import mx.turcossilva.inventario.model.Unidad;
import mx.turcossilva.inventario.repository.InsumoRepository;
import mx.turcossilva.inventario.repository.MovimientoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** Entradas, mermas, existencias y lista de compras (E2 y E5). */
@Service
public class InventarioService {

    private final InsumoRepository insumos;
    private final MovimientoRepository movimientos;
    private final BitacoraService bitacora;

    public InventarioService(InsumoRepository insumos, MovimientoRepository movimientos, BitacoraService bitacora) {
        this.insumos = insumos;
        this.movimientos = movimientos;
        this.bitacora = bitacora;
    }

    /** Entrada capturada en la unidad base del insumo. */
    @Transactional
    public Movimiento registrarEntrada(Long insumoId, BigDecimal cantidad, BigDecimal costo, String usuario) {
        Insumo insumo = buscar(insumoId);
        return entrada(insumo, cantidad, costo, usuario);
    }

    /** Entrada capturada en cualquier unidad compatible, por ejemplo kg para un insumo en g (F2.1). */
    @Transactional
    public Movimiento registrarEntrada(Long insumoId, BigDecimal cantidad, Unidad unidad, BigDecimal costo, String usuario) {
        Insumo insumo = buscar(insumoId);
        return entrada(insumo, aBase(cantidad, unidad, insumo), costo, usuario);
    }

    private Movimiento entrada(Insumo insumo, BigDecimal cantidad, BigDecimal costo, String usuario) {
        Movimiento m = movimientos.save(Movimiento.entrada(insumo, cantidad, costo, usuario));
        bitacora.registrar(usuario, "Entrada", insumo.getNombre() + ": +" + Unidad.formatear(cantidad, insumo.getUnidad())
                + (costo == null ? "" : " por $" + costo));
        return m;
    }

    /**
     * Conteo físico (F2.7): deja la existencia igual a lo contado y guarda la diferencia
     * como ajuste. Si coincide, solo lo anota en la bitácora.
     */
    @Transactional
    public Movimiento registrarConteo(Long insumoId, BigDecimal contado, Unidad unidad, String usuario) {
        Insumo insumo = buscar(insumoId);
        if (contado == null || contado.signum() < 0) {
            throw new IllegalArgumentException("Lo contado no puede ser negativo");
        }
        BigDecimal enBase = contado.signum() == 0 ? BigDecimal.ZERO : unidad.aBase(contado, insumo.getUnidad());
        BigDecimal antes = insumo.getExistencia();
        BigDecimal diferencia = enBase.subtract(antes);
        String detalle = "Conteo físico: había " + Unidad.formatear(antes, insumo.getUnidad())
                + ", se contó " + Unidad.formatear(enBase, insumo.getUnidad());
        bitacora.registrar(usuario, "Conteo", insumo.getNombre() + ". " + detalle);
        if (diferencia.signum() == 0) {
            return null;
        }
        return movimientos.save(Movimiento.ajuste(insumo, diferencia, detalle, usuario));
    }

    @Transactional
    public Movimiento registrarMerma(Long insumoId, BigDecimal cantidad, String motivo, String usuario) {
        Insumo insumo = buscar(insumoId);
        return merma(insumo, cantidad, motivo, usuario);
    }

    @Transactional
    public Movimiento registrarMerma(Long insumoId, BigDecimal cantidad, Unidad unidad, String motivo, String usuario) {
        Insumo insumo = buscar(insumoId);
        return merma(insumo, aBase(cantidad, unidad, insumo), motivo, usuario);
    }

    private Movimiento merma(Insumo insumo, BigDecimal cantidad, String motivo, String usuario) {
        if (cantidad != null && insumo.getExistencia().compareTo(cantidad) < 0) {
            throw new InsumoInsuficienteException(List.of(insumo.getNombre()));
        }
        Movimiento m = movimientos.save(Movimiento.merma(insumo, cantidad, motivo, usuario));
        bitacora.registrar(usuario, "Merma", insumo.getNombre() + ": -" + Unidad.formatear(cantidad, insumo.getUnidad())
                + " (" + motivo + ")");
        return m;
    }

    @Transactional(readOnly = true)
    public List<Insumo> existencias() {
        return insumos.findAllByOrderByNombreAsc();
    }

    /** Existencias filtradas por nombre, sin importar mayúsculas ni acentos (F2.6). */
    @Transactional(readOnly = true)
    public List<Insumo> existencias(String busqueda) {
        if (busqueda == null || busqueda.isBlank()) {
            return existencias();
        }
        String q = normalizar(busqueda);
        return existencias().stream().filter(i -> normalizar(i.getNombre()).contains(q)).toList();
    }

    /** Insumos en o bajo su existencia mínima (F5.1). */
    @Transactional(readOnly = true)
    public List<Insumo> bajoMinimo() {
        return insumos.findAllByOrderByNombreAsc().stream().filter(Insumo::estaBajoMinimo).toList();
    }

    /** Lista de compras sugerida agrupada por proveedor (F5.2). */
    @Transactional(readOnly = true)
    public Map<String, List<Insumo>> listaDeCompras() {
        return bajoMinimo().stream().collect(Collectors.groupingBy(
                i -> i.getProveedor().getNombre(), TreeMap::new, Collectors.toList()));
    }

    static String normalizar(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT).trim();
    }

    private static BigDecimal aBase(BigDecimal cantidad, Unidad unidad, Insumo insumo) {
        if (cantidad == null || cantidad.signum() <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }
        return unidad.aBase(cantidad, insumo.getUnidad());
    }

    private Insumo buscar(Long id) {
        return insumos.findById(id).orElseThrow(() -> new IllegalArgumentException("No existe el insumo " + id));
    }
}

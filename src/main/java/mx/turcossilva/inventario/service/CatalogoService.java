package mx.turcossilva.inventario.service;

import mx.turcossilva.inventario.model.Insumo;
import mx.turcossilva.inventario.model.Proveedor;
import mx.turcossilva.inventario.model.Unidad;
import mx.turcossilva.inventario.repository.InsumoRepository;
import mx.turcossilva.inventario.repository.ProveedorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

/** Catálogo de proveedores e insumos (F2.2, F2.3). Solo lo usa el dueño. */
@Service
public class CatalogoService {

    private final ProveedorRepository proveedores;
    private final InsumoRepository insumos;
    private final BitacoraService bitacora;

    public CatalogoService(ProveedorRepository proveedores, InsumoRepository insumos, BitacoraService bitacora) {
        this.proveedores = proveedores;
        this.insumos = insumos;
        this.bitacora = bitacora;
    }

    @Transactional(readOnly = true)
    public List<Proveedor> proveedores() {
        return proveedores.findAll().stream().sorted(Comparator.comparing(Proveedor::getNombre)).toList();
    }

    @Transactional
    public Proveedor crearProveedor(String nombre, String telefono, String diasEntrega, String quien) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El proveedor necesita un nombre");
        }
        Proveedor p = proveedores.save(new Proveedor(nombre.trim(), limpio(telefono), limpio(diasEntrega)));
        bitacora.registrar(quien, "Alta de proveedor", p.getNombre());
        return p;
    }

    @Transactional
    public Insumo crearInsumo(String nombre, String unidadBase, BigDecimal minimo, Unidad unidadMinimo,
                              Long proveedorId, String quien) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El insumo necesita un nombre");
        }
        String n = nombre.trim();
        if (insumos.findAll().stream().anyMatch(i -> i.getNombre().equalsIgnoreCase(n))) {
            throw new IllegalArgumentException("Ya existe el insumo " + n);
        }
        BigDecimal min = minimo == null ? BigDecimal.ZERO : unidadMinimo.aBase(minimo, unidadBase);
        Insumo i = insumos.save(new Insumo(n, unidadBase, min, proveedor(proveedorId)));
        bitacora.registrar(quien, "Alta de insumo", n + " (mínimo " + i.getMinimoTexto() + ")");
        return i;
    }

    @Transactional
    public void actualizarInsumo(Long id, BigDecimal minimo, Unidad unidadMinimo, Long proveedorId, String quien) {
        Insumo i = insumos.findById(id).orElseThrow(() -> new IllegalArgumentException("No existe el insumo " + id));
        String antes = i.getMinimoTexto() + ", " + i.getProveedor().getNombre();
        i.setMinimo(unidadMinimo.aBase(minimo, i.getUnidad()));
        i.setProveedor(proveedor(proveedorId));
        bitacora.registrar(quien, "Cambio de insumo", i.getNombre() + ": " + antes + " → "
                + i.getMinimoTexto() + ", " + i.getProveedor().getNombre());
    }

    private Proveedor proveedor(Long id) {
        return proveedores.findById(id).orElseThrow(() -> new IllegalArgumentException("Elige un proveedor"));
    }

    private static String limpio(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}

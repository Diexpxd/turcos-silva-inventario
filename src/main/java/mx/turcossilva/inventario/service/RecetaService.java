package mx.turcossilva.inventario.service;

import mx.turcossilva.inventario.model.Insumo;
import mx.turcossilva.inventario.model.Producto;
import mx.turcossilva.inventario.model.Unidad;
import mx.turcossilva.inventario.repository.InsumoRepository;
import mx.turcossilva.inventario.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/** Productos y recetas por tanda (F3.1, F3.2). Solo los edita el dueño. */
@Service
public class RecetaService {

    private final ProductoRepository productos;
    private final InsumoRepository insumos;
    private final BitacoraService bitacora;

    public RecetaService(ProductoRepository productos, InsumoRepository insumos, BitacoraService bitacora) {
        this.productos = productos;
        this.insumos = insumos;
        this.bitacora = bitacora;
    }

    @Transactional(readOnly = true)
    public List<Producto> productos() {
        return productos.findAllByOrderByNombreAsc();
    }

    @Transactional
    public Producto crearProducto(String nombre, int piezasPorTanda, String quien) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El producto necesita un nombre");
        }
        String n = nombre.trim();
        if (productos.findAll().stream().anyMatch(p -> p.getNombre().equalsIgnoreCase(n))) {
            throw new IllegalArgumentException("Ya existe el producto " + n);
        }
        Producto p = productos.save(new Producto(n, piezasPorTanda));
        bitacora.registrar(quien, "Alta de producto", n + " (" + piezasPorTanda + " piezas por tanda)");
        return p;
    }

    @Transactional
    public void cambiarRendimiento(Long productoId, int piezasPorTanda, String quien) {
        Producto p = buscar(productoId);
        p.setPiezasPorTanda(piezasPorTanda);
        bitacora.registrar(quien, "Cambio de receta", p.getNombre() + ": rinde " + piezasPorTanda + " piezas");
    }

    /** Agrega o cambia un insumo de la receta; la cantidad se puede escribir en kg o l. */
    @Transactional
    public void ponerInsumo(Long productoId, Long insumoId, BigDecimal cantidad, Unidad unidad, String quien) {
        Producto p = buscar(productoId);
        Insumo i = insumos.findById(insumoId).orElseThrow(() -> new IllegalArgumentException("Elige un insumo"));
        if (cantidad == null || cantidad.signum() <= 0) {
            throw new IllegalArgumentException("La cantidad de la receta debe ser mayor que cero");
        }
        BigDecimal base = unidad.aBase(cantidad, i.getUnidad());
        p.ponerInsumo(i, base);
        bitacora.registrar(quien, "Cambio de receta", p.getNombre() + ": " + i.getNombre() + " = "
                + Unidad.formatear(base, i.getUnidad()) + " por tanda");
    }

    @Transactional
    public void quitarInsumo(Long productoId, Long lineaId, String quien) {
        Producto p = buscar(productoId);
        if (!p.quitarLinea(lineaId)) {
            throw new IllegalArgumentException("Ese insumo ya no está en la receta");
        }
        bitacora.registrar(quien, "Cambio de receta", p.getNombre() + ": se quitó un insumo");
    }

    private Producto buscar(Long id) {
        return productos.findById(id).orElseThrow(() -> new IllegalArgumentException("No existe el producto " + id));
    }
}

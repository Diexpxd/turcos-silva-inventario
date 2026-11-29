package mx.turcossilva.inventario.service;

import mx.turcossilva.inventario.model.*;
import mx.turcossilva.inventario.repository.MovimientoRepository;
import mx.turcossilva.inventario.repository.ProduccionRepository;
import mx.turcossilva.inventario.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Registra la producción del día y descuenta los insumos según la receta (F3.3).
 * Todo va en una sola transacción: o se descuenta todo o no se descuenta nada.
 */
@Service
public class ProduccionService {

    private final ProductoRepository productos;
    private final ProduccionRepository producciones;
    private final MovimientoRepository movimientos;
    private final BitacoraService bitacora;

    public ProduccionService(ProductoRepository productos, ProduccionRepository producciones,
                             MovimientoRepository movimientos, BitacoraService bitacora) {
        this.productos = productos;
        this.producciones = producciones;
        this.movimientos = movimientos;
        this.bitacora = bitacora;
    }

    @Transactional
    public Produccion registrar(Long productoId, int tandas, String usuario) {
        if (tandas <= 0) {
            throw new IllegalArgumentException("Las tandas deben ser mayores que cero");
        }
        Producto producto = productos.findById(productoId)
                .orElseThrow(() -> new IllegalArgumentException("No existe el producto " + productoId));
        if (producto.getReceta().isEmpty()) {
            throw new IllegalStateException("El producto no tiene receta registrada");
        }

        BigDecimal factor = BigDecimal.valueOf(tandas);
        List<String> faltantes = new ArrayList<>();
        for (RecetaLinea linea : producto.getReceta()) {
            BigDecimal necesario = linea.getCantidadPorTanda().multiply(factor);
            if (linea.getInsumo().getExistencia().compareTo(necesario) < 0) {
                faltantes.add(linea.getInsumo().getNombre());
            }
        }
        if (!faltantes.isEmpty()) {
            throw new InsumoInsuficienteException(faltantes);
        }

        for (RecetaLinea linea : producto.getReceta()) {
            BigDecimal necesario = linea.getCantidadPorTanda().multiply(factor);
            movimientos.save(Movimiento.produccion(linea.getInsumo(), necesario, producto.getNombre(), usuario));
        }
        Produccion hecha = producciones.save(new Produccion(producto, tandas, usuario));
        bitacora.registrar(usuario, "Producción", producto.getNombre() + ": " + tandas + " tanda(s), "
                + hecha.getPiezas() + " piezas");
        return hecha;
    }
}

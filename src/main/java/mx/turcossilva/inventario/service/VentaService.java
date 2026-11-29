package mx.turcossilva.inventario.service;

import mx.turcossilva.inventario.model.Produccion;
import mx.turcossilva.inventario.model.Producto;
import mx.turcossilva.inventario.model.Venta;
import mx.turcossilva.inventario.repository.ProduccionRepository;
import mx.turcossilva.inventario.repository.ProductoRepository;
import mx.turcossilva.inventario.repository.VentaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Ventas al cierre del día (F4.1) y sobrante = producido − vendido (F4.2). */
@Service
public class VentaService {

    /** Una fila del cierre: lo producido, lo vendido y lo que sobró de un producto en un día. */
    public record Cierre(LocalDate fecha, Producto producto, int producido, int vendido) {
        public int sobrante() { return producido - vendido; }
    }

    private final VentaRepository ventas;
    private final ProduccionRepository producciones;
    private final ProductoRepository productos;
    private final BitacoraService bitacora;
    private final Clock reloj;

    public VentaService(VentaRepository ventas, ProduccionRepository producciones, ProductoRepository productos,
                        BitacoraService bitacora, Clock reloj) {
        this.ventas = ventas;
        this.producciones = producciones;
        this.productos = productos;
        this.bitacora = bitacora;
        this.reloj = reloj;
    }

    public LocalDate hoy() {
        return LocalDate.now(reloj);
    }

    /** Guarda las piezas vendidas del día; si ya se habían capturado, las reemplaza. */
    @Transactional
    public Venta registrar(Long productoId, LocalDate fecha, int piezas, String usuario) {
        Producto producto = productos.findById(productoId)
                .orElseThrow(() -> new IllegalArgumentException("No existe el producto " + productoId));
        if (fecha.isAfter(hoy())) {
            throw new IllegalArgumentException("No se pueden capturar ventas de un día futuro");
        }
        int producido = producido(productoId, fecha);
        if (piezas > producido) {
            throw new IllegalArgumentException("Se vendieron " + piezas + " piezas de " + producto.getNombre()
                    + " pero solo se produjeron " + producido + " ese día");
        }
        Venta venta = ventas.findByProductoIdAndFecha(productoId, fecha)
                .map(v -> { v.cambiar(piezas, usuario); return v; })
                .orElseGet(() -> ventas.save(new Venta(producto, fecha, piezas, usuario)));
        bitacora.registrar(usuario, "Venta", producto.getNombre() + " " + fecha + ": " + piezas
                + " vendidas, sobran " + (producido - piezas));
        return venta;
    }

    /** Cierre de un rango de días: una fila por producto y día con producción o venta. */
    @Transactional(readOnly = true)
    public List<Cierre> cierres(LocalDate desde, LocalDate hasta) {
        Map<String, Integer> producido = producciones.findByFechaBetween(desde, hasta).stream()
                .collect(Collectors.groupingBy(p -> clave(p.getFecha(), p.getProducto().getId()),
                        Collectors.summingInt(Produccion::getPiezas)));
        Map<String, Integer> vendido = ventas.findByFechaBetween(desde, hasta).stream()
                .collect(Collectors.groupingBy(v -> clave(v.getFecha(), v.getProducto().getId()),
                        Collectors.summingInt(Venta::getPiezas)));
        List<Cierre> filas = new ArrayList<>();
        for (LocalDate d = desde; !d.isAfter(hasta); d = d.plusDays(1)) {
            for (Producto p : productos.findAllByOrderByNombreAsc()) {
                String k = clave(d, p.getId());
                if (producido.containsKey(k) || vendido.containsKey(k)) {
                    filas.add(new Cierre(d, p, producido.getOrDefault(k, 0), vendido.getOrDefault(k, 0)));
                }
            }
        }
        return filas;
    }

    /** El cierre de un día con todos los productos, aunque no se hayan producido. */
    @Transactional(readOnly = true)
    public List<Cierre> cierreDelDia(LocalDate fecha) {
        Map<Long, Cierre> conDatos = cierres(fecha, fecha).stream()
                .collect(Collectors.toMap(c -> c.producto().getId(), c -> c));
        return productos.findAllByOrderByNombreAsc().stream()
                .map(p -> conDatos.getOrDefault(p.getId(), new Cierre(fecha, p, 0, 0))).toList();
    }

    private int producido(Long productoId, LocalDate fecha) {
        return producciones.findByFechaBetween(fecha, fecha).stream()
                .filter(p -> p.getProducto().getId().equals(productoId)).mapToInt(Produccion::getPiezas).sum();
    }

    private static String clave(LocalDate fecha, Long productoId) {
        return fecha + "#" + productoId;
    }
}

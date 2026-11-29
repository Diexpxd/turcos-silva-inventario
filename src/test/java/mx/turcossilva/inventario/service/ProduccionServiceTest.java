package mx.turcossilva.inventario.service;

import mx.turcossilva.inventario.model.*;
import mx.turcossilva.inventario.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/** Pruebas de integración con base H2 en memoria: producción, descuento y lista de compras. */
@SpringBootTest
@Transactional
class ProduccionServiceTest {

    @Autowired ProveedorRepository proveedores;
    @Autowired InsumoRepository insumos;
    @Autowired ProductoRepository productos;
    @Autowired MovimientoRepository movimientos;
    @Autowired InventarioService inventario;
    @Autowired ProduccionService produccion;

    Insumo harina;
    Insumo azucar;
    Producto pan;

    @BeforeEach
    void preparar() {
        Proveedor prov = proveedores.save(new Proveedor("Proveedor prueba", "0", "lunes"));
        Proveedor otro = proveedores.save(new Proveedor("Otro proveedor", "1", "jueves"));
        harina = insumos.save(new Insumo("Harina", "g", new BigDecimal("1000"), prov));
        azucar = insumos.save(new Insumo("Azúcar", "g", new BigDecimal("500"), otro));
        inventario.registrarEntrada(harina.getId(), new BigDecimal("5000"), new BigDecimal("100"), "prueba");
        inventario.registrarEntrada(azucar.getId(), new BigDecimal("1000"), new BigDecimal("40"), "prueba");

        pan = new Producto("Pan de prueba", 40);
        pan.agregarInsumo(harina, new BigDecimal("2000"));
        pan.agregarInsumo(azucar, new BigDecimal("300"));
        pan = productos.save(pan);
    }

    @Test
    void producirDescuentaLosInsumosDeLaReceta() {
        Produccion p = produccion.registrar(pan.getId(), 2, "empleado");

        assertEquals(80, p.getPiezas());
        assertEquals(0, new BigDecimal("1000").compareTo(insumos.findById(harina.getId()).orElseThrow().getExistencia()));
        assertEquals(0, new BigDecimal("400").compareTo(insumos.findById(azucar.getId()).orElseThrow().getExistencia()));
        assertEquals(4, movimientos.count()); // 2 entradas + 2 descuentos
    }

    @Test
    void siNoAlcanzaNoDescuentaNada() {
        InsumoInsuficienteException e = assertThrows(InsumoInsuficienteException.class,
                () -> produccion.registrar(pan.getId(), 4, "empleado"));

        assertTrue(e.getFaltantes().contains("Harina"));
        assertTrue(e.getFaltantes().contains("Azúcar"));
        assertEquals(0, new BigDecimal("5000").compareTo(insumos.findById(harina.getId()).orElseThrow().getExistencia()));
        assertEquals(2, movimientos.count());
    }

    @Test
    void laListaDeComprasSeAgrupaPorProveedor() {
        produccion.registrar(pan.getId(), 2, "empleado");

        var lista = inventario.listaDeCompras();
        assertEquals(2, lista.size());
        assertEquals("Harina", lista.get("Proveedor prueba").get(0).getNombre());
        assertEquals("Azúcar", lista.get("Otro proveedor").get(0).getNombre());
    }

    @Test
    void noSePuedeMermarMasDeLoQueHay() {
        assertThrows(InsumoInsuficienteException.class,
                () -> inventario.registrarMerma(azucar.getId(), new BigDecimal("2000"), "Se mojó", "empleado"));
    }
}

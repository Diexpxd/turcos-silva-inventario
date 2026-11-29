package mx.turcossilva.inventario.service;

import mx.turcossilva.inventario.model.Insumo;
import mx.turcossilva.inventario.model.Producto;
import mx.turcossilva.inventario.model.Proveedor;
import mx.turcossilva.inventario.model.Unidad;
import mx.turcossilva.inventario.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/** F3.2: captura de la receta por tanda y su uso en la producción. */
@SpringBootTest
@Transactional
class RecetaServiceTest {

    @Autowired RecetaService recetas;
    @Autowired CatalogoService catalogo;
    @Autowired InventarioService inventario;
    @Autowired ProduccionService produccion;
    @Autowired ProductoRepository productos;

    @Test
    void recetaCapturadaEnKilosDescuentaAlProducir() {
        Proveedor p = catalogo.crearProveedor("Proveedor receta", null, null, "dueno");
        Insumo harina = catalogo.crearInsumo("Harina receta", "g", BigDecimal.ZERO, Unidad.G, p.getId(), "dueno");
        inventario.registrarEntrada(harina.getId(), new BigDecimal("10"), Unidad.KG, null, "dueno");

        Producto concha = recetas.crearProducto("Concha prueba", 40, "dueno");
        recetas.ponerInsumo(concha.getId(), harina.getId(), new BigDecimal("2.5"), Unidad.KG, "dueno");
        produccion.registrar(concha.getId(), 2, "empleado");

        assertEquals("5 kg", inventario.existencias("harina receta").getFirst().getExistenciaTexto());
    }

    @Test
    void ponerElMismoInsumoCambiaLaCantidadYQuitarloLoBorra() {
        Proveedor p = catalogo.crearProveedor("Proveedor dos", null, null, "dueno");
        Insumo leche = catalogo.crearInsumo("Leche receta", "ml", BigDecimal.ZERO, Unidad.ML, p.getId(), "dueno");
        Producto bolillo = recetas.crearProducto("Bolillo prueba", 60, "dueno");

        recetas.ponerInsumo(bolillo.getId(), leche.getId(), new BigDecimal("500"), Unidad.ML, "dueno");
        recetas.ponerInsumo(bolillo.getId(), leche.getId(), new BigDecimal("1"), Unidad.L, "dueno");

        Producto guardado = productos.findById(bolillo.getId()).orElseThrow();
        assertEquals(1, guardado.getReceta().size());
        assertEquals("1 l", guardado.getReceta().getFirst().getCantidadTexto());

        productos.flush();
        recetas.quitarInsumo(bolillo.getId(), guardado.getReceta().getFirst().getId(), "dueno");
        assertTrue(productos.findById(bolillo.getId()).orElseThrow().getReceta().isEmpty());
    }

    @Test
    void validaNombreRepetidoYRendimiento() {
        recetas.crearProducto("Dona prueba", 24, "dueno");
        assertThrows(IllegalArgumentException.class, () -> recetas.crearProducto("dona prueba", 24, "dueno"));
        assertThrows(IllegalArgumentException.class, () -> recetas.crearProducto("Cuerno prueba", 0, "dueno"));
    }
}

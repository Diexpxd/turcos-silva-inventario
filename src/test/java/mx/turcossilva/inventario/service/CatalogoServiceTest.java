package mx.turcossilva.inventario.service;

import mx.turcossilva.inventario.model.Insumo;
import mx.turcossilva.inventario.model.Proveedor;
import mx.turcossilva.inventario.model.Unidad;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/** F2.1, F2.2, F2.3 y F2.6: catálogo, compras en kg y búsqueda. */
@SpringBootTest
@Transactional
class CatalogoServiceTest {

    @Autowired CatalogoService catalogo;
    @Autowired InventarioService inventario;

    @Test
    void compraEnKilosSeGuardaEnGramos() {
        Proveedor p = catalogo.crearProveedor("Molino Prueba", null, "lunes", "dueno");
        Insumo harina = catalogo.crearInsumo("Harina integral", "g", new BigDecimal("5"), Unidad.KG, p.getId(), "dueno");
        assertEquals(0, new BigDecimal("5000").compareTo(harina.getMinimo()));

        inventario.registrarEntrada(harina.getId(), new BigDecimal("25"), Unidad.KG, new BigDecimal("450"), "dueno");

        Insumo guardado = inventario.existencias("harina integral").getFirst();
        assertEquals(0, new BigDecimal("25000").compareTo(guardado.getExistencia()));
        assertEquals("25 kg", guardado.getExistenciaTexto());
    }

    @Test
    void rechazaUnidadIncompatibleYNombreRepetido() {
        Proveedor p = catalogo.crearProveedor("Lácteos Prueba", null, null, "dueno");
        Insumo leche = catalogo.crearInsumo("Leche", "ml", BigDecimal.ZERO, Unidad.ML, p.getId(), "dueno");

        assertThrows(IllegalArgumentException.class,
                () -> inventario.registrarEntrada(leche.getId(), BigDecimal.ONE, Unidad.KG, null, "dueno"));
        assertThrows(IllegalArgumentException.class,
                () -> catalogo.crearInsumo("leche", "ml", BigDecimal.ZERO, Unidad.ML, p.getId(), "dueno"));
    }

    @Test
    void buscaSinImportarMayusculasNiAcentos() {
        Proveedor p = catalogo.crearProveedor("Dulces Prueba", null, null, "dueno");
        catalogo.crearInsumo("Azúcar mascabado", "g", BigDecimal.ZERO, Unidad.G, p.getId(), "dueno");

        assertEquals(1, inventario.existencias("AZUCAR masc").size());
        assertTrue(inventario.existencias("zzz").isEmpty());
    }

    @Test
    void actualizaMinimoYProveedor() {
        Proveedor a = catalogo.crearProveedor("Proveedor A", null, null, "dueno");
        Proveedor b = catalogo.crearProveedor("Proveedor B", null, null, "dueno");
        Insumo sal = catalogo.crearInsumo("Sal fina", "g", new BigDecimal("500"), Unidad.G, a.getId(), "dueno");

        catalogo.actualizarInsumo(sal.getId(), new BigDecimal("2"), Unidad.KG, b.getId(), "dueno");

        Insumo cambiado = inventario.existencias("sal fina").getFirst();
        assertEquals(0, new BigDecimal("2000").compareTo(cambiado.getMinimo()));
        assertEquals("Proveedor B", cambiado.getProveedor().getNombre());
    }
}

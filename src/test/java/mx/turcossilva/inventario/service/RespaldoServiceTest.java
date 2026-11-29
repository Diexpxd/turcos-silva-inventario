package mx.turcossilva.inventario.service;

import mx.turcossilva.inventario.model.Unidad;
import mx.turcossilva.inventario.model.Proveedor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** F7.1–F7.3: respaldo, copia a la carpeta de Drive, límite de 30 y restauración. */
@SpringBootTest
@DirtiesContext
class RespaldoServiceTest {

    @TempDir static Path carpeta;
    @TempDir static Path drive;

    @DynamicPropertySource
    static void propiedades(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", () -> "jdbc:h2:mem:respaldos;DB_CLOSE_DELAY=-1");
        r.add("app.respaldo.carpeta", carpeta::toString);
        r.add("app.respaldo.drive", drive::toString);
        r.add("app.respaldo.conservar", () -> "3");
    }

    @Autowired RespaldoService respaldos;
    @Autowired CatalogoService catalogo;
    @Autowired InventarioService inventario;

    @Test
    void restaurarRegresaLosDatosDelRespaldo() {
        Proveedor p = catalogo.crearProveedor("Proveedor respaldo", null, null, "dueno");
        Long id = catalogo.crearInsumo("Harina respaldo", "g", BigDecimal.ZERO, Unidad.G, p.getId(), "dueno").getId();
        inventario.registrarEntrada(id, new BigDecimal("3"), Unidad.KG, null, "dueno");

        String nombre = respaldos.respaldar("dueno");
        assertTrue(Files.exists(carpeta.resolve(nombre)));
        assertTrue(Files.exists(drive.resolve(nombre)), "debe copiarse a la carpeta de Drive");

        inventario.registrarMerma(id, new BigDecimal("2"), Unidad.KG, "prueba", "dueno");
        assertEquals("1 kg", inventario.existencias("harina respaldo").getFirst().getExistenciaTexto());

        respaldos.restaurar(nombre, "dueno");
        assertEquals("3 kg", inventario.existencias("harina respaldo").getFirst().getExistenciaTexto());

        for (int i = 0; i < 4; i++) {
            respaldos.respaldar("dueno");
        }
        assertEquals(3, respaldos.listar().size(), "solo conserva los más recientes");
        assertTrue(respaldos.listar().stream().allMatch(RespaldoService.Archivo::enDrive));
    }

    @Test
    void rechazaNombresQueNoSonRespaldos() {
        assertThrows(IllegalArgumentException.class, () -> respaldos.restaurar("../application.properties", "dueno"));
        assertThrows(IllegalArgumentException.class, () -> respaldos.restaurar("respaldo-20260101-000000000.sql", "dueno"));
    }
}

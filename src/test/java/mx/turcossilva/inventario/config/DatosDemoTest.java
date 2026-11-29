package mx.turcossilva.inventario.config;

import mx.turcossilva.inventario.model.Insumo;
import mx.turcossilva.inventario.service.InventarioService;
import mx.turcossilva.inventario.service.VentaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

/** El perfil demo arranca y deja datos útiles para mostrar cada pantalla. */
@SpringBootTest(properties = {"app.demo.password=demo-prueba-123", "spring.datasource.url=jdbc:h2:mem:demotest"})
@ActiveProfiles("demo")
@DirtiesContext
class DatosDemoTest {

    @Autowired InventarioService inventario;
    @Autowired VentaService ventas;

    @Test
    void cargaInsumosRecetasProduccionYVentas() {
        assertEquals(7, inventario.existencias().size());
        var bajos = inventario.bajoMinimo().stream().map(Insumo::getNombre).toList();
        assertTrue(bajos.containsAll(java.util.List.of("Leche", "Levadura")), bajos.toString());

        var cierre = ventas.cierreDelDia(ventas.hoy());
        assertEquals(3, cierre.size());
        assertEquals(290, cierre.stream().mapToInt(VentaService.Cierre::producido).sum());
        assertEquals(25, cierre.stream().mapToInt(VentaService.Cierre::sobrante).sum());
    }
}

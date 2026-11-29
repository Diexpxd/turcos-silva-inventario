package mx.turcossilva.inventario.service;

import mx.turcossilva.inventario.model.Insumo;
import mx.turcossilva.inventario.model.Producto;
import mx.turcossilva.inventario.model.Proveedor;
import mx.turcossilva.inventario.model.Unidad;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** F4.1 y F4.2: ventas al cierre y sobrante del día. */
@SpringBootTest
@Transactional
class VentaServiceTest {

    @Autowired VentaService ventas;
    @Autowired RecetaService recetas;
    @Autowired CatalogoService catalogo;
    @Autowired InventarioService inventario;
    @Autowired ProduccionService produccion;

    Producto concha;

    @BeforeEach
    void preparar() {
        Proveedor p = catalogo.crearProveedor("Proveedor ventas", null, null, "dueno");
        Insumo harina = catalogo.crearInsumo("Harina ventas", "g", BigDecimal.ZERO, Unidad.G, p.getId(), "dueno");
        inventario.registrarEntrada(harina.getId(), new BigDecimal("20"), Unidad.KG, null, "dueno");
        concha = recetas.crearProducto("Concha ventas", 40, "dueno");
        recetas.ponerInsumo(concha.getId(), harina.getId(), new BigDecimal("2"), Unidad.KG, "dueno");
        produccion.registrar(concha.getId(), 2, "empleado");
    }

    @Test
    void sobranteEsProducidoMenosVendidoYLaCapturaSeCorrige() {
        LocalDate hoy = ventas.hoy();
        ventas.registrar(concha.getId(), hoy, 70, "empleado");
        ventas.registrar(concha.getId(), hoy, 65, "empleado");

        VentaService.Cierre fila = ventas.cierreDelDia(hoy).stream()
                .filter(c -> c.producto().getId().equals(concha.getId())).findFirst().orElseThrow();
        assertEquals(80, fila.producido());
        assertEquals(65, fila.vendido());
        assertEquals(15, fila.sobrante());
        assertEquals(1, ventas.cierres(hoy, hoy).size());
    }

    @Test
    void noSeVendeMasDeLoProducidoNiEnUnDiaFuturo() {
        LocalDate hoy = ventas.hoy();
        assertThrows(IllegalArgumentException.class, () -> ventas.registrar(concha.getId(), hoy, 81, "empleado"));
        assertThrows(IllegalArgumentException.class, () -> ventas.registrar(concha.getId(), hoy, -1, "empleado"));
        assertThrows(IllegalArgumentException.class,
                () -> ventas.registrar(concha.getId(), hoy.plusDays(1), 1, "empleado"));
    }
}

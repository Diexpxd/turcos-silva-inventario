package mx.turcossilva.inventario.service;

import mx.turcossilva.inventario.model.Insumo;
import mx.turcossilva.inventario.model.Movimiento;
import mx.turcossilva.inventario.model.Proveedor;
import mx.turcossilva.inventario.model.TipoMovimiento;
import mx.turcossilva.inventario.model.Unidad;
import mx.turcossilva.inventario.repository.InsumoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/** F2.7 conteo físico y F1.5 bitácora de movimientos. */
@SpringBootTest
@Transactional
class ConteoTest {

    @Autowired InventarioService inventario;
    @Autowired CatalogoService catalogo;
    @Autowired BitacoraService bitacora;
    @Autowired InsumoRepository insumos;

    Insumo azucar;

    @BeforeEach
    void preparar() {
        Proveedor p = catalogo.crearProveedor("Proveedor conteo", null, null, "dueno");
        azucar = catalogo.crearInsumo("Azúcar conteo", "g", BigDecimal.ZERO, Unidad.G, p.getId(), "dueno");
        inventario.registrarEntrada(azucar.getId(), new BigDecimal("5"), Unidad.KG, null, "dueno");
    }

    private BigDecimal existencia() {
        return insumos.findById(azucar.getId()).orElseThrow().getExistencia();
    }

    @Test
    void elConteoDejaLaExistenciaIgualALoContado() {
        Movimiento menos = inventario.registrarConteo(azucar.getId(), new BigDecimal("4.2"), Unidad.KG, "dueno");
        assertEquals(TipoMovimiento.AJUSTE_NEGATIVO, menos.getTipo());
        assertEquals(0, new BigDecimal("800").compareTo(menos.getCantidad()));
        assertEquals(0, new BigDecimal("4200").compareTo(existencia()));
        assertTrue(menos.getMotivo().contains("había 5 kg"));

        Movimiento mas = inventario.registrarConteo(azucar.getId(), new BigDecimal("4500"), Unidad.G, "dueno");
        assertEquals(TipoMovimiento.AJUSTE_POSITIVO, mas.getTipo());
        assertEquals(0, new BigDecimal("4500").compareTo(existencia()));

        assertNull(inventario.registrarConteo(azucar.getId(), new BigDecimal("4.5"), Unidad.KG, "dueno"));
        assertNotNull(inventario.registrarConteo(azucar.getId(), BigDecimal.ZERO, Unidad.KG, "dueno"));
        assertEquals(0, BigDecimal.ZERO.compareTo(existencia()));
        assertThrows(IllegalArgumentException.class,
                () -> inventario.registrarConteo(azucar.getId(), new BigDecimal("-1"), Unidad.KG, "dueno"));
    }

    @Test
    void entradasMermasYConteosQuedanEnLaBitacora() {
        inventario.registrarMerma(azucar.getId(), new BigDecimal("100"), Unidad.G, "Se cayó", "empleado");
        inventario.registrarConteo(azucar.getId(), new BigDecimal("4"), Unidad.KG, "dueno");
        var acciones = bitacora.recientes().stream()
                .filter(b -> b.getDetalle().contains("Azúcar conteo")).map(b -> b.getAccion()).toList();
        assertTrue(acciones.containsAll(java.util.List.of("Entrada", "Merma", "Conteo")), acciones.toString());
    }
}

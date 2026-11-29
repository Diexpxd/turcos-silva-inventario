package mx.turcossilva.inventario.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias de las reglas de existencia, sin base de datos. */
class MovimientoTest {

    private final Proveedor proveedor = new Proveedor("Proveedor prueba", "0", "lunes");

    @Test
    void entradaSumaALaExistencia() {
        Insumo harina = new Insumo("Harina", "g", new BigDecimal("1000"), proveedor);
        Movimiento.entrada(harina, new BigDecimal("2500"), new BigDecimal("50"), "prueba");
        assertEquals(0, new BigDecimal("2500").compareTo(harina.getExistencia()));
    }

    @Test
    void mermaRestaYExigeMotivo() {
        Insumo leche = new Insumo("Leche", "ml", BigDecimal.ZERO, proveedor);
        Movimiento.entrada(leche, new BigDecimal("1000"), null, "prueba");
        Movimiento.merma(leche, new BigDecimal("250"), "Se echó a perder", "prueba");
        assertEquals(0, new BigDecimal("750").compareTo(leche.getExistencia()));
        assertThrows(IllegalArgumentException.class,
                () -> Movimiento.merma(leche, BigDecimal.ONE, " ", "prueba"));
    }

    @Test
    void noAceptaCantidadesCeroONegativas() {
        Insumo azucar = new Insumo("Azúcar", "g", BigDecimal.ZERO, proveedor);
        assertThrows(IllegalArgumentException.class,
                () -> Movimiento.entrada(azucar, BigDecimal.ZERO, null, "prueba"));
        assertThrows(IllegalArgumentException.class,
                () -> Movimiento.entrada(azucar, new BigDecimal("-5"), null, "prueba"));
    }

    @Test
    void detectaInsumoEnElMinimo() {
        Insumo manteca = new Insumo("Manteca", "g", new BigDecimal("500"), proveedor);
        Movimiento.entrada(manteca, new BigDecimal("500"), null, "prueba");
        assertTrue(manteca.estaBajoMinimo());
        Movimiento.entrada(manteca, BigDecimal.ONE, null, "prueba");
        assertFalse(manteca.estaBajoMinimo());
    }
}

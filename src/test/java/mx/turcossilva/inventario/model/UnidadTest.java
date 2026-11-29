package mx.turcossilva.inventario.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/** F2.1: conversión entre unidades y presentación amigable. */
class UnidadTest {

    @Test
    void convierteKilosYLitrosALaUnidadBase() {
        assertEquals(0, new BigDecimal("25000").compareTo(Unidad.KG.aBase(new BigDecimal("25"), "g")));
        assertEquals(0, new BigDecimal("1500").compareTo(Unidad.L.aBase(new BigDecimal("1.5"), "ml")));
        assertEquals(0, new BigDecimal("12").compareTo(Unidad.PZA.aBase(new BigDecimal("12"), "pza")));
    }

    @Test
    void noMezclaPesoConVolumenNiPiezas() {
        assertThrows(IllegalArgumentException.class, () -> Unidad.KG.aBase(BigDecimal.ONE, "ml"));
        assertThrows(IllegalArgumentException.class, () -> Unidad.L.aBase(BigDecimal.ONE, "pza"));
    }

    @Test
    void reconoceElSimboloSinImportarMayusculas() {
        assertEquals(Unidad.KG, Unidad.de("KG"));
        assertThrows(IllegalArgumentException.class, () -> Unidad.de("libras"));
    }

    @Test
    void muestraCantidadesGrandesEnKilosOLitros() {
        assertEquals("25.8 kg", Unidad.formatear(new BigDecimal("25800"), "g"));
        assertEquals("2 l", Unidad.formatear(new BigDecimal("2000"), "ml"));
        assertEquals("850 g", Unidad.formatear(new BigDecimal("850.000"), "g"));
        assertEquals("12 pza", Unidad.formatear(new BigDecimal("12"), "pza"));
    }
}

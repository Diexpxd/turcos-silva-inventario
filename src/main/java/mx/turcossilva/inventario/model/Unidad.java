package mx.turcossilva.inventario.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;

/**
 * Unidades de captura y su conversión a la unidad base (F2.1).
 * La existencia siempre se guarda en g, ml o pza; las compras se pueden capturar en kg o l.
 */
public enum Unidad {
    G("g", "g", BigDecimal.ONE),
    KG("kg", "g", new BigDecimal("1000")),
    ML("ml", "ml", BigDecimal.ONE),
    L("l", "ml", new BigDecimal("1000")),
    PZA("pza", "pza", BigDecimal.ONE);

    public static final List<String> BASES = List.of("g", "ml", "pza");

    private final String simbolo;
    private final String base;
    private final BigDecimal factor;

    Unidad(String simbolo, String base, BigDecimal factor) {
        this.simbolo = simbolo;
        this.base = base;
        this.factor = factor;
    }

    public String getSimbolo() { return simbolo; }
    public String getBase() { return base; }

    public static Unidad de(String simbolo) {
        return Arrays.stream(values()).filter(u -> u.simbolo.equalsIgnoreCase(simbolo == null ? "" : simbolo.trim()))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Unidad desconocida: " + simbolo));
    }

    /** Unidades en las que se puede capturar un insumo que se guarda en la unidad base dada. */
    public static List<Unidad> compatibles(String base) {
        return Arrays.stream(values()).filter(u -> u.base.equals(base)).toList();
    }

    /** Convierte una cantidad capturada en esta unidad a la unidad base del insumo. */
    public BigDecimal aBase(BigDecimal cantidad, String baseDelInsumo) {
        if (!base.equals(baseDelInsumo)) {
            throw new IllegalArgumentException("No se puede convertir " + simbolo + " a " + baseDelInsumo);
        }
        return cantidad.multiply(factor);
    }

    /** Muestra una cantidad guardada en unidad base con la unidad más cómoda: 25 800 g se ve como 25.8 kg. */
    public static String formatear(BigDecimal cantidadBase, String base) {
        if (cantidadBase == null) {
            return "";
        }
        BigDecimal abs = cantidadBase.abs();
        if ((base.equals("g") || base.equals("ml")) && abs.compareTo(new BigDecimal("1000")) >= 0) {
            BigDecimal grande = cantidadBase.divide(new BigDecimal("1000"), 2, RoundingMode.HALF_UP);
            return texto(grande) + (base.equals("g") ? " kg" : " l");
        }
        return texto(cantidadBase.setScale(base.equals("pza") ? 0 : 1, RoundingMode.HALF_UP)) + " " + base;
    }

    private static String texto(BigDecimal n) {
        BigDecimal limpio = n.stripTrailingZeros();
        return (limpio.scale() < 0 ? limpio.setScale(0) : limpio).toPlainString();
    }
}

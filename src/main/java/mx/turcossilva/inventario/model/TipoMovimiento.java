package mx.turcossilva.inventario.model;

public enum TipoMovimiento {
    ENTRADA,
    MERMA,
    PRODUCCION,
    /** Conteo físico con más de lo que decía el sistema (F2.7). */
    AJUSTE_POSITIVO,
    /** Conteo físico con menos de lo que decía el sistema (F2.7). */
    AJUSTE_NEGATIVO;

    public boolean suma() {
        return this == ENTRADA || this == AJUSTE_POSITIVO;
    }
}

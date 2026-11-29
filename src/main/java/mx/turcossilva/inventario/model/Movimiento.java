package mx.turcossilva.inventario.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entrada o salida de un insumo. Es la única forma de cambiar la existencia,
 * así cada cambio queda registrado con quién lo hizo y cuándo (F2.4, F2.5, F1.5).
 */
@Entity
public class Movimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Insumo insumo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoMovimiento tipo;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal cantidad;

    /** Costo total de la compra; solo aplica a entradas. */
    @Column(precision = 12, scale = 2)
    private BigDecimal costo;

    private String motivo;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(nullable = false, length = 40)
    private String usuario;

    protected Movimiento() {
    }

    private Movimiento(Insumo insumo, TipoMovimiento tipo, BigDecimal cantidad, BigDecimal costo,
                       String motivo, String usuario) {
        if (cantidad == null || cantidad.signum() <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }
        this.insumo = insumo;
        this.tipo = tipo;
        this.cantidad = cantidad;
        this.costo = costo;
        this.motivo = motivo;
        this.usuario = usuario;
        this.fecha = LocalDateTime.now();
        if (tipo.suma()) {
            insumo.sumar(cantidad);
        } else {
            insumo.restar(cantidad);
        }
    }

    public static Movimiento entrada(Insumo insumo, BigDecimal cantidad, BigDecimal costo, String usuario) {
        return new Movimiento(insumo, TipoMovimiento.ENTRADA, cantidad, costo, null, usuario);
    }

    public static Movimiento merma(Insumo insumo, BigDecimal cantidad, String motivo, String usuario) {
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("La merma necesita un motivo");
        }
        return new Movimiento(insumo, TipoMovimiento.MERMA, cantidad, null, motivo, usuario);
    }

    /** Ajuste por conteo físico: la diferencia (contado - sistema) define si suma o resta. */
    public static Movimiento ajuste(Insumo insumo, BigDecimal diferencia, String motivo, String usuario) {
        TipoMovimiento tipo = diferencia.signum() > 0 ? TipoMovimiento.AJUSTE_POSITIVO : TipoMovimiento.AJUSTE_NEGATIVO;
        return new Movimiento(insumo, tipo, diferencia.abs(), null, motivo, usuario);
    }

    public static Movimiento produccion(Insumo insumo, BigDecimal cantidad, String producto, String usuario) {
        return new Movimiento(insumo, TipoMovimiento.PRODUCCION, cantidad, null, producto, usuario);
    }

    public Long getId() { return id; }
    public Insumo getInsumo() { return insumo; }
    public TipoMovimiento getTipo() { return tipo; }
    public BigDecimal getCantidad() { return cantidad; }
    public BigDecimal getCosto() { return costo; }
    public String getMotivo() { return motivo; }
    public LocalDateTime getFecha() { return fecha; }
    public String getUsuario() { return usuario; }
}

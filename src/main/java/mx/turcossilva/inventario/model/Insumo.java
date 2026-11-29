package mx.turcossilva.inventario.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

/** Insumo con su existencia actual y su existencia mínima (F2.3, F2.6). */
@Entity
public class Insumo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nombre;

    /** Unidad base en la que se guarda la existencia: g, ml o pza. */
    @Column(nullable = false, length = 10)
    private String unidad;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal existencia = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal minimo = BigDecimal.ZERO;

    @ManyToOne(optional = false)
    private Proveedor proveedor;

    protected Insumo() {
    }

    public Insumo(String nombre, String unidad, BigDecimal minimo, Proveedor proveedor) {
        if (!Unidad.BASES.contains(unidad)) {
            throw new IllegalArgumentException("La unidad base debe ser g, ml o pza");
        }
        if (minimo == null || minimo.signum() < 0) {
            throw new IllegalArgumentException("El mínimo no puede ser negativo");
        }
        this.nombre = nombre;
        this.unidad = unidad;
        this.minimo = minimo;
        this.proveedor = proveedor;
    }

    public boolean estaBajoMinimo() {
        return existencia.compareTo(minimo) <= 0;
    }

    void sumar(BigDecimal cantidad) {
        existencia = existencia.add(cantidad);
    }

    void restar(BigDecimal cantidad) {
        existencia = existencia.subtract(cantidad);
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getUnidad() { return unidad; }
    public BigDecimal getExistencia() { return existencia; }
    public BigDecimal getMinimo() { return minimo; }
    public Proveedor getProveedor() { return proveedor; }

    public String getExistenciaTexto() { return Unidad.formatear(existencia, unidad); }
    public String getMinimoTexto() { return Unidad.formatear(minimo, unidad); }

    public void setMinimo(BigDecimal minimo) {
        if (minimo == null || minimo.signum() < 0) {
            throw new IllegalArgumentException("El mínimo no puede ser negativo");
        }
        this.minimo = minimo;
    }

    public void setProveedor(Proveedor proveedor) { this.proveedor = proveedor; }
}

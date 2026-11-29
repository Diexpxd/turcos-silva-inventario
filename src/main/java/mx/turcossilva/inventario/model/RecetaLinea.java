package mx.turcossilva.inventario.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

/** Un insumo de la receta y la cantidad que lleva por tanda. */
@Entity
public class RecetaLinea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Producto producto;

    @ManyToOne(optional = false)
    private Insumo insumo;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal cantidadPorTanda;

    protected RecetaLinea() {
    }

    RecetaLinea(Producto producto, Insumo insumo, BigDecimal cantidadPorTanda) {
        this.producto = producto;
        this.insumo = insumo;
        setCantidadPorTanda(cantidadPorTanda);
    }

    void setCantidadPorTanda(BigDecimal cantidadPorTanda) {
        if (cantidadPorTanda == null || cantidadPorTanda.signum() <= 0) {
            throw new IllegalArgumentException("La cantidad de la receta debe ser mayor que cero");
        }
        this.cantidadPorTanda = cantidadPorTanda;
    }

    public String getCantidadTexto() { return Unidad.formatear(cantidadPorTanda, insumo.getUnidad()); }

    public Long getId() { return id; }
    public Insumo getInsumo() { return insumo; }
    public BigDecimal getCantidadPorTanda() { return cantidadPorTanda; }
}

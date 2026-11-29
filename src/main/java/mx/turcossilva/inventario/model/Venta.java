package mx.turcossilva.inventario.model;

import jakarta.persistence.*;
import java.time.LocalDate;

/** Piezas vendidas de un producto en un día, capturadas al cierre (F4.1). Una por producto y día. */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"producto_id", "fecha"}))
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Producto producto;

    @Column(nullable = false)
    private LocalDate fecha;

    private int piezas;

    @Column(nullable = false, length = 40)
    private String usuario;

    protected Venta() {
    }

    public Venta(Producto producto, LocalDate fecha, int piezas, String usuario) {
        this.producto = producto;
        this.fecha = fecha;
        cambiar(piezas, usuario);
    }

    public void cambiar(int piezas, String usuario) {
        if (piezas < 0) {
            throw new IllegalArgumentException("Las piezas vendidas no pueden ser negativas");
        }
        this.piezas = piezas;
        this.usuario = usuario;
    }

    public Long getId() { return id; }
    public Producto getProducto() { return producto; }
    public LocalDate getFecha() { return fecha; }
    public int getPiezas() { return piezas; }
    public String getUsuario() { return usuario; }
}

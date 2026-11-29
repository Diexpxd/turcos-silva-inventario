package mx.turcossilva.inventario.model;

import jakarta.persistence.*;
import java.time.LocalDate;

/** Registro de la producción del día (F3.3). */
@Entity
public class Produccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Producto producto;

    private int tandas;

    private int piezas;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false, length = 40)
    private String usuario;

    protected Produccion() {
    }

    public Produccion(Producto producto, int tandas, String usuario) {
        this.producto = producto;
        this.tandas = tandas;
        this.piezas = tandas * producto.getPiezasPorTanda();
        this.fecha = LocalDate.now();
        this.usuario = usuario;
    }

    public Long getId() { return id; }
    public Producto getProducto() { return producto; }
    public int getTandas() { return tandas; }
    public int getPiezas() { return piezas; }
    public LocalDate getFecha() { return fecha; }
    public String getUsuario() { return usuario; }
}

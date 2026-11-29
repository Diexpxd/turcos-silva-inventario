package mx.turcossilva.inventario.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Producto (tipo de pan) con su receta por tanda (F3.1, F3.2). */
@Entity
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nombre;

    /** Piezas que rinde una tanda. */
    private int piezasPorTanda;

    @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<RecetaLinea> receta = new ArrayList<>();

    protected Producto() {
    }

    public Producto(String nombre, int piezasPorTanda) {
        this.nombre = nombre;
        this.piezasPorTanda = piezasPorTanda;
    }

    public void agregarInsumo(Insumo insumo, BigDecimal cantidadPorTanda) {
        receta.add(new RecetaLinea(this, insumo, cantidadPorTanda));
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public int getPiezasPorTanda() { return piezasPorTanda; }
    public List<RecetaLinea> getReceta() { return receta; }
}

package mx.turcossilva.inventario.model;

import jakarta.persistence.*;

/** Proveedor de insumos (F2.2). */
@Entity
public class Proveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nombre;

    private String telefono;

    /** Días en que entrega, por ejemplo "lunes y jueves". */
    private String diasEntrega;

    protected Proveedor() {
    }

    public Proveedor(String nombre, String telefono, String diasEntrega) {
        this.nombre = nombre;
        this.telefono = telefono;
        this.diasEntrega = diasEntrega;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }
    public String getDiasEntrega() { return diasEntrega; }
}

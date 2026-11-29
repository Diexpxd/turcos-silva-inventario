package mx.turcossilva.inventario.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Registro de quién hizo qué y cuándo (F1.5). */
@Entity
public class Bitacora {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(nullable = false, length = 40)
    private String usuario;

    @Column(nullable = false, length = 60)
    private String accion;

    @Column(length = 300)
    private String detalle;

    protected Bitacora() {
    }

    public Bitacora(LocalDateTime fecha, String usuario, String accion, String detalle) {
        this.fecha = fecha;
        this.usuario = usuario;
        this.accion = accion;
        this.detalle = detalle == null || detalle.length() <= 300 ? detalle : detalle.substring(0, 300);
    }

    public Long getId() { return id; }
    public LocalDateTime getFecha() { return fecha; }
    public String getUsuario() { return usuario; }
    public String getAccion() { return accion; }
    public String getDetalle() { return detalle; }
}

package mx.turcossilva.inventario.config;

import mx.turcossilva.inventario.service.InventarioService;
import org.springframework.stereotype.Component;

/** Acceso al servicio desde la carga de datos demo, para que las entradas pasen por la misma regla. */
@Component
public class InventarioServiceHolder {

    private final InventarioService inventario;

    public InventarioServiceHolder(InventarioService inventario) {
        this.inventario = inventario;
    }

    public InventarioService inventario() {
        return inventario;
    }
}

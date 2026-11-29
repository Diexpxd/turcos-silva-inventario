package mx.turcossilva.inventario.service;

import java.util.List;

/** Se lanza cuando la producción dejaría algún insumo en negativo (F3.4). */
public class InsumoInsuficienteException extends RuntimeException {

    private final List<String> faltantes;

    public InsumoInsuficienteException(List<String> faltantes) {
        super("No alcanza: " + String.join(", ", faltantes));
        this.faltantes = List.copyOf(faltantes);
    }

    public List<String> getFaltantes() {
        return faltantes;
    }
}

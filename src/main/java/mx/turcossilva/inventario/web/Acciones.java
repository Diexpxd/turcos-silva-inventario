package mx.turcossilva.inventario.web;

import mx.turcossilva.inventario.service.InsumoInsuficienteException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Ejecuta una acción de un formulario y deja el mensaje de éxito o de error para la siguiente pantalla. */
final class Acciones {

    private Acciones() {
    }

    static String ejecutar(RedirectAttributes msg, Runnable accion, String exito, String destino) {
        try {
            accion.run();
            msg.addFlashAttribute("ok", exito);
        } catch (InsumoInsuficienteException | IllegalArgumentException | IllegalStateException e) {
            msg.addFlashAttribute("error", e.getMessage());
        }
        return destino;
    }
}

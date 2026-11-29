package mx.turcossilva.inventario.web;

import mx.turcossilva.inventario.service.RespaldoService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Respaldos y restauración (F7.1–F7.3). La ruta /respaldos es solo para el dueño. */
@Controller
@RequestMapping("/respaldos")
public class RespaldosController {

    private static final String VOLVER = "redirect:/respaldos";

    private final RespaldoService respaldos;

    public RespaldosController(RespaldoService respaldos) {
        this.respaldos = respaldos;
    }

    @GetMapping
    public String ver(Model model) {
        model.addAttribute("archivos", respaldos.listar());
        return "respaldos";
    }

    @PostMapping
    public String respaldar(Authentication auth, RedirectAttributes msg) {
        return Acciones.ejecutar(msg, () -> respaldos.respaldar(auth.getName()), "Respaldo guardado", VOLVER);
    }

    @PostMapping("/restaurar")
    public String restaurar(@RequestParam String nombre, @RequestParam(defaultValue = "") String confirmacion,
                            Authentication auth, RedirectAttributes msg) {
        return Acciones.ejecutar(msg, () -> {
            if (!"RESTAURAR".equals(confirmacion.trim())) {
                throw new IllegalArgumentException("Para restaurar escribe RESTAURAR en el campo de confirmación");
            }
            respaldos.restaurar(nombre, auth.getName());
        }, "Respaldo " + nombre + " restaurado. Antes se guardó una copia del estado anterior.", VOLVER);
    }
}

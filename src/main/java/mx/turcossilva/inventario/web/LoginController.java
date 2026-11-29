package mx.turcossilva.inventario.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.web.WebAttributes;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Pantalla de inicio de sesión en español, con el motivo del rechazo. */
@Controller
public class LoginController {

    @GetMapping("/login")
    public String login(@RequestParam(required = false) String error,
                        @RequestParam(required = false) String salir,
                        HttpSession session, Model model) {
        if (error != null) {
            Object ex = session.getAttribute(WebAttributes.AUTHENTICATION_EXCEPTION);
            model.addAttribute("error", ex instanceof LockedException
                    ? "Usuario bloqueado por 10 minutos después de 5 intentos fallidos."
                    : "Usuario o contraseña incorrectos.");
        }
        if (salir != null) {
            model.addAttribute("ok", "Sesión cerrada.");
        }
        return "login";
    }
}

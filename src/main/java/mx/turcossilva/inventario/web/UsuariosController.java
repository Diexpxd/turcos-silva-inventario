package mx.turcossilva.inventario.web;

import mx.turcossilva.inventario.model.Rol;
import mx.turcossilva.inventario.service.UsuarioService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Administración de usuarios, solo para el dueño (F1.2). La regla de acceso está en SeguridadConfig. */
@Controller
@RequestMapping("/usuarios")
public class UsuariosController {

    private final UsuarioService usuarios;

    public UsuariosController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("usuarios", usuarios.listar());
        model.addAttribute("roles", Rol.values());
        return "usuarios";
    }

    @PostMapping
    public String crear(@RequestParam String username, @RequestParam String password, @RequestParam Rol rol,
                        Authentication auth, RedirectAttributes msg) {
        return Acciones.ejecutar(msg, () -> usuarios.crear(username, password, rol, auth.getName()),
                "Usuario creado", "redirect:/usuarios");
    }

    @PostMapping("/{id}/password")
    public String password(@PathVariable Long id, @RequestParam String password,
                           Authentication auth, RedirectAttributes msg) {
        return Acciones.ejecutar(msg, () -> usuarios.cambiarPassword(id, password, auth.getName()),
                "Contraseña cambiada", "redirect:/usuarios");
    }

    @PostMapping("/{id}/activo")
    public String activo(@PathVariable Long id, @RequestParam boolean activo,
                         Authentication auth, RedirectAttributes msg) {
        return Acciones.ejecutar(msg, () -> usuarios.cambiarActivo(id, activo, auth.getName()),
                activo ? "Usuario reactivado" : "Usuario dado de baja", "redirect:/usuarios");
    }
}

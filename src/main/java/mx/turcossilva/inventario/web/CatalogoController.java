package mx.turcossilva.inventario.web;

import mx.turcossilva.inventario.model.Unidad;
import mx.turcossilva.inventario.service.CatalogoService;
import mx.turcossilva.inventario.service.InventarioService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

/** Catálogo de insumos y proveedores (F2.2, F2.3). La ruta /catalogo es solo para el dueño. */
@Controller
@RequestMapping("/catalogo")
public class CatalogoController {

    private static final String VOLVER = "redirect:/catalogo";

    private final CatalogoService catalogo;
    private final InventarioService inventario;

    public CatalogoController(CatalogoService catalogo, InventarioService inventario) {
        this.catalogo = catalogo;
        this.inventario = inventario;
    }

    @GetMapping
    public String ver(Model model) {
        model.addAttribute("insumos", inventario.existencias());
        model.addAttribute("proveedores", catalogo.proveedores());
        model.addAttribute("bases", Unidad.BASES);
        model.addAttribute("unidades", Unidad.values());
        return "catalogo";
    }

    @PostMapping("/proveedores")
    public String proveedor(@RequestParam String nombre, @RequestParam(required = false) String telefono,
                            @RequestParam(required = false) String diasEntrega,
                            Authentication auth, RedirectAttributes msg) {
        return Acciones.ejecutar(msg, () -> catalogo.crearProveedor(nombre, telefono, diasEntrega, auth.getName()),
                "Proveedor agregado", VOLVER);
    }

    @PostMapping("/insumos")
    public String insumo(@RequestParam String nombre, @RequestParam String base,
                         @RequestParam(required = false) BigDecimal minimo, @RequestParam String unidadMinimo,
                         @RequestParam Long proveedorId, Authentication auth, RedirectAttributes msg) {
        return Acciones.ejecutar(msg, () -> catalogo.crearInsumo(nombre, base, minimo, Unidad.de(unidadMinimo),
                proveedorId, auth.getName()), "Insumo agregado", VOLVER);
    }

    @PostMapping("/insumos/{id}")
    public String actualizar(@PathVariable Long id, @RequestParam BigDecimal minimo, @RequestParam String unidadMinimo,
                             @RequestParam Long proveedorId, Authentication auth, RedirectAttributes msg) {
        return Acciones.ejecutar(msg, () -> catalogo.actualizarInsumo(id, minimo, Unidad.de(unidadMinimo),
                proveedorId, auth.getName()), "Insumo actualizado", VOLVER);
    }
}

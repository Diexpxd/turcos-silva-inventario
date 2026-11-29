package mx.turcossilva.inventario.web;

import mx.turcossilva.inventario.model.Unidad;
import mx.turcossilva.inventario.service.InventarioService;
import mx.turcossilva.inventario.service.RecetaService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

/** Pantalla de recetas (F3.2). La ruta /recetas es solo para el dueño. */
@Controller
@RequestMapping("/recetas")
public class RecetasController {

    private static final String VOLVER = "redirect:/recetas";

    private final RecetaService recetas;
    private final InventarioService inventario;

    public RecetasController(RecetaService recetas, InventarioService inventario) {
        this.recetas = recetas;
        this.inventario = inventario;
    }

    @GetMapping
    public String ver(Model model) {
        model.addAttribute("productos", recetas.productos());
        model.addAttribute("insumos", inventario.existencias());
        model.addAttribute("unidades", Unidad.values());
        return "recetas";
    }

    @PostMapping
    public String crear(@RequestParam String nombre, @RequestParam int piezasPorTanda,
                        Authentication auth, RedirectAttributes msg) {
        return Acciones.ejecutar(msg, () -> recetas.crearProducto(nombre, piezasPorTanda, auth.getName()),
                "Producto agregado; ahora captura su receta", VOLVER);
    }

    @PostMapping("/{id}/rendimiento")
    public String rendimiento(@PathVariable Long id, @RequestParam int piezasPorTanda,
                              Authentication auth, RedirectAttributes msg) {
        return Acciones.ejecutar(msg, () -> recetas.cambiarRendimiento(id, piezasPorTanda, auth.getName()),
                "Rendimiento actualizado", VOLVER);
    }

    @PostMapping("/{id}/insumos")
    public String ponerInsumo(@PathVariable Long id, @RequestParam Long insumoId, @RequestParam BigDecimal cantidad,
                              @RequestParam String unidad, Authentication auth, RedirectAttributes msg) {
        return Acciones.ejecutar(msg, () -> recetas.ponerInsumo(id, insumoId, cantidad, Unidad.de(unidad), auth.getName()),
                "Receta actualizada", VOLVER);
    }

    @PostMapping("/{id}/insumos/{lineaId}/quitar")
    public String quitar(@PathVariable Long id, @PathVariable Long lineaId,
                         Authentication auth, RedirectAttributes msg) {
        return Acciones.ejecutar(msg, () -> recetas.quitarInsumo(id, lineaId, auth.getName()),
                "Insumo quitado de la receta", VOLVER);
    }
}

package mx.turcossilva.inventario.web;

import mx.turcossilva.inventario.model.Unidad;
import mx.turcossilva.inventario.repository.ProductoRepository;
import mx.turcossilva.inventario.service.InventarioService;
import mx.turcossilva.inventario.service.ProduccionService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
public class InicioController {

    private final InventarioService inventario;
    private final ProduccionService produccion;
    private final ProductoRepository productos;

    public InicioController(InventarioService inventario, ProduccionService produccion, ProductoRepository productos) {
        this.inventario = inventario;
        this.produccion = produccion;
        this.productos = productos;
    }

    @GetMapping("/")
    public String inicio(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("alertas", inventario.bajoMinimo());
        model.addAttribute("insumos", inventario.existencias());
        model.addAttribute("filtrados", inventario.existencias(q));
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("unidades", Unidad.values());
        model.addAttribute("productos", productos.findAll());
        return "inicio";
    }

    @GetMapping("/compras")
    public String compras(Model model) {
        model.addAttribute("lista", inventario.listaDeCompras());
        return "compras";
    }

    @PostMapping("/entradas")
    public String entrada(@RequestParam Long insumoId, @RequestParam BigDecimal cantidad, @RequestParam String unidad,
                          @RequestParam(required = false) BigDecimal costo,
                          Authentication auth, RedirectAttributes msg) {
        return ejecutar(msg, () -> inventario.registrarEntrada(insumoId, cantidad, Unidad.de(unidad), costo, auth.getName()),
                "Entrada registrada");
    }

    @PostMapping("/mermas")
    public String merma(@RequestParam Long insumoId, @RequestParam BigDecimal cantidad, @RequestParam String unidad,
                        @RequestParam String motivo, Authentication auth, RedirectAttributes msg) {
        return ejecutar(msg, () -> inventario.registrarMerma(insumoId, cantidad, Unidad.de(unidad), motivo, auth.getName()),
                "Merma registrada");
    }

    @PostMapping("/produccion")
    public String producir(@RequestParam Long productoId, @RequestParam int tandas,
                           Authentication auth, RedirectAttributes msg) {
        return ejecutar(msg, () -> produccion.registrar(productoId, tandas, auth.getName()),
                "Producción registrada y insumos descontados");
    }

    private String ejecutar(RedirectAttributes msg, Runnable accion, String exito) {
        return Acciones.ejecutar(msg, accion, exito, "redirect:/");
    }
}

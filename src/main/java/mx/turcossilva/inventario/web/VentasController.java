package mx.turcossilva.inventario.web;

import mx.turcossilva.inventario.service.VentaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

/** Cierre del día: ventas y sobrante (F4.1, F4.2). Lo usan el dueño y el empleado. */
@Controller
@RequestMapping("/ventas")
public class VentasController {

    private final VentaService ventas;

    public VentasController(VentaService ventas) {
        this.ventas = ventas;
    }

    @GetMapping
    public String ver(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                      Model model) {
        LocalDate dia = fecha == null ? ventas.hoy() : fecha;
        var filas = ventas.cierreDelDia(dia);
        model.addAttribute("fecha", dia);
        model.addAttribute("hoy", ventas.hoy());
        model.addAttribute("filas", filas);
        model.addAttribute("totalProducido", filas.stream().mapToInt(VentaService.Cierre::producido).sum());
        model.addAttribute("totalVendido", filas.stream().mapToInt(VentaService.Cierre::vendido).sum());
        model.addAttribute("totalSobrante", filas.stream().mapToInt(VentaService.Cierre::sobrante).sum());
        return "ventas";
    }

    @PostMapping
    public String registrar(@RequestParam Long productoId,
                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                            @RequestParam int piezas, Authentication auth, RedirectAttributes msg) {
        return Acciones.ejecutar(msg, () -> ventas.registrar(productoId, fecha, piezas, auth.getName()),
                "Venta guardada", "redirect:/ventas?fecha=" + fecha);
    }
}

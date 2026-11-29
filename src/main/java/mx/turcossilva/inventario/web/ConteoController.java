package mx.turcossilva.inventario.web;

import mx.turcossilva.inventario.model.Unidad;
import mx.turcossilva.inventario.service.BitacoraService;
import mx.turcossilva.inventario.service.InventarioService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Conteo físico (F2.7) y consulta de la bitácora (F1.5). Ambas pantallas son del dueño. */
@Controller
public class ConteoController {

    private final InventarioService inventario;
    private final BitacoraService bitacora;

    public ConteoController(InventarioService inventario, BitacoraService bitacora) {
        this.inventario = inventario;
        this.bitacora = bitacora;
    }

    @GetMapping("/conteo")
    public String conteo(Model model) {
        model.addAttribute("insumos", inventario.existencias());
        model.addAttribute("unidades", Unidad.values());
        return "conteo";
    }

    @PostMapping("/conteo")
    public String contar(@RequestParam Long insumoId, @RequestParam BigDecimal contado, @RequestParam String unidad,
                         Authentication auth, RedirectAttributes msg) {
        return Acciones.ejecutar(msg, () -> inventario.registrarConteo(insumoId, contado, Unidad.de(unidad), auth.getName()),
                "Conteo guardado; la existencia quedó igual a lo contado", "redirect:/conteo");
    }

    @GetMapping("/bitacora")
    public String bitacora(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                           Model model) {
        if (desde == null && hasta == null) {
            model.addAttribute("registros", bitacora.recientes());
        } else {
            LocalDate inicio = desde == null ? hasta : desde;
            LocalDate fin = hasta == null ? desde : hasta;
            if (fin.isBefore(inicio)) {
                model.addAttribute("error", "La fecha final no puede ser anterior a la inicial");
                fin = inicio;
            }
            model.addAttribute("registros", bitacora.entre(inicio, fin));
            model.addAttribute("desde", inicio);
            model.addAttribute("hasta", fin);
        }
        return "bitacora";
    }
}

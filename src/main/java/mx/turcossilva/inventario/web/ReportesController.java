package mx.turcossilva.inventario.web;

import mx.turcossilva.inventario.service.ExcelReportes;
import mx.turcossilva.inventario.service.ReporteService;
import mx.turcossilva.inventario.service.VentaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

/** Reportes y su exportación a Excel (F6.1–F6.4). La ruta /reportes es solo para el dueño. */
@Controller
@RequestMapping("/reportes")
public class ReportesController {

    private final ReporteService reportes;
    private final ExcelReportes excel;
    private final VentaService ventas;

    public ReportesController(ReporteService reportes, ExcelReportes excel, VentaService ventas) {
        this.reportes = reportes;
        this.excel = excel;
        this.ventas = ventas;
    }

    @GetMapping
    public String ver(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                      Model model) {
        LocalDate fin = hasta == null ? ventas.hoy() : hasta;
        LocalDate inicio = desde == null ? fin.minusDays(6) : desde;
        if (fin.isBefore(inicio)) {
            model.addAttribute("error", "La fecha final no puede ser anterior a la inicial");
            inicio = fin;
        }
        var mermas = reportes.mermas(inicio, fin);
        model.addAttribute("desde", inicio);
        model.addAttribute("hasta", fin);
        model.addAttribute("consumo", reportes.consumo(inicio, fin));
        model.addAttribute("cierres", reportes.produccionYVentas(inicio, fin));
        model.addAttribute("mermas", mermas);
        model.addAttribute("costoMermas", ReporteService.totalCosto(mermas));
        return "reportes";
    }

    @GetMapping("/excel")
    public ResponseEntity<byte[]> excel(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        byte[] archivo = excel.generar(desde, hasta);
        String nombre = "reportes-" + desde + "-a-" + hasta + ".xlsx";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(nombre).build().toString())
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(archivo);
    }
}

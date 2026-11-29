package mx.turcossilva.inventario.service;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Exporta los tres reportes a un libro de Excel con una hoja cada uno (F6.4). */
@Service
public class ExcelReportes {

    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final ReporteService reportes;

    public ExcelReportes(ReporteService reportes) {
        this.reportes = reportes;
    }

    public byte[] generar(LocalDate desde, LocalDate hasta) {
        try (Workbook libro = new XSSFWorkbook(); ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            CellStyle titulo = libro.createCellStyle();
            Font negrita = libro.createFont();
            negrita.setBold(true);
            titulo.setFont(negrita);
            String rango = "Del " + desde + " al " + hasta;

            Sheet consumo = hoja(libro, "Consumo", rango, titulo, "Insumo", "Cantidad", "Unidad", "Legible");
            int r = 3;
            for (ReporteService.Consumo c : reportes.consumo(desde, hasta)) {
                Row fila = consumo.createRow(r++);
                fila.createCell(0).setCellValue(c.insumo().getNombre());
                fila.createCell(1).setCellValue(c.cantidad().doubleValue());
                fila.createCell(2).setCellValue(c.insumo().getUnidad());
                fila.createCell(3).setCellValue(c.getTexto());
            }

            Sheet ventas = hoja(libro, "Producción y ventas", rango, titulo, "Fecha", "Producto", "Producido", "Vendido", "Sobrante");
            r = 3;
            for (VentaService.Cierre c : reportes.produccionYVentas(desde, hasta)) {
                Row fila = ventas.createRow(r++);
                fila.createCell(0).setCellValue(c.fecha().toString());
                fila.createCell(1).setCellValue(c.producto().getNombre());
                fila.createCell(2).setCellValue(c.producido());
                fila.createCell(3).setCellValue(c.vendido());
                fila.createCell(4).setCellValue(c.sobrante());
            }

            List<ReporteService.Merma> lista = reportes.mermas(desde, hasta);
            Sheet mermas = hoja(libro, "Merma", rango, titulo, "Fecha", "Insumo", "Cantidad", "Motivo", "Usuario", "Costo");
            r = 3;
            for (ReporteService.Merma m : lista) {
                Row fila = mermas.createRow(r++);
                fila.createCell(0).setCellValue(m.fecha().format(FECHA_HORA));
                fila.createCell(1).setCellValue(m.insumo().getNombre());
                fila.createCell(2).setCellValue(m.getTexto());
                fila.createCell(3).setCellValue(m.motivo());
                fila.createCell(4).setCellValue(m.usuario());
                if (m.costo() != null) {
                    fila.createCell(5).setCellValue(m.costo().doubleValue());
                } else {
                    fila.createCell(5).setCellValue("Sin costo de compra");
                }
            }
            Row total = mermas.createRow(r);
            total.createCell(4).setCellValue("Total");
            total.getCell(4).setCellStyle(titulo);
            total.createCell(5).setCellValue(ReporteService.totalCosto(lista).doubleValue());

            for (Sheet h : List.of(consumo, ventas, mermas)) {
                for (int c = 0; c < 6; c++) {
                    h.autoSizeColumn(c);
                }
            }
            libro.write(salida);
            return salida.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo generar el Excel", e);
        }
    }

    private static Sheet hoja(Workbook libro, String nombre, String rango, CellStyle titulo, String... columnas) {
        Sheet h = libro.createSheet(nombre);
        Row encabezado = h.createRow(0);
        encabezado.createCell(0).setCellValue("Panadería Turcos Silva - " + nombre);
        encabezado.getCell(0).setCellStyle(titulo);
        h.createRow(1).createCell(0).setCellValue(rango);
        Row cols = h.createRow(2);
        for (int i = 0; i < columnas.length; i++) {
            Cell c = cols.createCell(i);
            c.setCellValue(columnas[i]);
            c.setCellStyle(titulo);
        }
        return h;
    }
}

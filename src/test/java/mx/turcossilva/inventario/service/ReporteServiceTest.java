package mx.turcossilva.inventario.service;

import mx.turcossilva.inventario.model.Insumo;
import mx.turcossilva.inventario.model.Producto;
import mx.turcossilva.inventario.model.Proveedor;
import mx.turcossilva.inventario.model.Unidad;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** F6.1–F6.4: consumo, producción y ventas, merma con costo y exportación a Excel. */
@SpringBootTest
@Transactional
class ReporteServiceTest {

    @Autowired ReporteService reportes;
    @Autowired ExcelReportes excel;
    @Autowired VentaService ventas;
    @Autowired RecetaService recetas;
    @Autowired CatalogoService catalogo;
    @Autowired InventarioService inventario;
    @Autowired ProduccionService produccion;

    Insumo harina;
    Producto bolillo;
    LocalDate hoy;

    @BeforeEach
    void preparar() {
        hoy = ventas.hoy();
        Proveedor p = catalogo.crearProveedor("Proveedor reportes", null, null, "dueno");
        harina = catalogo.crearInsumo("Harina reportes", "g", BigDecimal.ZERO, Unidad.G, p.getId(), "dueno");
        // 10 kg por $200 = $0.02 por gramo
        inventario.registrarEntrada(harina.getId(), new BigDecimal("10"), Unidad.KG, new BigDecimal("200"), "dueno");
        bolillo = recetas.crearProducto("Bolillo reportes", 50, "dueno");
        recetas.ponerInsumo(bolillo.getId(), harina.getId(), new BigDecimal("1.5"), Unidad.KG, "dueno");
        produccion.registrar(bolillo.getId(), 2, "empleado");
        ventas.registrar(bolillo.getId(), hoy, 90, "empleado");
        inventario.registrarMerma(harina.getId(), new BigDecimal("500"), Unidad.G, "Se mojó", "empleado");
    }

    @Test
    void consumoProduccionYCostoDeMerma() {
        var consumo = reportes.consumo(hoy, hoy).stream()
                .filter(c -> c.insumo().getId().equals(harina.getId())).findFirst().orElseThrow();
        assertEquals(0, new BigDecimal("3000").compareTo(consumo.cantidad()));
        assertEquals("3 kg", consumo.getTexto());

        var cierre = reportes.produccionYVentas(hoy, hoy).stream()
                .filter(c -> c.producto().getId().equals(bolillo.getId())).findFirst().orElseThrow();
        assertEquals(100, cierre.producido());
        assertEquals(10, cierre.sobrante());

        var merma = reportes.mermas(hoy, hoy).stream()
                .filter(m -> m.insumo().getId().equals(harina.getId())).findFirst().orElseThrow();
        assertEquals(0, new BigDecimal("10.00").compareTo(merma.costo()));
        assertTrue(reportes.consumo(hoy.minusDays(10), hoy.minusDays(5)).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> reportes.mermas(hoy, hoy.minusDays(1)));
    }

    @Test
    void elExcelTraeLasTresHojas() throws Exception {
        byte[] archivo = excel.generar(hoy, hoy);
        try (Workbook libro = new XSSFWorkbook(new ByteArrayInputStream(archivo))) {
            assertEquals(3, libro.getNumberOfSheets());
            assertEquals("Consumo", libro.getSheetAt(0).getSheetName());
            assertEquals("Merma", libro.getSheetAt(2).getSheetName());
            assertTrue(libro.getSheetAt(1).getLastRowNum() >= 3);
        }
    }
}

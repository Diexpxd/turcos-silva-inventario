package mx.turcossilva.inventario.service;

import mx.turcossilva.inventario.model.Insumo;
import mx.turcossilva.inventario.model.Movimiento;
import mx.turcossilva.inventario.model.TipoMovimiento;
import mx.turcossilva.inventario.model.Unidad;
import mx.turcossilva.inventario.repository.MovimientoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/** Reportes por rango de fechas (F6.1–F6.3). */
@Service
public class ReporteService {

    public record Consumo(Insumo insumo, BigDecimal cantidad) {
        public String getTexto() { return Unidad.formatear(cantidad, insumo.getUnidad()); }
    }

    /** costo es null cuando el insumo no tiene compras con costo registrado. */
    public record Merma(LocalDateTime fecha, Insumo insumo, BigDecimal cantidad, String motivo, String usuario,
                        BigDecimal costo) {
        public String getTexto() { return Unidad.formatear(cantidad, insumo.getUnidad()); }
    }

    private final MovimientoRepository movimientos;
    private final VentaService ventas;

    public ReporteService(MovimientoRepository movimientos, VentaService ventas) {
        this.movimientos = movimientos;
        this.ventas = ventas;
    }

    /** F6.1: insumo gastado en producción, sumado por insumo. */
    @Transactional(readOnly = true)
    public List<Consumo> consumo(LocalDate desde, LocalDate hasta) {
        Map<Long, Consumo> suma = new LinkedHashMap<>();
        for (Movimiento m : movimientos(TipoMovimiento.PRODUCCION, desde, hasta)) {
            suma.merge(m.getInsumo().getId(), new Consumo(m.getInsumo(), m.getCantidad()),
                    (a, b) -> new Consumo(a.insumo(), a.cantidad().add(b.cantidad())));
        }
        return suma.values().stream().sorted(Comparator.comparing(c -> c.insumo().getNombre())).toList();
    }

    /** F6.2: producción, ventas y sobrante por producto y día. */
    @Transactional(readOnly = true)
    public List<VentaService.Cierre> produccionYVentas(LocalDate desde, LocalDate hasta) {
        return ventas.cierres(desde, hasta);
    }

    /** F6.3: mermas con su costo, calculado con el costo promedio de las compras del insumo. */
    @Transactional(readOnly = true)
    public List<Merma> mermas(LocalDate desde, LocalDate hasta) {
        Map<Long, Optional<BigDecimal>> promedios = new HashMap<>();
        List<Merma> filas = new ArrayList<>();
        for (Movimiento m : movimientos(TipoMovimiento.MERMA, desde, hasta)) {
            Optional<BigDecimal> unitario = promedios.computeIfAbsent(m.getInsumo().getId(), this::costoPromedio);
            BigDecimal costo = unitario.map(u -> u.multiply(m.getCantidad()).setScale(2, RoundingMode.HALF_UP)).orElse(null);
            filas.add(new Merma(m.getFecha(), m.getInsumo(), m.getCantidad(), m.getMotivo(), m.getUsuario(), costo));
        }
        return filas;
    }

    public static BigDecimal totalCosto(List<Merma> mermas) {
        return mermas.stream().map(Merma::costo).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Costo por unidad base: suma del costo de las compras entre la cantidad comprada con costo. */
    Optional<BigDecimal> costoPromedio(Long insumoId) {
        BigDecimal costo = BigDecimal.ZERO;
        BigDecimal cantidad = BigDecimal.ZERO;
        for (Movimiento e : movimientos.findByInsumoIdAndTipo(insumoId, TipoMovimiento.ENTRADA)) {
            if (e.getCosto() != null) {
                costo = costo.add(e.getCosto());
                cantidad = cantidad.add(e.getCantidad());
            }
        }
        return cantidad.signum() == 0 ? Optional.empty() : Optional.of(costo.divide(cantidad, 6, RoundingMode.HALF_UP));
    }

    private List<Movimiento> movimientos(TipoMovimiento tipo, LocalDate desde, LocalDate hasta) {
        if (hasta.isBefore(desde)) {
            throw new IllegalArgumentException("La fecha final no puede ser anterior a la inicial");
        }
        return movimientos.findByTipoAndFechaBetweenOrderByFechaAsc(tipo, desde.atStartOfDay(),
                hasta.plusDays(1).atStartOfDay().minusNanos(1));
    }
}

package mx.turcossilva.inventario.repository;

import mx.turcossilva.inventario.model.Movimiento;
import mx.turcossilva.inventario.model.TipoMovimiento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {
    List<Movimiento> findByTipoAndFechaBetweenOrderByFechaAsc(TipoMovimiento tipo, LocalDateTime desde, LocalDateTime hasta);

    List<Movimiento> findByInsumoIdAndTipo(Long insumoId, TipoMovimiento tipo);
}

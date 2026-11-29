package mx.turcossilva.inventario.repository;

import mx.turcossilva.inventario.model.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {
}

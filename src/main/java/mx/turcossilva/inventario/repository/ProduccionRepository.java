package mx.turcossilva.inventario.repository;

import mx.turcossilva.inventario.model.Produccion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProduccionRepository extends JpaRepository<Produccion, Long> {
}

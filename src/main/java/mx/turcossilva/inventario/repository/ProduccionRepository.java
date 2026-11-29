package mx.turcossilva.inventario.repository;

import mx.turcossilva.inventario.model.Produccion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ProduccionRepository extends JpaRepository<Produccion, Long> {
    List<Produccion> findByFechaBetween(LocalDate desde, LocalDate hasta);
}

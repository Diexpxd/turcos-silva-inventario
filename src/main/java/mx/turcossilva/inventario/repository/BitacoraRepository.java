package mx.turcossilva.inventario.repository;

import mx.turcossilva.inventario.model.Bitacora;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface BitacoraRepository extends JpaRepository<Bitacora, Long> {

    List<Bitacora> findTop300ByOrderByFechaDescIdDesc();

    List<Bitacora> findByFechaBetweenOrderByFechaDescIdDesc(LocalDateTime desde, LocalDateTime hasta);
}

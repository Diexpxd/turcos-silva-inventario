package mx.turcossilva.inventario.repository;

import mx.turcossilva.inventario.model.Venta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface VentaRepository extends JpaRepository<Venta, Long> {
    Optional<Venta> findByProductoIdAndFecha(Long productoId, LocalDate fecha);

    List<Venta> findByFechaBetween(LocalDate desde, LocalDate hasta);
}

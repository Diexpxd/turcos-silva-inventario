package mx.turcossilva.inventario.repository;

import mx.turcossilva.inventario.model.Insumo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InsumoRepository extends JpaRepository<Insumo, Long> {

    List<Insumo> findAllByOrderByNombreAsc();
}

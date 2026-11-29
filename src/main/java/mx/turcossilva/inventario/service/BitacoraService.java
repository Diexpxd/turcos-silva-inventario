package mx.turcossilva.inventario.service;

import mx.turcossilva.inventario.model.Bitacora;
import mx.turcossilva.inventario.repository.BitacoraRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Guarda en la bitácora cada alta, cambio o baja, con el usuario y la hora (F1.5). */
@Service
public class BitacoraService {

    private final BitacoraRepository repo;
    private final Clock reloj;

    public BitacoraService(BitacoraRepository repo, Clock reloj) {
        this.repo = repo;
        this.reloj = reloj;
    }

    @Transactional
    public void registrar(String usuario, String accion, String detalle) {
        repo.save(new Bitacora(LocalDateTime.now(reloj), usuario, accion, detalle));
    }

    @Transactional(readOnly = true)
    public List<Bitacora> recientes() {
        return repo.findTop300ByOrderByFechaDescIdDesc();
    }

    @Transactional(readOnly = true)
    public List<Bitacora> entre(LocalDate desde, LocalDate hasta) {
        return repo.findByFechaBetweenOrderByFechaDescIdDesc(desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay());
    }
}

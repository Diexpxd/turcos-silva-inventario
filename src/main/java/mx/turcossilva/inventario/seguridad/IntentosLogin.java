package mx.turcossilva.inventario.seguridad;

import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Cuenta los intentos fallidos por usuario y lo bloquea 10 minutos al quinto (F1.4).
 * Al entrar bien se reinicia el contador.
 */
@Component
public class IntentosLogin {

    public static final int MAXIMO = 5;
    public static final Duration BLOQUEO = Duration.ofMinutes(10);

    private record Estado(int fallos, Instant bloqueadoHasta) {
    }

    private final Clock reloj;
    private final Map<String, Estado> estados = new ConcurrentHashMap<>();

    public IntentosLogin(Clock reloj) {
        this.reloj = reloj;
    }

    public void registrarFallo(String usuario) {
        Instant ahora = reloj.instant();
        estados.compute(clave(usuario), (k, e) -> {
            int fallos = (e == null || e.bloqueadoHasta() != null) ? 1 : e.fallos() + 1;
            return fallos >= MAXIMO ? new Estado(0, ahora.plus(BLOQUEO)) : new Estado(fallos, null);
        });
    }

    public void registrarExito(String usuario) {
        estados.remove(clave(usuario));
    }

    public boolean estaBloqueado(String usuario) {
        Estado e = estados.get(clave(usuario));
        return e != null && e.bloqueadoHasta() != null && reloj.instant().isBefore(e.bloqueadoHasta());
    }

    @EventListener
    public void alFallar(AuthenticationFailureBadCredentialsEvent evento) {
        registrarFallo(evento.getAuthentication().getName());
    }

    @EventListener
    public void alEntrar(AuthenticationSuccessEvent evento) {
        registrarExito(evento.getAuthentication().getName());
    }

    private static String clave(String usuario) {
        return usuario == null ? "" : usuario.trim().toLowerCase(Locale.ROOT);
    }
}

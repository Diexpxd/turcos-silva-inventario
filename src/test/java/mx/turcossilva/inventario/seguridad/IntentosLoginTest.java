package mx.turcossilva.inventario.seguridad;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

/** F1.4: bloqueo de 10 minutos al quinto intento fallido. */
class IntentosLoginTest {

    /** Reloj que se puede adelantar a mano. */
    static class RelojManual extends Clock {
        Instant ahora = Instant.parse("2026-12-01T10:00:00Z");

        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return ahora; }
        void avanzar(Duration d) { ahora = ahora.plus(d); }
    }

    @Test
    void bloqueaAlQuintoFalloYDesbloqueaALosDiezMinutos() {
        RelojManual reloj = new RelojManual();
        IntentosLogin intentos = new IntentosLogin(reloj);

        for (int i = 0; i < 4; i++) {
            intentos.registrarFallo("empleado");
        }
        assertFalse(intentos.estaBloqueado("empleado"));

        intentos.registrarFallo("Empleado");
        assertTrue(intentos.estaBloqueado("empleado"));

        reloj.avanzar(Duration.ofMinutes(9));
        assertTrue(intentos.estaBloqueado("empleado"));

        reloj.avanzar(Duration.ofMinutes(1));
        assertFalse(intentos.estaBloqueado("empleado"));
    }

    @Test
    void entrarBienReiniciaElContador() {
        IntentosLogin intentos = new IntentosLogin(new RelojManual());
        for (int i = 0; i < 4; i++) {
            intentos.registrarFallo("dueno");
        }
        intentos.registrarExito("dueno");
        intentos.registrarFallo("dueno");
        assertFalse(intentos.estaBloqueado("dueno"));
    }
}

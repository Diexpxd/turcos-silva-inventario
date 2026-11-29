package mx.turcossilva.inventario.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.Clock;

/** Reloj del sistema (se cambia en las pruebas) y tareas programadas (respaldo diario). */
@Configuration
@EnableScheduling
public class ConfigGeneral {

    @Bean
    Clock reloj() {
        return Clock.systemDefaultZone();
    }
}

package mx.turcossilva.inventario.config;

import mx.turcossilva.inventario.model.Rol;
import mx.turcossilva.inventario.repository.UsuarioRepository;
import mx.turcossilva.inventario.service.UsuarioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Primera instalación: si la base no tiene usuarios, crea al dueño con
 * ADMIN_USUARIO y ADMIN_PASSWORD. Después esas variables se pueden quitar;
 * con usuarios ya creados no hace nada.
 */
@Configuration
@Profile("!demo")
public class PrimerDueno {

    private static final Logger log = LoggerFactory.getLogger(PrimerDueno.class);

    @Bean
    CommandLineRunner crearPrimerDueno(UsuarioRepository usuarios, UsuarioService servicio,
                                       @Value("${app.admin.usuario:dueno}") String usuario,
                                       @Value("${app.admin.password:}") String password) {
        return args -> {
            if (usuarios.count() > 0) {
                return;
            }
            if (password.isBlank()) {
                log.warn("No hay usuarios. Arranca una vez con ADMIN_PASSWORD (mínimo 8 caracteres) para crear al dueño.");
                return;
            }
            servicio.crear(usuario, password, Rol.DUENO, "instalacion");
            log.info("Se creó el usuario dueño '{}'. Ya puedes quitar ADMIN_PASSWORD.", usuario);
        };
    }
}

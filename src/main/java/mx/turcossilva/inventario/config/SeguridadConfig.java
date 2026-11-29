package mx.turcossilva.inventario.config;

import mx.turcossilva.inventario.repository.UsuarioRepository;
import mx.turcossilva.inventario.seguridad.IntentosLogin;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Acceso y seguridad (E1): inicio de sesión, roles validados en el servidor,
 * contraseñas con BCrypt, bloqueo por intentos fallidos y protección CSRF (activa por defecto).
 */
@Configuration
public class SeguridadConfig {

    /** Pantallas que solo puede abrir el dueño. */
    static final String[] SOLO_DUENO = {
            "/compras/**", "/usuarios/**", "/recetas/**", "/catalogo/**", "/reportes/**",
            "/bitacora/**", "/conteo/**", "/respaldos/**"
    };

    @Bean
    SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(a -> a
                .requestMatchers("/css/**", "/img/**", "/login").permitAll()
                .requestMatchers(SOLO_DUENO).hasRole("DUENO")
                .anyRequest().authenticated())
            .formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/", true).permitAll())
            .logout(l -> l.logoutSuccessUrl("/login?salir"));
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService usuarios(UsuarioRepository repo, IntentosLogin intentos) {
        return username -> repo.findByUsername(username)
                .filter(u -> u.isActivo())
                .map(u -> User.withUsername(u.getUsername())
                        .password(u.getPasswordHash())
                        .roles(u.getRol().name())
                        .accountLocked(intentos.estaBloqueado(u.getUsername()))
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException(username));
    }
}

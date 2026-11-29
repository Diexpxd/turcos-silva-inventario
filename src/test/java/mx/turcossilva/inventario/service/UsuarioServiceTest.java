package mx.turcossilva.inventario.service;

import mx.turcossilva.inventario.model.Rol;
import mx.turcossilva.inventario.model.Usuario;
import mx.turcossilva.inventario.repository.BitacoraRepository;
import mx.turcossilva.inventario.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

/** F1.2: alta, baja y cambio de contraseña, con su registro en la bitácora. */
@SpringBootTest
@Transactional
class UsuarioServiceTest {

    @Autowired UsuarioService servicio;
    @Autowired UsuarioRepository usuarios;
    @Autowired BitacoraRepository bitacora;
    @Autowired PasswordEncoder encoder;

    @Test
    void creaUsuarioConContrasenaCifradaYQuedaEnBitacora() {
        Usuario u = servicio.crear("Maria", "segura123", Rol.EMPLEADO, "dueno");

        assertEquals("maria", u.getUsername());
        assertNotEquals("segura123", u.getPasswordHash());
        assertTrue(encoder.matches("segura123", u.getPasswordHash()));
        assertEquals(1, bitacora.count());
    }

    @Test
    void rechazaContrasenaCortaYUsuarioRepetido() {
        assertThrows(IllegalArgumentException.class, () -> servicio.crear("pedro", "corta", Rol.EMPLEADO, "dueno"));
        servicio.crear("pedro", "suficiente1", Rol.EMPLEADO, "dueno");
        assertThrows(IllegalArgumentException.class, () -> servicio.crear("pedro", "suficiente1", Rol.EMPLEADO, "dueno"));
    }

    @Test
    void bajaConservaAlUsuarioYNoPermiteDarseDeBajaASiMismo() {
        Usuario jefe = servicio.crear("jefe", "contrasena1", Rol.DUENO, "sistema");
        Usuario emp = servicio.crear("luis", "contrasena1", Rol.EMPLEADO, "jefe");

        servicio.cambiarActivo(emp.getId(), false, "jefe");
        assertFalse(usuarios.findById(emp.getId()).orElseThrow().isActivo());

        assertThrows(IllegalArgumentException.class, () -> servicio.cambiarActivo(jefe.getId(), false, "jefe"));
    }

    @Test
    void cambiaLaContrasena() {
        Usuario u = servicio.crear("ana", "primera123", Rol.EMPLEADO, "dueno");
        servicio.cambiarPassword(u.getId(), "segunda123", "dueno");
        assertTrue(encoder.matches("segunda123", usuarios.findById(u.getId()).orElseThrow().getPasswordHash()));
        assertThrows(IllegalArgumentException.class, () -> servicio.cambiarPassword(u.getId(), "1234567", "dueno"));
    }
}

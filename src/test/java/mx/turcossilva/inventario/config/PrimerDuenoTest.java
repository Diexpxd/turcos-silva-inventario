package mx.turcossilva.inventario.config;

import mx.turcossilva.inventario.model.Rol;
import mx.turcossilva.inventario.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import static org.junit.jupiter.api.Assertions.*;

/** En una base vacía se crea el dueño con las variables de instalación. */
@SpringBootTest(properties = {"app.admin.usuario=fabrica", "app.admin.password=instalacion-123",
        "spring.datasource.url=jdbc:h2:mem:primerdueno"})
@DirtiesContext
class PrimerDuenoTest {

    @Autowired UsuarioRepository usuarios;

    @Test
    void creaAlDuenoEnLaPrimeraInstalacion() {
        var dueno = usuarios.findByUsername("fabrica").orElseThrow();
        assertEquals(Rol.DUENO, dueno.getRol());
        assertNotEquals("instalacion-123", dueno.getPasswordHash());
    }
}

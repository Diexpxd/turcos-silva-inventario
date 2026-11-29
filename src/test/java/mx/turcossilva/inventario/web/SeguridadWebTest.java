package mx.turcossilva.inventario.web;

import mx.turcossilva.inventario.model.Rol;
import mx.turcossilva.inventario.model.Usuario;
import mx.turcossilva.inventario.repository.UsuarioRepository;
import mx.turcossilva.inventario.seguridad.IntentosLogin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Reglas de acceso validadas en el servidor (F1.3) y bloqueo por intentos (F1.4). */
@SpringBootTest
@AutoConfigureMockMvc
class SeguridadWebTest {

    @Autowired MockMvc mvc;
    @Autowired UsuarioRepository usuarios;
    @Autowired PasswordEncoder encoder;
    @Autowired IntentosLogin intentos;

    @BeforeEach
    void preparar() {
        if (usuarios.findByUsername("cajera").isEmpty()) {
            usuarios.save(new Usuario("cajera", encoder.encode("correcta123"), Rol.EMPLEADO));
        }
        intentos.registrarExito("cajera");
    }

    @Test
    void sinSesionMandaAlLogin() throws Exception {
        mvc.perform(get("/")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = "empleado", roles = "EMPLEADO")
    void empleadoNoEntraAPantallasDelDueno() throws Exception {
        mvc.perform(get("/usuarios")).andExpect(status().isForbidden());
        mvc.perform(get("/compras")).andExpect(status().isForbidden());
        mvc.perform(get("/catalogo")).andExpect(status().isForbidden());
        mvc.perform(get("/recetas")).andExpect(status().isForbidden());
        mvc.perform(get("/respaldos")).andExpect(status().isForbidden());
        mvc.perform(get("/reportes")).andExpect(status().isForbidden());
        mvc.perform(get("/conteo")).andExpect(status().isForbidden());
        mvc.perform(get("/bitacora")).andExpect(status().isForbidden());
        mvc.perform(get("/ventas")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "empleado", roles = "EMPLEADO")
    void empleadoPuedeBuscarEnExistencias() throws Exception {
        mvc.perform(get("/").param("q", "harina")).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Buscar insumo")));
    }

    @Test
    @WithMockUser(username = "dueno", roles = "DUENO")
    void duenoVeUsuarios() throws Exception {
        mvc.perform(get("/usuarios")).andExpect(status().isOk());
        mvc.perform(get("/catalogo")).andExpect(status().isOk());
        mvc.perform(get("/recetas")).andExpect(status().isOk());
        mvc.perform(get("/reportes")).andExpect(status().isOk());
        mvc.perform(get("/conteo")).andExpect(status().isOk());
        mvc.perform(get("/bitacora")).andExpect(status().isOk());
        mvc.perform(get("/bitacora").param("desde", "2026-01-01").param("hasta", "2026-01-31")).andExpect(status().isOk());
        mvc.perform(get("/reportes/excel").param("desde", "2026-01-01").param("hasta", "2026-01-31"))
                .andExpect(status().isOk()).andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString(".xlsx")));
    }

    @Test
    void alQuintoIntentoFallidoQuedaBloqueadoAunqueDespuesUseLaContrasenaCorrecta() throws Exception {
        for (int i = 0; i < IntentosLogin.MAXIMO; i++) {
            mvc.perform(formLogin().user("cajera").password("mala")).andExpect(unauthenticated());
        }
        mvc.perform(formLogin().user("cajera").password("correcta123")).andExpect(unauthenticated());

        intentos.registrarExito("cajera");
        mvc.perform(formLogin().user("cajera").password("correcta123")).andExpect(authenticated());
    }
}

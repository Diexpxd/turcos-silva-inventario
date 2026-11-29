package mx.turcossilva.inventario.service;

import mx.turcossilva.inventario.model.Rol;
import mx.turcossilva.inventario.model.Usuario;
import mx.turcossilva.inventario.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/** Alta, baja y cambio de contraseña de usuarios (F1.2). Solo lo usa el dueño. */
@Service
public class UsuarioService {

    public static final int MINIMO_PASSWORD = 8;

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final BitacoraService bitacora;

    public UsuarioService(UsuarioRepository usuarios, PasswordEncoder encoder, BitacoraService bitacora) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.bitacora = bitacora;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarios.findAll().stream()
                .sorted((a, b) -> a.getUsername().compareToIgnoreCase(b.getUsername())).toList();
    }

    @Transactional
    public Usuario crear(String username, String password, Rol rol, String quien) {
        String nombre = username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
        if (!nombre.matches("[a-z0-9._-]{3,40}")) {
            throw new IllegalArgumentException("El usuario debe tener de 3 a 40 letras, números, punto o guion");
        }
        if (usuarios.findByUsername(nombre).isPresent()) {
            throw new IllegalArgumentException("Ya existe el usuario " + nombre);
        }
        validarPassword(password);
        Usuario u = usuarios.save(new Usuario(nombre, encoder.encode(password), rol));
        bitacora.registrar(quien, "Alta de usuario", nombre + " (" + rol + ")");
        return u;
    }

    @Transactional
    public void cambiarPassword(Long id, String nueva, String quien) {
        validarPassword(nueva);
        Usuario u = buscar(id);
        u.setPasswordHash(encoder.encode(nueva));
        bitacora.registrar(quien, "Cambio de contraseña", u.getUsername());
    }

    @Transactional
    public void cambiarActivo(Long id, boolean activo, String quien) {
        Usuario u = buscar(id);
        if (!activo && u.getUsername().equals(quien)) {
            throw new IllegalArgumentException("No puedes darte de baja a ti mismo");
        }
        u.setActivo(activo);
        bitacora.registrar(quien, activo ? "Reactivación de usuario" : "Baja de usuario", u.getUsername());
    }

    private static void validarPassword(String password) {
        if (password == null || password.length() < MINIMO_PASSWORD) {
            throw new IllegalArgumentException("La contraseña debe tener al menos " + MINIMO_PASSWORD + " caracteres");
        }
    }

    private Usuario buscar(Long id) {
        return usuarios.findById(id).orElseThrow(() -> new IllegalArgumentException("No existe el usuario " + id));
    }
}

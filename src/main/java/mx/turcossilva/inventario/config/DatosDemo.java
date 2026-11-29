package mx.turcossilva.inventario.config;

import mx.turcossilva.inventario.model.*;
import mx.turcossilva.inventario.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

/**
 * Datos de prueba INVENTADOS para el perfil "demo". No son recetas, cantidades
 * ni precios reales del negocio; esos se quedan solo en la base de datos del local.
 */
@Configuration
@Profile("demo")
public class DatosDemo {

    @Bean
    CommandLineRunner cargarDemo(UsuarioRepository usuarios, ProveedorRepository proveedores,
                                 InsumoRepository insumos, ProductoRepository productos,
                                 InventarioServiceHolder holder, PasswordEncoder encoder,
                                 @Value("${app.demo.password}") String password) {
        return args -> {
            if (usuarios.count() > 0) {
                return;
            }
            usuarios.save(new Usuario("dueno", encoder.encode(password), Rol.DUENO));
            usuarios.save(new Usuario("empleado", encoder.encode(password), Rol.EMPLEADO));

            Proveedor harinas = proveedores.save(new Proveedor("Harinas del Norte (ficticio)", "8100000000", "lunes"));
            Proveedor abarrotes = proveedores.save(new Proveedor("Abarrotes Ejemplo (ficticio)", "8100000001", "jueves"));

            Insumo harina = insumos.save(new Insumo("Harina", "g", new BigDecimal("5000"), harinas));
            Insumo azucar = insumos.save(new Insumo("Azúcar", "g", new BigDecimal("2000"), abarrotes));
            Insumo manteca = insumos.save(new Insumo("Manteca", "g", new BigDecimal("1000"), abarrotes));

            holder.inventario().registrarEntrada(harina.getId(), new BigDecimal("20000"), new BigDecimal("400"), "dueno");
            holder.inventario().registrarEntrada(azucar.getId(), new BigDecimal("3000"), new BigDecimal("90"), "dueno");
            holder.inventario().registrarEntrada(manteca.getId(), new BigDecimal("800"), new BigDecimal("60"), "dueno");

            Producto pan = new Producto("Pan de ejemplo", 40);
            pan.agregarInsumo(harina, new BigDecimal("2000"));
            pan.agregarInsumo(azucar, new BigDecimal("300"));
            pan.agregarInsumo(manteca, new BigDecimal("200"));
            productos.save(pan);
        };
    }
}

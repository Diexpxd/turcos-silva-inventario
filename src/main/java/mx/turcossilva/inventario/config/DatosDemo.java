package mx.turcossilva.inventario.config;

import mx.turcossilva.inventario.model.*;
import mx.turcossilva.inventario.repository.UsuarioRepository;
import mx.turcossilva.inventario.service.*;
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
 * Todo pasa por los mismos servicios que usa la aplicación, así que cumple sus reglas
 * y queda en la bitácora.
 */
@Configuration
@Profile("demo")
public class DatosDemo {

    private static final String DUENO = "dueno";
    private static final String EMPLEADO = "empleado";

    @Bean
    CommandLineRunner cargarDemo(UsuarioRepository usuarios, PasswordEncoder encoder,
                                 CatalogoService catalogo, InventarioService inventario, RecetaService recetas,
                                 ProduccionService produccion, VentaService ventas,
                                 @Value("${app.demo.password}") String password) {
        return args -> {
            if (usuarios.count() > 0) {
                return;
            }
            usuarios.save(new Usuario(DUENO, encoder.encode(password), Rol.DUENO));
            usuarios.save(new Usuario(EMPLEADO, encoder.encode(password), Rol.EMPLEADO));

            Proveedor harinas = catalogo.crearProveedor("Harinas del Norte (ficticio)", "8100000000", "lunes", DUENO);
            Proveedor abarrotes = catalogo.crearProveedor("Abarrotes Ejemplo (ficticio)", "8100000001", "jueves", DUENO);
            Proveedor lacteos = catalogo.crearProveedor("Lácteos La Muestra (ficticio)", "8100000002", "martes", DUENO);

            Insumo harina = insumo(catalogo, "Harina de trigo", "g", "10", Unidad.KG, harinas);
            Insumo azucar = insumo(catalogo, "Azúcar", "g", "3", Unidad.KG, abarrotes);
            Insumo manteca = insumo(catalogo, "Manteca vegetal", "g", "2", Unidad.KG, abarrotes);
            Insumo levadura = insumo(catalogo, "Levadura", "g", "250", Unidad.G, harinas);
            Insumo sal = insumo(catalogo, "Sal", "g", "500", Unidad.G, abarrotes);
            Insumo huevo = insumo(catalogo, "Huevo", "pza", "30", Unidad.PZA, lacteos);
            Insumo leche = insumo(catalogo, "Leche", "ml", "5", Unidad.L, lacteos);

            entrada(inventario, harina, "40", Unidad.KG, "760");
            entrada(inventario, azucar, "10", Unidad.KG, "290");
            entrada(inventario, manteca, "5", Unidad.KG, "310");
            entrada(inventario, levadura, "500", Unidad.G, "95");
            entrada(inventario, sal, "2", Unidad.KG, "36");
            entrada(inventario, huevo, "90", Unidad.PZA, "270");
            entrada(inventario, leche, "6", Unidad.L, "150");

            Producto bolillo = recetas.crearProducto("Bolillo", 60, DUENO);
            linea(recetas, bolillo, harina, "3", Unidad.KG);
            linea(recetas, bolillo, levadura, "60", Unidad.G);
            linea(recetas, bolillo, sal, "50", Unidad.G);
            linea(recetas, bolillo, manteca, "100", Unidad.G);

            Producto concha = recetas.crearProducto("Concha", 40, DUENO);
            linea(recetas, concha, harina, "2", Unidad.KG);
            linea(recetas, concha, azucar, "600", Unidad.G);
            linea(recetas, concha, manteca, "400", Unidad.G);
            linea(recetas, concha, huevo, "8", Unidad.PZA);
            linea(recetas, concha, levadura, "40", Unidad.G);

            Producto dona = recetas.crearProducto("Dona glaseada", 30, DUENO);
            linea(recetas, dona, harina, "1.5", Unidad.KG);
            linea(recetas, dona, azucar, "400", Unidad.G);
            linea(recetas, dona, leche, "500", Unidad.ML);
            linea(recetas, dona, huevo, "6", Unidad.PZA);
            linea(recetas, dona, levadura, "30", Unidad.G);

            produccion.registrar(bolillo.getId(), 3, EMPLEADO);
            produccion.registrar(concha.getId(), 2, EMPLEADO);
            produccion.registrar(dona.getId(), 1, EMPLEADO);

            inventario.registrarMerma(leche.getId(), new BigDecimal("1"), Unidad.L, "Se echó a perder", EMPLEADO);
            inventario.registrarMerma(huevo.getId(), new BigDecimal("4"), Unidad.PZA, "Se rompieron", EMPLEADO);

            ventas.registrar(bolillo.getId(), ventas.hoy(), 168, EMPLEADO);
            ventas.registrar(concha.getId(), ventas.hoy(), 71, EMPLEADO);
            ventas.registrar(dona.getId(), ventas.hoy(), 26, EMPLEADO);
        };
    }

    private static Insumo insumo(CatalogoService catalogo, String nombre, String base, String minimo, Unidad unidad,
                                 Proveedor proveedor) {
        return catalogo.crearInsumo(nombre, base, new BigDecimal(minimo), unidad, proveedor.getId(), DUENO);
    }

    private static void entrada(InventarioService inventario, Insumo insumo, String cantidad, Unidad unidad, String costo) {
        inventario.registrarEntrada(insumo.getId(), new BigDecimal(cantidad), unidad, new BigDecimal(costo), DUENO);
    }

    private static void linea(RecetaService recetas, Producto producto, Insumo insumo, String cantidad, Unidad unidad) {
        recetas.ponerInsumo(producto.getId(), insumo.getId(), new BigDecimal(cantidad), unidad, DUENO);
    }
}

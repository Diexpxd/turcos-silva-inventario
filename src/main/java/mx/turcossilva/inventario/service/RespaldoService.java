package mx.turcossilva.inventario.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.nio.file.*;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Respaldo diario de la base (F7.1), copia a la carpeta de Google Drive (F7.2) y restauración (F7.3).
 * Con H2 usa SCRIPT/RUNSCRIPT; con MySQL usa mysqldump y mysql. La contraseña de MySQL se pasa
 * en la variable de entorno MYSQL_PWD del proceso hijo, nunca en la línea de comandos.
 */
@Service
public class RespaldoService {

    private static final Logger log = LoggerFactory.getLogger(RespaldoService.class);
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmssSSS");
    /** Solo se aceptan nombres generados por la app; evita leer archivos fuera de la carpeta. */
    static final Pattern NOMBRE = Pattern.compile("respaldo-\\d{8}-\\d{9}\\.sql");

    public record Archivo(String nombre, long kb, boolean enDrive) {}

    private final JdbcTemplate jdbc;
    private final BitacoraService bitacora;
    private final Clock reloj;
    private final Path carpeta;
    private final String drive;
    private final int conservar;
    private final String url;
    private final String usuarioDb;
    private final String passwordDb;
    private final String mysqldump;
    private final String mysql;

    public RespaldoService(JdbcTemplate jdbc, BitacoraService bitacora, Clock reloj,
                           @Value("${app.respaldo.carpeta:respaldos}") String carpeta,
                           @Value("${app.respaldo.drive:}") String drive,
                           @Value("${app.respaldo.conservar:30}") int conservar,
                           @Value("${spring.datasource.url}") String url,
                           @Value("${spring.datasource.username:}") String usuarioDb,
                           @Value("${spring.datasource.password:}") String passwordDb,
                           @Value("${app.respaldo.mysqldump:mysqldump}") String mysqldump,
                           @Value("${app.respaldo.mysql:mysql}") String mysql) {
        this.jdbc = jdbc;
        this.bitacora = bitacora;
        this.reloj = reloj;
        this.carpeta = Path.of(carpeta).toAbsolutePath().normalize();
        this.drive = drive;
        this.conservar = Math.max(1, conservar);
        this.url = url;
        this.usuarioDb = usuarioDb;
        this.passwordDb = passwordDb;
        this.mysqldump = mysqldump;
        this.mysql = mysql;
    }

    /** Respaldo automático todos los días a las 23:00 (configurable con app.respaldo.cron). */
    @Scheduled(cron = "${app.respaldo.cron:0 0 23 * * *}")
    public void respaldoProgramado() {
        try {
            respaldar("sistema");
        } catch (RuntimeException e) {
            log.error("Falló el respaldo diario", e);
            bitacora.registrar("sistema", "Respaldo fallido", e.getMessage());
        }
    }

    public synchronized String respaldar(String quien) {
        try {
            Files.createDirectories(carpeta);
            LocalDateTime momento = LocalDateTime.now(reloj);
            String nombre = "respaldo-" + momento.format(FORMATO) + ".sql";
            while (Files.exists(carpeta.resolve(nombre))) {
                momento = momento.plusNanos(1_000_000);
                nombre = "respaldo-" + momento.format(FORMATO) + ".sql";
            }
            Path destino = carpeta.resolve(nombre);
            if (esH2()) {
                jdbc.execute("SCRIPT TO '" + rutaSql(destino) + "'");
            } else {
                ejecutar(List.of(mysqldump, "--single-transaction", "--routines", "-h", host(), "-P", puerto(),
                        "-u", usuarioDb, "--result-file=" + destino, baseDeDatos()), null);
            }
            boolean copiado = copiarADrive(destino);
            podar();
            bitacora.registrar(quien, "Respaldo", nombre + (copiado ? " (copiado a Drive)" : ""));
            return nombre;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar el respaldo: " + e.getMessage(), e);
        }
    }

    /** Copia al folder sincronizado de Google Drive; si no está disponible, se intenta en el siguiente respaldo. */
    boolean copiarADrive(Path archivo) {
        if (drive == null || drive.isBlank()) {
            return false;
        }
        Path destino = Path.of(drive);
        if (!Files.isDirectory(destino)) {
            log.warn("La carpeta de Drive {} no está disponible; el respaldo queda solo en la PC", destino);
            return false;
        }
        try {
            Files.copy(archivo, destino.resolve(archivo.getFileName()), StandardCopyOption.REPLACE_EXISTING);
            for (Archivo a : listar()) {
                Path pendiente = destino.resolve(a.nombre());
                if (!Files.exists(pendiente)) {
                    Files.copy(carpeta.resolve(a.nombre()), pendiente);
                }
            }
            return true;
        } catch (IOException e) {
            log.warn("No se pudo copiar a Drive: {}", e.getMessage());
            return false;
        }
    }

    public List<Archivo> listar() {
        if (!Files.isDirectory(carpeta)) {
            return List.of();
        }
        try (Stream<Path> s = Files.list(carpeta)) {
            List<Archivo> lista = new ArrayList<>();
            for (Path p : s.filter(p -> NOMBRE.matcher(p.getFileName().toString()).matches())
                    .sorted(Comparator.comparing(Path::getFileName).reversed()).toList()) {
                boolean enDrive = drive != null && !drive.isBlank() && Files.exists(Path.of(drive).resolve(p.getFileName()));
                lista.add(new Archivo(p.getFileName().toString(), Math.max(1, Files.size(p) / 1024), enDrive));
            }
            return lista;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer la carpeta de respaldos", e);
        }
    }

    /** Reemplaza todos los datos por los del respaldo elegido. Antes guarda un respaldo del estado actual. */
    public synchronized void restaurar(String nombre, String quien) {
        if (nombre == null || !NOMBRE.matcher(nombre).matches()) {
            throw new IllegalArgumentException("Respaldo no válido");
        }
        Path archivo = carpeta.resolve(nombre).normalize();
        if (!archivo.startsWith(carpeta) || !Files.isRegularFile(archivo)) {
            throw new IllegalArgumentException("No existe el respaldo " + nombre);
        }
        String previo = respaldar(quien);
        if (esH2()) {
            jdbc.execute("DROP ALL OBJECTS");
            jdbc.execute("RUNSCRIPT FROM '" + rutaSql(archivo) + "'");
        } else {
            ejecutar(List.of(mysql, "-h", host(), "-P", puerto(), "-u", usuarioDb, baseDeDatos()), archivo);
        }
        bitacora.registrar(quien, "Restauración", nombre + " (antes se guardó " + previo + ")");
    }

    private void podar() throws IOException {
        List<Archivo> lista = listar();
        for (Archivo viejo : lista.subList(Math.min(conservar, lista.size()), lista.size())) {
            Files.deleteIfExists(carpeta.resolve(viejo.nombre()));
        }
    }

    private void ejecutar(List<String> comando, Path entrada) {
        ProcessBuilder pb = new ProcessBuilder(comando).redirectErrorStream(true);
        pb.environment().put("MYSQL_PWD", passwordDb == null ? "" : passwordDb);
        if (entrada != null) {
            pb.redirectInput(entrada.toFile());
        }
        try {
            Process p = pb.start();
            String salida = new String(p.getInputStream().readAllBytes());
            if (!p.waitFor(10, TimeUnit.MINUTES) || p.exitValue() != 0) {
                throw new IllegalStateException("El comando " + comando.getFirst() + " falló: " + salida.trim());
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se encontró " + comando.getFirst() + "; revisa app.respaldo.mysqldump", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Respaldo interrumpido", e);
        }
    }

    private boolean esH2() {
        return url.startsWith("jdbc:h2:");
    }

    private URI uriMysql() {
        return URI.create(url.substring("jdbc:".length()));
    }

    private String host() {
        return uriMysql().getHost();
    }

    private String puerto() {
        int p = uriMysql().getPort();
        return String.valueOf(p == -1 ? 3306 : p);
    }

    private String baseDeDatos() {
        return uriMysql().getPath().replaceFirst("^/", "");
    }

    private static String rutaSql(Path p) {
        return p.toString().replace("\\", "/").replace("'", "''");
    }
}

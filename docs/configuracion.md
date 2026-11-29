# Configuración

Toda la configuración está en `src/main/resources/application.properties` y cada valor sensible se toma de una variable de entorno. Así el mismo JAR sirve para desarrollo, el local y la nube, y ninguna contraseña queda en el repositorio.

Cualquier propiedad también se puede pasar al arrancar: `java -jar inventario.jar --server.port=9090`.

## Variables de entorno

| Variable | Propiedad | Predeterminado | Descripción |
|---|---|---|---|
| `DB_URL` | `spring.datasource.url` | `jdbc:mysql://localhost:3306/turcos_silva` | URL JDBC de MySQL |
| `DB_USER` | `spring.datasource.username` | `turcos_app` | Usuario de MySQL |
| `DB_PASSWORD` | `spring.datasource.password` | vacío | Contraseña de MySQL |
| `ADMIN_USUARIO` | `app.admin.usuario` | `dueno` | Nombre del primer dueño |
| `ADMIN_PASSWORD` | `app.admin.password` | vacío | Si la base no tiene usuarios, crea al dueño con esta contraseña (mínimo 8). Quítala después. |
| `RESPALDO_CARPETA` | `app.respaldo.carpeta` | `respaldos` | Carpeta de los respaldos `.sql` |
| `RESPALDO_DRIVE` | `app.respaldo.drive` | vacío | Carpeta sincronizada con Google Drive; vacío = sin copia |
| `SERVER_PORT` | `server.port` | `8080` | Puerto web |

## Otras propiedades

| Propiedad | Valor | Descripción |
|---|---|---|
| `server.servlet.session.timeout` | `15m` | Cierra la sesión tras 15 minutos sin uso |
| `app.respaldo.cron` | `0 0 23 * * *` | Hora del respaldo automático (segundo minuto hora día mes día-semana): todos los días a las 23:00 |
| `app.respaldo.conservar` | `30` | Cuántos respaldos se guardan; los más viejos se borran |
| `app.respaldo.mysqldump` | `mysqldump` | Ruta de `mysqldump` si no está en el `PATH` |
| `app.respaldo.mysql` | `mysql` | Ruta del cliente `mysql`, usado al restaurar |
| `spring.jpa.hibernate.ddl-auto` | `update` | Crea y actualiza las tablas al arrancar |

## Perfiles

| Perfil | Cómo se activa | Qué hace |
|---|---|---|
| (ninguno) | predeterminado | Producción con MySQL |
| `demo` | `--spring.profiles.active=demo --app.demo.password=...` | H2 en memoria con datos inventados y usuarios `dueno` y `empleado` |
| pruebas | automático en `./mvnw test` | H2 en memoria (`src/test/resources/application.properties`) |

## Reglas fijas del negocio

Estas reglas están en el código y se cambian con un pull request:

- Contraseñas de 8 caracteres como mínimo.
- 5 intentos fallidos bloquean al usuario 10 minutos.
- Rutas solo del dueño: `/compras`, `/usuarios`, `/recetas`, `/catalogo`, `/conteo`, `/reportes`, `/bitacora` y `/respaldos`.
- Unidades base: g, ml y pza. Se aceptan kg y l y se convierten.

# Instalación

Esta guía cubre tres escenarios: el ambiente de desarrollo, las pruebas manuales con datos inventados y la instalación de producción (en la PC del local o en la nube).

## Requisitos

| Componente | Versión | Notas |
|---|---|---|
| Java | 21 (JDK para desarrollar, JRE basta para producción) | [Eclipse Temurin 21](https://adoptium.net/temurin/releases/?version=21) |
| MySQL Server | 8.0 o superior | [MySQL Community](https://dev.mysql.com/downloads/mysql/). Incluye `mysqldump` y `mysql`, que usan los respaldos |
| Git | cualquiera reciente | Solo para desarrollo |
| Maven | no se instala | El proyecto trae `./mvnw` (Windows: `mvnw.cmd`) |
| Google Drive para escritorio | opcional | Para la copia de respaldos en la nube |

Hardware mínimo: 2 núcleos, 4 GB de RAM y 1 GB libre en disco. Funciona en Windows 10/11 y Linux.

Comprueba Java con:

```bash
java -version   # debe decir 21
```

## 1. Ambiente de desarrollo

```bash
git clone https://github.com/Diexpxd/turcos-silva-inventario.git
cd turcos-silva-inventario
git checkout develop
./mvnw test
```

Las pruebas usan H2 en memoria, así que no necesitas MySQL para desarrollar. Para abrir el proyecto en un IDE (IntelliJ IDEA, VS Code con Extension Pack for Java o Eclipse) impórtalo como proyecto Maven y usa el JDK 21.

Para correr la app desde el código con datos de demo:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo -Dspring-boot.run.arguments=--app.demo.password=demo1234
```

## Pruebas manuales (modo demo)

El perfil `demo` usa H2 en memoria y carga datos **inventados**: 3 proveedores, 7 insumos, 3 recetas, la producción y las ventas del día. Todo se borra al cerrar la app.

Con el JAR publicado:

```bash
java -jar inventario-1.0.0-rc.1.jar --spring.profiles.active=demo --app.demo.password=demo1234
```

Abre http://localhost:8080 y entra con:

| Usuario | Rol | Contraseña |
|---|---|---|
| `dueno` | Dueño (administrador) | la que pasaste en `--app.demo.password` |
| `empleado` | Empleado | la misma |

Lista de comprobación sugerida:

1. Como `empleado`: busca "harina", registra una entrada en kg, una merma con motivo, una tanda de producción y captura ventas en **Cierre del día**.
2. Intenta producir más de lo que alcanza: debe avisar qué insumo falta y no descontar nada.
3. Como `empleado`, abre `/reportes`: debe negar el acceso.
4. Como `dueno`: revisa **Compras** (leche y levadura bajo el mínimo), haz un **Conteo**, mira la **Bitácora**, descarga el Excel en **Reportes** y crea un **Respaldo**.
5. Falla la contraseña 5 veces con un usuario: debe quedar bloqueado 10 minutos.

## 2. Crear la base de datos

En producción se usa MySQL. Entra como `root` (MySQL Workbench o `mysql -u root -p`) y ejecuta:

```sql
CREATE DATABASE turcos_silva CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE USER 'turcos_app'@'localhost' IDENTIFIED BY 'elige-una-contraseña-larga';
GRANT ALL PRIVILEGES ON turcos_silva.* TO 'turcos_app'@'localhost';
FLUSH PRIVILEGES;
```

Las tablas las crea la aplicación al arrancar (`spring.jpa.hibernate.ddl-auto=update`).

## 3. Producción en la PC del local

1. **Consigue el JAR.** Descárgalo de [Releases](https://github.com/Diexpxd/turcos-silva-inventario/releases) o compílalo:

   ```bash
   ./mvnw -DskipTests package     # queda en target/inventario-<versión>.jar
   ```

2. **Crea una carpeta** para la app, por ejemplo `C:\TurcosSilva`, y copia ahí el JAR.
3. **Primer arranque.** Define la contraseña de MySQL y la del dueño (mínimo 8 caracteres). En PowerShell:

   ```powershell
   cd C:\TurcosSilva
   $env:DB_PASSWORD = "contraseña-de-turcos_app"
   $env:ADMIN_PASSWORD = "contraseña-del-dueño"
   $env:RESPALDO_CARPETA = "C:\TurcosSilva\respaldos"
   java -jar inventario-1.0.0-rc.1.jar
   ```

   En el registro debe aparecer `Se creó el usuario dueño 'dueno'`.
4. **Entra** a http://localhost:8080 como `dueno` y crea a los empleados en **Usuarios**.
5. **Arranques siguientes.** Ya no hace falta `ADMIN_PASSWORD`. Guarda las demás variables de forma permanente (Panel de control → Sistema → Variables de entorno, o `setx DB_PASSWORD "..."`) y crea un acceso directo o un archivo `iniciar.bat`:

   ```bat
   @echo off
   cd /d C:\TurcosSilva
   java -jar inventario-1.0.0-rc.1.jar
   ```

   Para que arranque solo al encender la PC, pon el acceso directo en `shell:startup` o crea una tarea en el Programador de tareas.
6. **Respaldos a Drive (opcional).** Instala Google Drive para escritorio y define `RESPALDO_DRIVE` con una carpeta que sincronice, por ejemplo `G:\Mi unidad\Respaldos Turcos Silva`.
7. **Acceso desde otro equipo de la red** (opcional): abre el puerto 8080 en el Firewall de Windows y entra con `http://<IP-de-la-PC>:8080`.

Si `mysqldump` no está en el `PATH`, indica su ruta con `--app.respaldo.mysqldump="C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqldump.exe"` (y lo mismo con `app.respaldo.mysql`).

### En Linux como servicio

```ini
# /etc/systemd/system/turcos-silva.service
[Unit]
Description=Turcos Silva - Inventario
After=network.target mysql.service

[Service]
User=turcos
WorkingDirectory=/opt/turcos-silva
EnvironmentFile=/opt/turcos-silva/turcos.env
ExecStart=/usr/bin/java -jar /opt/turcos-silva/inventario.jar
Restart=on-failure

[Install]
WantedBy=multi-user.target
```

`turcos.env` contiene `DB_PASSWORD=...` y demás variables; dale permisos `600`. Luego `sudo systemctl enable --now turcos-silva`.

## 4. Producción en la nube

La app es un solo JAR, así que corre en cualquier VM con Java 21 (AWS EC2, Azure, Google Cloud, DigitalOcean):

1. Usa un MySQL administrado (Amazon RDS, Azure Database for MySQL, Cloud SQL) o instálalo en la VM.
2. Define `DB_URL=jdbc:mysql://<host>:3306/turcos_silva`, `DB_USER` y `DB_PASSWORD`.
3. Instálala como servicio (ver la sección de Linux).
4. Ponla detrás de un proxy con HTTPS (Nginx o Caddy) y no expongas el puerto 8080 ni el de MySQL a internet.

## Problemas comunes

| Síntoma | Causa y solución |
|---|---|
| `Access denied for user 'turcos_app'` | Contraseña o permisos de MySQL. Revisa `DB_PASSWORD` y el `GRANT`. |
| `Communications link failure` | MySQL no está corriendo o `DB_URL` apunta a otro host o puerto. |
| `UnsupportedClassVersionError` | Estás usando Java anterior a 21. |
| `No hay usuarios. Arranca una vez con ADMIN_PASSWORD` | Base nueva: arranca con `ADMIN_PASSWORD` como en el paso 3. |
| El respaldo falla con `No se encontró mysqldump` | Agrega la carpeta `bin` de MySQL al `PATH` o usa `app.respaldo.mysqldump`. |
| `Port 8080 was already in use` | Otro programa usa el puerto: cambia `SERVER_PORT`. |

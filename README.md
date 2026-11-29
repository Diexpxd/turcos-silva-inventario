# Turcos Silva - Inventario

[![CI](https://github.com/Diexpxd/turcos-silva-inventario/actions/workflows/ci.yml/badge.svg?branch=develop)](https://github.com/Diexpxd/turcos-silva-inventario/actions/workflows/ci.yml)
[![Versión](https://img.shields.io/github/v/release/Diexpxd/turcos-silva-inventario?include_prereleases&label=versi%C3%B3n)](https://github.com/Diexpxd/turcos-silva-inventario/releases)

Sistema web de inventario y producción para la panadería familiar Turcos Silva. Proyecto integrador de Tecmilenio.

> El repositorio solo tiene código y **datos de prueba inventados**. Las recetas, cantidades y precios reales del negocio viven en la base de datos del local y nunca se suben.

## Tabla de contenido

| Tema | Wiki | En el repositorio |
|---|---|---|
| Inicio y descripción | [Wiki: Inicio](https://github.com/Diexpxd/turcos-silva-inventario/wiki) | este archivo |
| Requisitos e instalación | [Wiki: Instalación](https://github.com/Diexpxd/turcos-silva-inventario/wiki/Instalacion) | [docs/instalacion.md](docs/instalacion.md) |
| Configuración | [Wiki: Configuración](https://github.com/Diexpxd/turcos-silva-inventario/wiki/Configuracion) | [docs/configuracion.md](docs/configuracion.md) |
| Manual del usuario (empleado) | [Wiki: Manual del usuario](https://github.com/Diexpxd/turcos-silva-inventario/wiki/Manual-del-usuario) | [docs/manual-usuario.md](docs/manual-usuario.md) |
| Manual del administrador (dueño) | [Wiki: Manual del administrador](https://github.com/Diexpxd/turcos-silva-inventario/wiki/Manual-del-administrador) | [docs/manual-administrador.md](docs/manual-administrador.md) |
| Cómo contribuir | [Wiki: Contribuir](https://github.com/Diexpxd/turcos-silva-inventario/wiki/Contribuir) | [CONTRIBUTING.md](CONTRIBUTING.md) |
| Roadmap | [Wiki: Roadmap](https://github.com/Diexpxd/turcos-silva-inventario/wiki/Roadmap) | [sección Roadmap](#roadmap) |

En este archivo: [Descripción](#descripción) · [Problema](#problema) · [Solución](#solución) · [Arquitectura](#arquitectura) · [Requisitos](#requisitos) · [Instalación](#instalación) · [Configuración](#configuración) · [Uso](#uso) · [Contribución](#contribución) · [Roadmap](#roadmap)

## Descripción

Aplicación web que corre en la PC del local y se usa desde el navegador. Controla los insumos (harina, azúcar, huevo, etc.), sus compras y mermas, las recetas por tanda y la producción del día. Al cerrar el día se capturan las ventas y se calcula el sobrante. Con eso el dueño ve qué se gastó, cuánto costó la merma y qué hay que comprar a cada proveedor, y puede exportarlo a Excel.

Tiene dos roles:

- **Empleado:** registra entradas, mermas, producción y ventas del día, y consulta existencias.
- **Dueño:** además administra usuarios, catálogo, recetas, conteo físico, reportes, bitácora y respaldos.

## Problema

El inventario de la panadería se llevaba de memoria y en papel. Eso causaba:

- Insumos que se acababan a media producción porque nadie sabía cuánto quedaba.
- Merma sin registrar: no se sabía cuánto se perdía ni cuánto costaba.
- Compras por intuición, sin una lista por proveedor.
- Sin datos de cuánto pan se producía, se vendía y sobraba cada día.

## Solución

Un sistema sencillo, en español y pensado para usarse en el mostrador:

- **Existencias en tiempo real:** cada entrada, merma, producción o ajuste es un movimiento; la existencia solo cambia por movimientos.
- **Recetas por tanda:** al registrar la producción se descuentan los insumos de la receta, todo en una sola transacción. Si falta algo, no se descuenta nada y se avisa qué falta.
- **Unidades:** se captura en kg, g, l, ml o piezas y se guarda en la unidad base del insumo.
- **Cierre del día:** ventas por producto y sobrante = producido − vendido.
- **Avisos y compras:** insumos en su mínimo o debajo, y lista de compras agrupada por proveedor.
- **Reportes:** consumo de insumos, producción y ventas, y merma con su costo, por rango de fechas y en Excel.
- **Seguridad:** usuarios con rol, bloqueo de 10 minutos tras 5 intentos fallidos, cierre de sesión a los 15 minutos sin uso y bitácora de quién hizo qué.
- **Respaldos:** automáticos cada noche, copia a Google Drive y restauración desde la app.

## Arquitectura

![Diagrama de arquitectura](docs/arquitectura.png)

Monolito Spring Boot en capas:

| Capa | Paquete | Qué hace |
|---|---|---|
| Presentación | `web` + `templates` (Thymeleaf) | Controladores MVC y pantallas HTML |
| Seguridad | `config.SeguridadConfig` | Spring Security: login, roles y rutas solo del dueño |
| Negocio | `service` | Reglas: movimientos, producción, ventas, reportes, respaldos |
| Dominio | `model` | Entidades JPA (`Insumo`, `Movimiento`, `Producto`, `Venta`, …) |
| Datos | `repository` | Spring Data JPA sobre MySQL (H2 en pruebas y demo) |

## Requisitos

| Componente | Versión | Para qué |
|---|---|---|
| Java (JDK o JRE) | **21** | Correr la aplicación; para compilar hace falta el JDK |
| MySQL Server | 8.0 o superior | Base de datos en producción |
| Cliente de MySQL (`mysqldump`, `mysql`) | el de tu servidor | Respaldos y restauración |
| Maven | incluido (`./mvnw`) | Compilar y probar; no hay que instalarlo |
| Navegador | Chrome, Edge o Firefox recientes | Usar el sistema |
| Google Drive para escritorio | opcional | Copia de respaldos en la nube |

Servidor: cualquier PC con Windows 10/11 o Linux, 4 GB de RAM y 1 GB libre en disco. Dependencias principales (las baja Maven): Spring Boot 4.1 (Web MVC, Data JPA, Security, Thymeleaf, Validation), Thymeleaf Extras Spring Security, MySQL Connector/J, H2 y Apache POI 5.4.

## Instalación

Resumen; la guía completa está en [docs/instalacion.md](docs/instalacion.md).

### Desarrollo

```bash
git clone https://github.com/Diexpxd/turcos-silva-inventario.git
cd turcos-silva-inventario
git checkout develop
./mvnw test                      # 40+ pruebas JUnit con H2
```

### Pruebas manuales (modo demo, sin MySQL)

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo -Dspring-boot.run.arguments=--app.demo.password=demo1234
# o con el JAR de la versión publicada
java -jar inventario-1.0.0-rc.1.jar --spring.profiles.active=demo --app.demo.password=demo1234
```

Abre http://localhost:8080 y entra como `dueno` o `empleado` con la contraseña que elegiste. Los datos son inventados y se borran al cerrar.

### Producción en la PC del local

1. Instala Java 21 y MySQL 8, y crea la base y el usuario (ver [docs/instalacion.md](docs/instalacion.md#2-crear-la-base-de-datos)).
2. Descarga el JAR de [Releases](https://github.com/Diexpxd/turcos-silva-inventario/releases) o compílalo con `./mvnw -DskipTests package`.
3. La primera vez arráncalo con la contraseña de la base y la del dueño:

   ```powershell
   $env:DB_PASSWORD = "contraseña-de-mysql"
   $env:ADMIN_PASSWORD = "contraseña-del-dueño"
   java -jar inventario-1.0.0-rc.1.jar
   ```

4. Entra con el usuario `dueno`, quita `ADMIN_PASSWORD` y crea a los empleados en **Usuarios**.

En la nube funciona igual en cualquier VM con Java 21 y MySQL (o un MySQL administrado): cambia `DB_URL` y pon la app detrás de HTTPS.

## Configuración

Todo se configura con variables de entorno; ninguna contraseña va en el código. Detalle en [docs/configuracion.md](docs/configuracion.md).

| Variable | Predeterminado | Descripción |
|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/turcos_silva` | Conexión a MySQL |
| `DB_USER` | `turcos_app` | Usuario de MySQL |
| `DB_PASSWORD` | vacío | Contraseña de MySQL |
| `ADMIN_USUARIO` / `ADMIN_PASSWORD` | `dueno` / vacío | Crea al dueño si la base no tiene usuarios |
| `RESPALDO_CARPETA` | `respaldos` | Dónde se guardan los respaldos |
| `RESPALDO_DRIVE` | vacío | Carpeta de Google Drive para la copia |
| `SERVER_PORT` | `8080` | Puerto web |

## Uso

- **Usuario final (empleado):** registra entradas y mermas en **Inventario**, la producción del día por tandas y, al cerrar, las ventas en **Cierre del día**. Ver [manual del usuario](docs/manual-usuario.md).
- **Administrador (dueño):** además da de alta usuarios, proveedores, insumos y recetas, hace conteos físicos, consulta reportes y bitácora, y maneja los respaldos. Ver [manual del administrador](docs/manual-administrador.md).

Hay un [video de demostración](https://github.com/Diexpxd/turcos-silva-inventario/releases) adjunto en la versión publicada.

## Contribución

1. Clona el repositorio y parte de `develop`.
2. Crea una rama `feature/<tema>` (o `fix/<tema>`, `docs/<tema>`).
3. Haz commits pequeños con el número del issue y corre `./mvnw test`.
4. Abre un pull request hacia `develop` con `Closes #n`; el CI debe pasar.
5. Tras la revisión se hace merge; `master` solo recibe versiones liberadas con su tag.

Detalle en [CONTRIBUTING.md](CONTRIBUTING.md).

## Roadmap

| Versión | Estado | Contenido |
|---|---|---|
| [v0.1.0-beta](https://github.com/Diexpxd/turcos-silva-inventario/releases/tag/v0.1.0-beta) | Hecha | Insumos, entradas, mermas, recetas, producción con descuento, avisos de mínimo, lista de compras y CI |
| [v0.2.0-beta](https://github.com/Diexpxd/turcos-silva-inventario/releases/tag/v0.2.0-beta) | Hecha (milestone Beta) | Usuarios y roles, bloqueo por intentos, unidades y conversión, búsqueda, catálogo, recetas editables, respaldo diario |
| [v1.0.0-rc.1](https://github.com/Diexpxd/turcos-silva-inventario/releases/tag/v1.0.0-rc.1) | Hecha (milestone GA) | Cierre del día con sobrante, reportes y Excel, conteo físico, bitácora, copia a Drive y restauración |
| v1.0.0 | Siguiente (milestone RC) | Semana de pruebas con el dueño en el local y correcciones ([#33](https://github.com/Diexpxd/turcos-silva-inventario/issues/33)) |
| v1.1 | Planeada | Historial de producción por fecha ([#17](https://github.com/Diexpxd/turcos-silva-inventario/issues/17)) y mínimo sugerido con punto de reorden ([#22](https://github.com/Diexpxd/turcos-silva-inventario/issues/22)) |
| Futuro | Idea | Costo por pieza de cada receta, gráficas de tendencia, acceso desde el celular en la red del local |

El avance se sigue en [Milestones](https://github.com/Diexpxd/turcos-silva-inventario/milestones) e [Issues](https://github.com/Diexpxd/turcos-silva-inventario/issues).

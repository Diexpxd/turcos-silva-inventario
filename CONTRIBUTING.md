# Cómo contribuir

Gracias por ayudar con el inventario de Turcos Silva. Este documento explica el flujo de trabajo del repositorio.

## Antes de empezar

- Necesitas Git, Java 21 (JDK) y una cuenta de GitHub. Maven viene incluido (`./mvnw`).
- **Nunca subas datos reales del negocio** (recetas, cantidades, precios, contraseñas). Para probar usa el perfil `demo` o datos inventados en las pruebas.
- Las credenciales van en variables de entorno, nunca en `application.properties`.

## Ramas

| Rama | Uso |
|---|---|
| `master` | Solo versiones liberadas. Cada merge lleva un tag `vX.Y.Z` y un release. |
| `develop` | Integración. Aquí llegan todos los pull requests. |
| `feature/<tema>` | Funcionalidad nueva, por ejemplo `feature/reportes`. |
| `fix/<tema>` | Corrección de un error. |
| `docs/<tema>` | Solo documentación. |

## Paso a paso

1. **Toma un issue.** Cada tarea es un issue con descripción, análisis, solución, prioridad y tiempo estimado. Asígnatelo y muévelo a "En progreso" en el tablero. Si no existe, créalo primero.
2. **Clona y crea tu rama desde `develop`:**

   ```bash
   git clone https://github.com/Diexpxd/turcos-silva-inventario.git
   cd turcos-silva-inventario
   git checkout develop
   git pull
   git checkout -b feature/mi-tema
   ```

3. **Programa con pruebas.** Cada regla nueva lleva su prueba JUnit en `src/test/java`. Corre todo antes de subir:

   ```bash
   ./mvnw test
   ```

4. **Haz commits pequeños** con un título en español que diga qué cambia, y en el cuerpo el porqué si no es obvio. Referencia el issue (`Closes #12`).
5. **Sube la rama y abre el pull request hacia `develop`:**

   ```bash
   git push -u origin feature/mi-tema
   gh pr create --base develop --title "Conteo físico (F2.7)" --body "Closes #12"
   ```

   En la descripción explica qué cambia y cómo se probó. Asígnale el milestone de la versión.
6. **Revisión y CI.** GitHub Actions corre `./mvnw -B test` en cada pull request. No se hace merge si el CI falla. Atiende los comentarios con commits nuevos en la misma rama.
7. **Merge.** Con el CI en verde y la revisión aprobada se hace *merge commit* a `develop` y se borra la rama.

## Liberar una versión

1. Pull request de `develop` a `master` con el resumen de cambios.
2. Tras el merge, crea el tag y el release con el JAR:

   ```bash
   git checkout master
   git pull
   ./mvnw -DskipTests package
   gh release create v1.0.0 target/inventario-1.0.0.jar --title "v1.0.0" --notes-file notas.md
   ```

Las versiones siguen [SemVer](https://semver.org/lang/es/): `-beta` y `-rc.N` para versiones previas.

## Estilo de código

- Nombres de clases, métodos y mensajes en español, sin regionalismos.
- Las reglas de negocio van en `service`, no en los controladores.
- La existencia de un insumo solo cambia con un `Movimiento`.
- Los mensajes de error deben decirle al usuario qué pasó y qué hacer.

## Reportar un error

Abre un issue con: qué hiciste, qué esperabas, qué pasó, la versión y, si puedes, una captura **sin datos reales**.

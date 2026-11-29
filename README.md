# Turcos Silva - Inventario
[![CI](https://github.com/Diexpxd/turcos-silva-inventario/actions/workflows/ci.yml/badge.svg?branch=develop)](https://github.com/Diexpxd/turcos-silva-inventario/actions/workflows/ci.yml)

Sistema web de inventario y producción para una panadería familiar (proyecto integrador, Tecmilenio).

Controla los insumos, las entradas y mermas, las recetas por tanda y la producción del día. Al registrar la producción se descuentan los insumos según la receta, todo en una sola transacción. También avisa qué insumos están en su mínimo o por debajo y arma la lista de compras por proveedor.

> El repositorio solo contiene código y **datos de prueba inventados**. Las recetas, cantidades y precios reales del negocio se quedan en la base de datos del local y nunca se suben.

## Tecnología

- Java 21 y Spring Boot 4 (Web MVC, Data JPA, Security, Thymeleaf, Validation)
- MySQL en producción y H2 en memoria para pruebas
- JUnit 5 para las pruebas; GitHub Actions las corre en cada push y pull request

## Cómo correrlo

```bash
# Pruebas
./mvnw test

# Modo demo con H2 y datos inventados (usuarios "dueno" y "empleado")
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo -Dspring-boot.run.arguments=--app.demo.password=<elige-una>

# Con MySQL (variables de entorno)
DB_URL=jdbc:mysql://localhost:3306/turcos_silva DB_USER=turcos_app DB_PASSWORD=... ./mvnw spring-boot:run
```

## Flujo de trabajo

- `master`: versiones liberadas (Beta y GA).
- `develop`: integración.
- Una rama por tarea (`feature/...`) con pull request hacia `develop`.
- Las tareas son issues con etiquetas y tiempo estimado; el tablero vive en Zube.

## Arquitectura

![Diagrama de arquitectura](docs/arquitectura.png)

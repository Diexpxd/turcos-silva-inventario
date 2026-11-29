# Manual del administrador (dueño)

El dueño puede hacer todo lo del [manual del usuario](manual-usuario.md) y además administrar el sistema. Las pantallas de esta guía solo aparecen en el menú para el rol **Dueño**.

## Primera vez

1. Instala el sistema y crea tu usuario siguiendo la [guía de instalación](instalacion.md).
2. Da de alta a los empleados en **Usuarios**.
3. Registra proveedores e insumos en **Catálogo**.
4. Captura las recetas en **Recetas**.
5. Registra las existencias iniciales con entradas o con un **Conteo**.

## Usuarios

- **Alta (Nuevo usuario → Crear):** usuario (3 a 40 letras, números, punto o guion), contraseña de 8 caracteres o más y rol (Dueño o Empleado).
- **Cambiar contraseña:** escribe la nueva en el renglón del usuario y pulsa **Cambiar**. Si alguien quedó bloqueado por intentos fallidos, se desbloquea solo a los 10 minutos.
- **Dar de baja o Reactivar:** un usuario dado de baja no puede entrar, pero su historial se conserva.

## Catálogo

- **Proveedores:** nombre, teléfono y día de visita.
- **Insumos:** nombre (único), unidad base (g, ml o pza), existencia mínima (puedes escribirla en kg o l) y proveedor. Desde la tabla puedes cambiar el mínimo y el proveedor.

## Recetas

1. En **Nuevo producto** escribe el nombre y las piezas que rinde una tanda y pulsa **Crear**.
2. Agrega cada insumo con su cantidad por tanda con **Agregar o cambiar**; si ya estaba, se actualiza.
3. Quita renglones con **Quitar** y cambia el rendimiento con **Cambiar**.

La producción descuenta exactamente lo que diga la receta, así que mantenla al día.

## Compras

Muestra los insumos en su mínimo o debajo («Insumos en o bajo el mínimo») agrupados por proveedor, para armar el pedido.

## Conteo físico

Cuando cuentes el almacén:

1. Abre **Conteo**, elige el insumo y escribe lo que contaste (en cualquier unidad compatible).
2. Pulsa **Guardar conteo**. La existencia queda igual a lo contado.
3. La diferencia se guarda como ajuste ("Conteo físico: había X, se contó Y") en los movimientos y en la bitácora.

## Reportes

Elige el rango de fechas (por defecto los últimos 7 días) y pulsa **Ver**:

- **Consumo de insumos:** lo que se gastó en producción.
- **Producción, ventas y sobrante:** por pan y por día.
- **Merma y su costo:** el costo usa el promedio de lo que pagaste por ese insumo. Si nunca registraste costo, dice "Sin costo de compra".

**Descargar Excel** genera un archivo `.xlsx` con las tres hojas.

## Bitácora

Lista quién hizo qué y cuándo: altas y cambios de usuarios, catálogo y recetas, entradas, mermas, producción, ventas, conteos y respaldos. Sin fechas muestra los 300 registros más recientes; con fechas, todo el rango.

## Respaldos

- Cada noche a las 23:00 se hace un respaldo automático. Se conservan los últimos 30.
- **Respaldar ahora** crea uno al momento.
- Si configuraste Google Drive, cada respaldo se copia ahí; los que no se pudieron copiar se reintentan en el siguiente.
- **Restaurar:** elige el respaldo y escribe `RESTAURAR` para confirmar. Antes de restaurar se guarda un respaldo del estado actual, por si hay que regresar. La restauración reemplaza **todos** los datos por los del respaldo.

## Buenas prácticas

- Cambia tu contraseña de vez en cuando y no la compartas.
- Revisa la bitácora si un número no cuadra.
- Prueba restaurar un respaldo en una PC de prueba cada cierto tiempo.

# Manual del usuario (empleado)

Este manual es para quien atiende el día a día: registra lo que llega, lo que se pierde, lo que se produce y lo que se vende.

## Entrar y salir

1. Abre el navegador en la dirección del sistema (en la PC del local: http://localhost:8080).
2. Escribe tu usuario y contraseña y pulsa **Entrar**.
3. Para salir pulsa **Salir** arriba a la derecha. Si no usas el sistema 15 minutos, la sesión se cierra sola.

Si fallas la contraseña 5 veces seguidas, tu usuario se bloquea 10 minutos. Espera y vuelve a intentar; si olvidaste la contraseña, pide al dueño que te ponga una nueva.

## Inventario (pantalla de inicio)

Muestra cada insumo con su existencia y su mínimo. Los renglones marcados están en su mínimo o debajo: avísale al dueño.

- **Buscar:** escribe parte del nombre (no importan mayúsculas ni acentos) y pulsa **Buscar**.

### Registrar una entrada (llegó mercancía)

1. Elige el insumo.
2. Escribe la cantidad y elige la unidad. Puedes usar kg aunque el insumo se lleve en g, o l si se lleva en ml.
3. Si sabes el costo total de la compra, escríbelo; sirve para calcular el costo de la merma.
4. Pulsa **Registrar compra**.

### Registrar una merma (se perdió algo)

1. Elige el insumo, la cantidad y la unidad.
2. Escribe el motivo, por ejemplo "Se rompieron" o "Caducó". Es obligatorio.
3. Pulsa **Registrar merma**. No se puede registrar más merma de la que hay.

### Registrar la producción

1. Elige el pan y escribe cuántas tandas se hicieron.
2. Pulsa **Registrar producción**. El sistema descuenta los insumos de la receta.
3. Si algún insumo no alcanza, avisa cuál falta y **no descuenta nada**. Revisa la existencia o avisa al dueño.

## Cierre del día

Al terminar el día abre **Cierre del día**:

1. Verás cada pan con lo producido hoy.
2. Escribe cuántas piezas se vendieron y pulsa **Guardar** en su renglón.
3. El sobrante se calcula solo: producido menos vendido.
4. Si te equivocas, escribe el número correcto y guarda otra vez; se reemplaza.

No se pueden registrar más piezas de las producidas ni ventas de días futuros. Con el selector de **Día** puedes revisar o corregir días anteriores.

## Mensajes

- **Verde:** la acción se guardó.
- **Rojo:** no se guardó; el mensaje dice por qué (por ejemplo, falta insumo o la cantidad no es válida).

Las pantallas de compras, recetas, catálogo, conteo, reportes, bitácora, respaldos y usuarios son solo del dueño.

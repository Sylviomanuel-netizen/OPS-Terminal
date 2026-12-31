# Hypr Shell · HD10

HD10.3 añade [reproducción sin audio en paneles](HD10.3.md#español) con `hypr play "clip.mp4"`.

[English](TILES.md) · [Controles](#controles) · [Teclado](#teclado) · [Temas](#temas) · [Pruebas](#pruebas)

Abre una sesión local nueva, mantén OPS Terminal en primer plano y ejecuta `hypr`. Si tienes una sola sesión, toca **+** dos veces. En Dwindle, el panel principal queda arriba en vertical y a la izquierda en horizontal. Toca un panel pequeño y ejecuta `hypr status`. Solo ese panel debería mostrar `OPS · dwindle`.

| Moto · Dos sesiones | Simulación · Tres sesiones |
| :---: | :---: |
| <img src="../assets/hd10-moto-dwindle.webp" width="246" alt="Dwindle en el Moto con dos terminales, el espacio 3 activo y el panel superior seleccionado"> | <img src="../assets/hypr-portrait.png" width="273" alt="Simulación de tres terminales con el tema Hypr Aurora"> |

En la captura del Moto, el número **3** indica el espacio de trabajo. El borde de color y el cursor señalan el panel activo. Con dos sesiones, toca **+** una vez para añadir una tercera. Si hay espacio, Dwindle divide el panel inferior en dos. [Vista horizontal simulada](../assets/hypr-dwindle.png)

Los paneles funcionan dentro de la aplicación sin root, servidor Wayland ni permisos adicionales. La primera vez se abre el modo clásico. También puedes abrir el panel lateral de sesiones, elegir **Tiles & themes**, marcar **Enable tiled workspace** y pulsar **Save**.

## Comandos

| Comando | Función |
| --- | --- |
| `hypr` o `hypr on` | Activar el último diseño guardado y salir del zoom. La primera vez se usan Dwindle y Hypr Aurora. |
| `hypr status` | Consultar el diseño activo o el modo clásico. |
| `hypr style` | Abrir el editor de temas. |
| `hypr off` | Volver al modo clásico y mantener abiertas las sesiones. |
| `hypr dwindle` | Alternar la dirección de cada división. Hasta cuatro paneles por página. |
| `hypr master` | Un panel principal y hasta dos secundarios. |
| `hypr stack` | Dos paneles, uno encima del otro. |
| `hypr columns` | Dos paneles, uno al lado del otro. |
| `hypr float` | Un panel flotante sobre otro de tamaño completo. |

Para acortar el comando durante la sesión actual de Bash, escribe `alias h=hypr`. Después puedes usar `h style` o `h off`. Si tu perfil cambia la variable PATH, prueba `sh "$OPS_HYPR"` desde una sesión local nueva de HD10. Si la aplicación tarda en responder, cierra los menús, déjala en primer plano y comprueba `hypr status`.

## Controles

Una **sesión** es una terminal en ejecución. Cada **panel** muestra una sesión. Un **espacio de trabajo** agrupa sesiones y una **página** muestra las que caben en pantalla. El panel con el borde de color recibe las pulsaciones, la selección y el desplazamiento. Los demás siguen mostrando información en vivo.

| Control | Función |
| --- | --- |
| Montaña | Abre **Tiles & themes**. |
| Otro número del 1 al 3 | Toca para cambiar de espacio. Si está vacío, se crea una sesión. Un punto indica que hay sesiones en ese espacio. |
| Mantener pulsado otro número | Mueve la sesión seleccionada a ese espacio y te lleva allí. |
| Número actual | Avanza de página o cambia al siguiente panel si todos caben. |
| Botón central de diseño | Toca para elegir un diseño. Mantén pulsado para abrir **Window actions**. |
| **+** | Crea una sesión en el espacio actual, hasta el límite de la aplicación. |
| Flechas opuestas **⇄** | Intercambia el panel activo con el primero de la página. Si el primero está activo, lo intercambia con el segundo. |
| Cuatro esquinas o título activo | Amplía el panel o recupera la distribución anterior. |
| Panel inactivo | Toca para seleccionarlo. Vuelve a tocar dentro para abrir el teclado. |
| Título de un panel fijo | Desliza horizontalmente para cambiar de página o panel. |
| Tres puntos del primer panel | Arrastra para ajustar la división. En Float, arrastra el título flotante para moverlo y sus tres puntos para cambiar el tamaño. |

El tamaño del texto, el teclado y la orientación afectan al número de paneles visibles. Oculta el teclado para ganar espacio. Al cambiar el tamaño pueden reorganizarse las líneas y las imágenes. Solo se recuperan las sesiones que siguen en ejecución.

## Teclado

Las teclas **CTRL** y **ALT** de la fila adicional modifican la entrada de la terminal activa. Por ejemplo, **Ctrl+A** lleva el cursor al inicio de la línea con la configuración habitual de Bash.

Con los atajos de teclado físico habilitados, mantén pulsadas **Ctrl+Alt** y usa las teclas de la tabla. La numeración del teclado sigue la lista de sesiones de toda la aplicación. La barra superior usa los números de los espacios de trabajo.

| Tecla con Ctrl+Alt | Acción |
| --- | --- |
| **C** | Crear una sesión. |
| **N** o **↓** / **P** o **↑** | Sesión siguiente / anterior. |
| **1–9** | Elegir una sesión por número. |
| **R** | Cambiar el nombre de la sesión. |
| **→** / **←** | Abrir / cerrar el panel lateral de sesiones. |
| **K** / **M** | Alternar el teclado en pantalla / abrir el menú contextual. |
| **+** / **−** | Aumentar / reducir el tamaño de letra. |
| **U** / **V** | Seleccionar una URL / pegar en la terminal. |

Usa la barra o el comando `hypr` para elegir el diseño. Los controles táctiles permiten mover, intercambiar y ampliar paneles. HD10 no incluye los atajos de la tecla Super de Hyprland.

## Temas

Ejecuta `hypr style` o toca la montaña. Toca el nombre del tema actual, elige otro y ajusta la separación (**Gap**), las esquinas (**Corners**) y la opacidad del fondo del panel activo (**Focused background**) y de los demás (**Other backgrounds**). Pulsa **Save** para guardar o **Cancel** para descartar. En el modo clásico, marca también **Enable tiled workspace** para ver el tema.

Hypr Aurora combina un borde de menta a violeta con un paisaje nocturno. Tu fondo personal tiene prioridad. El tema cambia los colores predeterminados del texto, el panel y el cursor. Se conservan los colores ANSI que especifican los programas.

| Tema | Código para copiar |
| --- | --- |
| BlackArch Red | `OPS1:FF4958:F1EDF0:100C10:7:10:62:78` |
| Stealth Amber | `OPS1:FFBD48:FFE8B4:120F08:5:4:76:88` |
| Cyberpunk | `OPS1:FA70D6:91F4FF:170D28:8:14:65:83` |
| Matrix | `OPS1:53EF8E:A2F9B6:031108:4:2:76:84` |
| OLED Black | `OPS1:F0F0F0:FFFFFF:000000:2:0:100:100` |
| Glacier | `OPS1:63DBFF:D4EFFF:061520:8:12:66:83` |
| Hypr Aurora | `OPS1:58F5D5:EBF6FF:080E1D:9:13:56:70` |

Para personalizarlo, abre **Theme code**, reemplaza el código, pulsa **Use theme** y después **Save**. **Copy** copia el borrador. Pega el código en el editor de temas. Los siete campos después de `OPS1` van separados por dos puntos.

| Campos en orden | Valores |
| --- | --- |
| 1 a 3 | Borde y cursor, texto predeterminado, fondo. Seis dígitos hexadecimales RGB por color, sin `#`. |
| 4 y 5 | Separación en dp (0–20) y radio de esquinas en dp (0–24). |
| 6 y 7 | Opacidad del fondo del panel activo y de los demás (0–100 por ciento). |

Prueba `OPS1:FF4958:F1EDF0:000000:6:10:100:100` para un borde rojo con texto claro sobre negro mate. El código solo incluye estos siete campos. La imagen de fondo, la animación y el diseño se guardan por separado.

## Pruebas

1. Ejecuta `hypr dwindle` con tres sesiones. Ejecuta `tty` en cada una para comprobar que son independientes. Prueba la escritura, el zoom, el intercambio y el ajuste de tamaño.
2. Mantén pulsado **2** para mover una sesión, vuelve a **1** y regresa a **2**. Comprueba el historial y el teclado. Gira el teléfono y prueba `hypr float` con dos sesiones en el mismo espacio.
3. Guarda un tema. Abre el editor, cambia de tema y cancela. Comprueba que se conserva el tema guardado al girar el teléfono y al volver a abrir la aplicación.
4. Ejecuta `hypr off` y luego `hypr`. Verifica las sesiones, el diseño, el fondo personal, las imágenes, las teclas adicionales, los atajos físicos y las aplicaciones complementarias. [Resultados](VALIDATION.md#hd10)

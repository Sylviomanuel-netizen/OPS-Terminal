![OPS TERMINAL — BLACKARCH OPS](assets/ops-terminal-aurora-banner.png)

<p align="center"><img src="art/ops-terminal.svg" width="76" alt="OPS TERMINAL"></p>
<h1 align="center">OPS TERMINAL</h1>
<p align="center"><strong>BLACKARCH OPS | Investigación</strong></p>

<p align="center">
  <a href="https://blackarch.org/"><img alt="BlackArch" src="https://img.shields.io/badge/BlackArch-101015?style=for-the-badge&amp;logo=archlinux&amp;logoColor=E82127"></a>
  <a href="https://github.com/termux/termux-app"><img alt="Termux" src="https://img.shields.io/badge/Termux-101015?style=for-the-badge&amp;logo=gnubash&amp;logoColor=E82127"></a>
  <img alt="Android" src="https://img.shields.io/badge/Android-101015?style=for-the-badge&amp;logo=android&amp;logoColor=22D3EE">
  <img alt="Wallpaper nativo" src="https://img.shields.io/badge/Wallpaper_Nativo-101015?style=for-the-badge&amp;logoColor=22D3EE">
  <a href="LICENSE.md"><img alt="GPL 3.0 only" src="https://img.shields.io/badge/GPL--3.0--only-101015?style=for-the-badge&amp;logo=gnu&amp;logoColor=E82127"></a>
</p>

[English](README.md) · [Validación](docs/VALIDATION.md) · [Hoja de ruta](ROADMAP.md) · [Perfil de BLACKARCH OPS](https://github.com/Sylviomanuel-netizen)

## Hypr Shell · Vista previa del código HD10

Organiza tus sesiones en **tres espacios de trabajo**, elige entre **cinco diseños** y personaliza **siete temas**. La primera vez se abre el modo clásico. Los paneles funcionan dentro de la aplicación Android sin root ni un escritorio adicional.

<table>
<tr>
  <th width="32%">Moto · Captura real</th>
  <th width="68%">Vista horizontal simulada</th>
</tr>
<tr>
  <td align="center">
    <a href="assets/hd10-moto-dwindle.webp"><img src="assets/hd10-moto-dwindle.webp" width="240" alt="Dwindle en el Moto con dos terminales, el espacio 3 activo y el panel superior seleccionado"></a>
  </td>
  <td>
    <a href="assets/hypr-dwindle.png"><img src="assets/hypr-dwindle.png" width="530" alt="Simulación de tres terminales con el tema Hypr Aurora"></a>
    <p><strong>Primeros pasos</strong></p>
    <ol>
      <li>En una sesión local nueva, ejecuta <code>hypr</code>. Si tienes una sola sesión, toca <strong>+</strong> dos veces.</li>
      <li>Toca un panel para seleccionarlo. Mantén pulsado <strong>2</strong> para mover esa sesión al espacio 2. Toca <strong>1</strong> para volver.</li>
      <li>Toca la montaña o ejecuta <code>hypr style</code> para cambiar los colores, el espaciado y la opacidad. Pulsa <strong>Save</strong> para aplicar los cambios.</li>
      <li>Ejecuta <code>hypr off</code> para volver al modo clásico. Las demás sesiones siguen abiertas.</li>
    </ol>
    <a href="assets/hypr-portrait.png">Ver la simulación vertical con tres paneles</a>
  </td>
</tr>
</table>

[Controles y atajos de teclado](docs/TILES.es.md#controles) · [Códigos de tema](docs/TILES.es.md#temas) · [Estado de las pruebas](docs/VALIDATION.md#hd10)

Fork independiente basado en [Termux 0.118.3](https://github.com/termux/termux-app/releases/tag/v0.118.3), mantenido y firmado por BLACKARCH OPS. Esta es una versión no oficial. Los proyectos Termux y BlackArch Linux son independientes de BLACKARCH OPS.

El menú contextual permite elegir el fondo de la terminal, ajustar su visibilidad y retirarlo.

**[Imágenes en la terminal y Neofetch](docs/INLINE-IMAGES.md#español)** · La versión HD de esta rama muestra fotos junto al texto y conserva el fondo de pantalla. Compila `2.0.0-hd.2` (1006) desde el código fuente para probarla. La descarga de RC3 corresponde a una versión anterior sin esta función.

**Actualizaciones** · La firma de los APK de depuración de GitHub puede cambiar entre compilaciones. Conserva tu instalación actual. Para actualizar desde una RC, usa el APK de lanzamiento firmado localmente con el certificado de las RC. El paquete HD sin firmar es para el mantenedor.


**Teclado complementario · En desarrollo:** [OPS GLASS](https://github.com/Sylviomanuel-netizen/OPS-Glass-Keyboard) es un teclado Android de estilo cristal diseñado para complementar OPS Terminal. Aún no hay APK ni validación de compatibilidad.

## 01 / Resumen del proyecto

| Campo | Detalles |
|:---|:---|
| Código en pruebas | HD10 Hypr Shell · `2.0.0-hd.2` (1006) · [Pruebas](docs/VALIDATION.md#hd10) |
| Base upstream | Termux `0.118.3`, paquete `com.termux`. El código de versión de RC1 es `1002`, el de RC2 es `1003` y el de RC3 es `1004`. |
| Versiones anteriores con fondo nativo | Instalación limpia en Pixel 9 con GrapheneOS (ARM64) y en emulador Android 16 x86_64. Actualización RC1 → RC2 verificada en x86_64. El APK firmado de RC3 se instaló sobre RC2 y abrió en x86_64 con su SHA-256 verificado. |
| Versión anterior sin Hypr Shell | [Descarga RC3](https://github.com/Sylviomanuel-netizen/OPS-Terminal/releases/tag/v2.0.0-rc.3) |

## 02 / Apariencia

1. Mantén pulsada la terminal y elige **Set terminal wallpaper**.
2. Abre **Wallpaper & transparency** para ajustar el fondo, el grano y la transparencia de las teclas extra y del panel de sesiones. Arrastra un control para ver el efecto. Activa **Preview sessions panel** para mostrar el panel.
3. **Save** guarda los ajustes. **Cancel** o Atrás descartan los cambios. **Reset** muestra los valores iniciales hasta que decidas guardarlos.
4. Usa **Remove terminal wallpaper** para quitar la imagen. El grano también funciona sobre un fondo de color sólido.

**Wallpaper brightness** conserva el valor de visibilidad anterior. **Wallpaper opacity** mezcla la imagen con el color de la terminal. Al 0% oculta la imagen. **Wallpaper blur** desenfoca solo la imagen de fondo. Al 0% recuperas la nitidez original. El archivo guardado se conserva intacto. Los valores iniciales son 100% de opacidad y 0% de desenfoque.

Las letras, las teclas y las imágenes de la terminal conservan su opacidad. Si el texto detrás del panel dificulta la lectura, reduce la transparencia de las sesiones.

El fondo persistió al cerrar y volver a abrir Termux en el emulador. La app dibuja el fondo directamente en la terminal. [Detalle de las pruebas](docs/VALIDATION.md)

## 03 / Compatibilidad de instalación

El candidato usa el certificado de BLACKARCH OPS y el nombre de paquete `com.termux`. Android exige una firma compatible para actualizar una instalación existente. Los complementos que comparten la identidad de Termux también necesitan firmas compatibles. Haz un respaldo antes de planear la migración de una instalación existente. [Documentación upstream](README.upstream.md)

## 04 / Compilación y validación

El código usa JDK 11, Gradle Wrapper 7.2, Android SDK 30 y NDK `22.1.7171670`. El proyecto comprueba el SHA-256 de las descargas del bootstrap.

```bash
./gradlew :app:assembleRelease
```

El APK probado se firmó por separado con el certificado del proyecto. El [registro de validación](docs/VALIDATION.md) contiene los hashes, el alcance de las pruebas y las comprobaciones pendientes.

## 05 / Referencias y licencia

BLACKARCH OPS incorporó controles de fondo, imágenes en línea y el espacio de trabajo Hypr Shell a esta versión. El proyecto upstream mantiene Termux y su ecosistema de paquetes. [Termux upstream](https://github.com/termux/termux-app) · [README original](README.upstream.md) · [BlackArch Android](https://github.com/Sylviomanuel-netizen/BlackArch-Android)

El código de la app usa GPL-3.0-only con las excepciones de componentes documentadas upstream. [Avisos de licencia](LICENSE.md) · [Texto de la GPLv3](COPYING) · [Política de seguridad](SECURITY.md) · [Fuentes y licencias del bootstrap de RC2](docs/BOOTSTRAP-SOURCE-RC2.md)

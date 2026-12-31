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

## HD10.3 · Fondos animados y reproducción en paneles

Usa un GIF o MP4 local como fondo en bucle o ejecuta `hypr play "clip.mp4"` para verlo una vez en un panel. Ambos modos admiten hasta 15 segundos sin audio. [Guía y límites](docs/HD10.3.md#español)

El fondo se extiende detrás del teclado translúcido mientras los paneles se ajustan al espacio disponible. OPS Terminal es una versión independiente de [Termux 0.118.3](https://github.com/termux/termux-app), sin afiliación oficial con Termux ni BlackArch Linux.

**[Descargas en GitHub](https://github.com/Sylviomanuel-netizen/OPS-Terminal/releases)** · [Instalación y firma](docs/HD10.3.md#español) · [Pruebas](docs/VALIDATION.md#hd103)

HD10.3 corresponde a `v2.0.0-hd.5` (1009). [Descargar APK](https://github.com/Sylviomanuel-netizen/OPS-Terminal/releases/download/v2.0.0-hd.5/OPS-TERMINAL-2.0.0-hd.5-HD.apk). Si ya usas `com.termux`, verifica la firma y haz una copia antes de actualizar. Conserva tu instalación si la firma es distinta.

## 01 / Hypr Shell

<p align="center"><a href="assets/hd10.3/stack-cava.mp4"><img src="assets/hd10.3/stack-cava.webp" width="432" alt="Dos paneles en Stack con el reproductor arriba y CAVA abajo"></a></p>

Inicia `cava` en el segundo panel mientras el primero reproduce música. [Ver la demo sin audio · 12 s](assets/hd10.3/stack-cava.mp4)

Tres espacios de trabajo, cinco diseños y siete temas. La aplicación se inicia en modo clásico. Los paneles funcionan en Android sin root ni servidor gráfico.

<p align="center">
  <a href="assets/hd10.1/aurora.webp"><img src="assets/hd10.1/aurora.webp" width="24%" alt="Moto · Aurora · 1 shell"></a>
  <a href="assets/hd10.1/stack.webp"><img src="assets/hd10.1/stack.webp" width="24%" alt="Moto · Stack · 2 shells"></a>
  <a href="assets/hd10.1/monochrome.webp"><img src="assets/hd10.1/monochrome.webp" width="24%" alt="Diseño monocromo con el panel inferior activo y OPS GLASS visible"></a>
  <a href="assets/hd10.1/ice.webp"><img src="assets/hd10.1/ice.webp" width="24%" alt="Paneles apilados con caracteres en el superior, foco en el inferior y fondo azul detrás de OPS GLASS"></a>
</p>

Capturas del Moto con [OPS GLASS](https://github.com/Sylviomanuel-netizen/OPS-Glass-Keyboard). El teclado y la imagen de fondo se obtienen por separado.

1. Ejecuta `hypr stack` en una sesión local nueva. Pulsa **+** para abrir otro panel.
2. Toca un panel para enfocarlo. Mantén pulsado **2** para moverlo al segundo espacio.
3. Ejecuta `hypr style` para ajustar el tema y la opacidad. Usa `hypr off` para volver al modo clásico sin cerrar las sesiones.

[Controles y atajos](docs/TILES.es.md#controles) · [Temas](docs/TILES.es.md#temas) · [Imágenes y Neofetch](docs/INLINE-IMAGES.md#español)

### Sol y Juan · Stack

<p align="center"><a href="assets/hd10.3/stack-sol-y-juan.webp"><img src="assets/hd10.3/stack-sol-y-juan.webp" width="300" alt="Dos paneles apilados sobre un dragón verde y un teclado translúcido con SOL Y JUAN en la barra espaciadora"></a></p>

El borde celeste y el cursor indican que el panel inferior está activo. El teclado y el fondo de esta captura se obtienen por separado.

### Neural Lab

<p align="center"><a href="assets/hd10.3/stack-neural-lab.webp"><img src="assets/hd10.3/stack-neural-lab.webp" width="300" alt="Sol y Juan bajo la luna roja, con un panel de terminal y un teclado transparente"></a></p>

El holograma del cerebro se ve detrás de las teclas de navegación y continúa bajo la fila de números. La barra espaciadora lleva la firma **SOL Y JUAN**.

## 02 / Apariencia

1. Mantén pulsada la terminal y elige **Set terminal wallpaper**.
2. Abre **Wallpaper & transparency** para ajustar el fondo, el grano y la transparencia de las teclas extra y del panel de sesiones. Arrastra un control para ver el efecto. Activa **Preview sessions panel** para mostrar el panel.
3. **Save** guarda los ajustes. **Cancel** o Atrás descartan los cambios. **Reset** muestra los valores iniciales hasta que decidas guardarlos.
4. Usa **Remove terminal wallpaper** para quitar la imagen. El grano también funciona sobre un fondo de color sólido.

**Wallpaper brightness** conserva el valor de visibilidad anterior. **Wallpaper opacity** mezcla la imagen con el color de la terminal. Al 0% oculta la imagen. **Wallpaper blur** desenfoca solo la imagen de fondo. Al 0% recuperas la nitidez original. El archivo guardado se conserva intacto. Los valores iniciales son 100% de opacidad y 0% de desenfoque.

Las letras, las teclas y las imágenes de la terminal conservan su opacidad. Si el texto detrás del panel dificulta la lectura, reduce la transparencia de las sesiones.

El fondo persistió al cerrar y volver a abrir Termux en el emulador. La app dibuja el fondo directamente en la terminal. [Detalle de las pruebas](docs/VALIDATION.md)

### Fuente recomendada

Para el estilo visual de BLACKARCH OPS recomendamos **ShureTechMono Nerd Font Mono** (Regular), la versión de Share Tech Mono adaptada por Nerd Fonts. Es compacta e incluye símbolos monoespaciados para la terminal. [Descargar ShareTechMono desde Nerd Fonts](https://github.com/ryanoasis/nerd-fonts/releases/latest/download/ShareTechMono.zip) · [Catálogo y licencia de la fuente](https://github.com/ryanoasis/nerd-fonts/blob/master/bin/scripts/lib/fonts.json).

La fuente es opcional y se distribuye por separado mediante Nerd Fonts bajo la licencia SIL Open Font License 1.1. No está incluida en el APK de OPS Terminal.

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

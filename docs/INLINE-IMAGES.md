# Inline images in OPS-Terminal

[Español](#español)

The HD series adds inline graphics to the Android terminal. The wallpaper stays behind the text. A picture occupies terminal cells and scrolls with the surrounding output.

## Try it

Use a direct Bash session in OPS-Terminal `2.0.0-hd.1`, `2.0.0-hd.2` or `2.0.0-hd.3` outside tmux or screen. The RC3 release lacks this renderer. The examples assume this repository is the current directory and a trusted picture is available as `$HOME/photo.jpg`. You can also copy just the two scripts to the same relative paths on the phone. The app does not install these scripts automatically.

```bash
bash tools/ops-img.sh "$HOME/photo.jpg" 75%
OPS_IMAGE="$HOME/photo.jpg" neofetch --config tools/neofetch/ops-hd.conf
```

The first command accepts a width in columns, pixels (such as `480px`), or a percentage. It defaults to the available width and preserves proportions. The second command requires Neofetch and loads a separate profile for one invocation. It reserves up to 40% of the columns for the picture and places device information on the right. If the terminal is too narrow, it prints text alone.

For Chafa builds with graphics support, try one of these commands.

```bash
chafa -f iterm -s 40x20 --animate off --passthrough none "$HOME/photo.jpg"
chafa -f sixels -s 40x20 --animate off --passthrough none "$HOME/photo.jpg"
```

## What to expect

- The helper sends an iTerm2 OSC 1337 inline frame. Use JPEG, PNG or still WebP files up to 9 MiB. Encoded data must be continuous. The renderer also supports a subset of RGB SIXEL and the specific RGBA layout produced by Chafa 1.14.
- The renderer discards file metadata and does not fetch URLs or save incoming files. Programs that write to the terminal can submit images. Use trusted inputs for testing.
- The decoder limits memory and pending requests. Older images may disappear, and a busy decoder can drop a frame. Images are cleared during column reflow. Rerun the command after rotating the device.
- An Android emulator displayed a 1920 × 1080 JPEG scaled to the viewport and replayed Chafa iTerm2 and SIXEL output. One initial PNG was blank during startup and later displayed on retry. A physical Samsung check showed a picture beside Neofetch, a visible wallpaper and a prompt underneath. The exact phone profile was unconfirmed.
- The phone test used an experimental build. This branch does not distribute a signed release. Use an isolated test device or emulator. A build with a different signing certificate cannot update an existing `com.termux` installation in place.

## Español

Abre Bash en OPS-Terminal `2.0.0-hd.1`, `2.0.0-hd.2` o `2.0.0-hd.3`, fuera de tmux y screen. RC3 todavía no incluye el visor. Ejecuta los comandos desde la raíz de esta copia del repositorio o copia ambos archivos de `tools/` con sus rutas relativas al teléfono. Sustituye la ruta de ejemplo por la de tu foto.

```bash
bash tools/ops-img.sh "$HOME/foto.jpg" 75%
OPS_IMAGE="$HOME/foto.jpg" neofetch --config tools/neofetch/ops-hd.conf
```

El primer comando muestra un JPEG, PNG o WebP estático de hasta 9 MiB. El segundo requiere Neofetch y usa el perfil solo en esa ejecución. La imagen aparece a la izquierda y los datos a la derecha. En pantallas muy estrechas solo se muestra texto.

Usa imágenes de confianza. Si giras el teléfono y cambia el número de columnas, vuelve a ejecutar el comando. En una prueba del emulador, un PNG apareció en blanco durante el arranque y se mostró al repetir la prueba. Esta rama contiene código de prueba. Conserva tu instalación actual y usa un dispositivo aislado para las pruebas.

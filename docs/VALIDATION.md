# Validation | Validación

## HD10.3

[HD Motion & Pane Preview](HD10.3.md) · `2.0.0-hd.5` (1009)

- Local release build, lint, unit tests, embedded client, four bootstrap archives and signing checks passed.
- Host tests emitted 80 frames for a 10 s portrait GIF and 120 for a 15 s Full HD MP4. The renderer decoded a frame from each. Wallpaper codec tests used Android stubs.
- Moto upgrade from HD10.2 verified the installed APK, unchanged app UID, companion APKs and selected files against a fresh backup. Both sample files passed transfer checks.
- Device playback, rotation, sustained performance and power use still need verification. No full restore was tested.

## HD10.1

**Window wallpaper · `2.0.0-hd.3` (1007)** · [APK and signer fingerprints](HD10.1.md#verify)

| Check | Evidence |
| --- | --- |
| Build | Local release assembly, release lint and unit tests passed. The embedded Hypr client and four bootstrap archives matched the build inputs. |
| Rendering | Host simulations passed for crop, rotation, split windows, grain, opacity, removal, classic mode, tiling and inline images. |
| Signing | Local signing checks passed for v2, v3, APK alignment and the HD10 certificate. |
| Moto, ARM64 | The user reported a successful update. Portrait screenshots show wallpaper continuity with a translucent keyboard in [one pane](../assets/hd10.1/aurora.webp) and [Stack](../assets/hd10.1/stack.webp). |
| Open checks | Physical rotation, repeated keyboard transitions, session persistence, long runs and additional devices. |

En el Moto se observa el fondo detrás del teclado translúcido con uno y dos paneles. La rotación se comprobó en simulación. Falta validarla en el dispositivo.

## HD10

**Hypr Shell · `2.0.0-hd.2` (1006) · Source preview**. The results below cover the HD10 app code. The [Moto screenshot](../assets/hd10-moto-dwindle.webp) shows the app on a phone. The three-pane previews use simulated shell output.

| Test | Result |
| --- | --- |
| Host tests | Passed. Layout bounds and paging, session ordering, workspace movement, theme round trips, and supported requests. The layout suite includes 20,000 randomized cases. |
| Host simulation | Passed. The shell client, five layouts, focus, zoom, swap, style editor, exit handling, classic mode and inline image checks ran against stand-ins for the Android UI. |
| Local Android build | Release assembly, release lint, unit tests, the bundled `hypr` client and four bootstrap archive checks passed. |
| In-place upgrade on one ARM64 Android device | The installed app matched the signed HD10 candidate. The app UID, companion APKs, wallpaper file, package database and selected files were unchanged after the upgrade from HD09. |
| Moto portrait view | The screenshot shows Dwindle on workspace 3, two stacked panes, an active border and cursor on the upper pane, a background image and two rows of extra keys. |
| Interaction tests on the phone | Still open. Check keyboard routing, rotation, session movement, saved themes and wallpaper, inline images and companion apps using the [test checklist](TILES.md#hardware-checks). |
| Additional devices | Pixel 9 installation reported version 1006. Broader runtime checks remain open. |

**Resumen en español** · Pasaron la compilación local, las pruebas del entorno simulado y la actualización de HD09 a HD10 en un dispositivo ARM64. Se conservaron el fondo, la base de datos de paquetes y los archivos comprobados. La [captura del Moto](../assets/hd10-moto-dwindle.webp) muestra dos paneles de Dwindle en el espacio 3, el borde y el cursor del panel activo, el fondo y dos filas de teclas extra. Falta validar los controles de la aplicación completa en el teléfono y ampliar las pruebas en otros dispositivos. [Pruebas en el teléfono](TILES.es.md#pruebas)

## RC2

| Environment | Test | Result |
|:---|:---|:---|
| Android 16 x86_64 emulator | Clean install | Passed. The bootstrap completed, PCRE2 was 10.49, and the wallpaper persisted after reopening Termux. |
| Android 16 x86_64 emulator | Update RC1 to RC2 | Passed. The app opened, the test file in the home directory was readable, and the wallpaper persisted. |
| Pixel 9 with GrapheneOS, ARM64 | Clean install in a test profile | Passed. The bootstrap completed and the shell reported aarch64 and PCRE2 10.49. App info showed version code 1003. The wallpaper persisted after reopening Termux. |

The RC2 build passed release assembly, release lint, and unit tests in CI. Its four embedded bootstrap archives matched the pinned inputs. An independent reproducible rebuild and runtime tests on ARMv7 and x86 remain unverified.

| Signed APK field | Value |
|:---|:---|
| File | `termux-wallpaper-2.0.0-rc.2.apk` |
| Package | `com.termux`, version `0.118.3`, version code `1003` |
| APK SHA-256 | `986bfbf3b87066fa9c951a6f71af410ed79b7556f4951de874be7311314648df` |
| Signing certificate SHA-256 | `b95e825700ca0243d180aa89b08f5f7c167b134e70a6a308baf1114e3097b4c1` |

En RC2 pasaron la instalación limpia en x86_64 y ARM64 y la actualización desde RC1 en x86_64. En el Pixel 9 se verificó el arranque inicial, PCRE2 10.49 y la persistencia del fondo al reabrir Termux.

[Bootstrap verification and source index / Verificación y fuentes del bootstrap](BOOTSTRAP-SOURCE-RC2.md)

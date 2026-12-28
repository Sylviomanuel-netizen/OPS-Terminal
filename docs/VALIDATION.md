# Validation | Validación

## HD10

**Hypr Shell · `2.0.0-hd.2` (1006) · Source preview**. The results below cover the HD10 app code. The images in the README use the workspace renderer with simulated shell output.

| Test | Result |
| --- | --- |
| Host tests | Passed. Layout bounds and paging, session ordering, workspace movement, theme round trips, and supported requests. The layout suite includes 20,000 randomized cases. |
| Host simulation | Passed. The shell client, five layouts, focus, zoom, swap, style editor, exit handling, classic mode and inline image checks ran against stand-ins for the Android UI. |
| Local Android build | Release assembly, release lint, unit tests, the bundled `hypr` client and four bootstrap archive checks passed. |
| In-place upgrade on one ARM64 Android device | The installed app matched the signed HD10 candidate. The app UID, companion APKs, wallpaper file, package database and selected files were unchanged after the upgrade from HD09. |
| Full app on hardware | Pending. Verify the keyboard, rotation, session movement, theme persistence, wallpaper, inline images and companion integration using the [test checklist](TILES.md#hardware-checks). |
| Additional devices | A clean HD10 installation and wider device coverage are still pending. |

**Resumen en español** · Pasaron la compilación local, las pruebas del entorno simulado y la actualización de HD09 a HD10 en un dispositivo ARM64. Se conservaron el fondo, la base de datos de paquetes y los archivos comprobados. Falta validar los controles de la aplicación completa en el teléfono y probar una instalación limpia. [Pruebas en el teléfono](TILES.es.md#pruebas)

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

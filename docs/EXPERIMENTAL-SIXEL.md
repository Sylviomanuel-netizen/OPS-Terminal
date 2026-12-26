# OPS Terminal — experimental Sixel graphics (RC3)
 
This experimental branch adds pixel graphics for Sixel-capable tools such as Chafa. It is based on the existing wallpaper RC3 source. No wallpaper assets, settings, signing, package identity, or application release version are changed. It is not a replacement for the stable RC3 APK.
 
## Scope
- Streams DCS Sixel data directly into a bounded raster decoder instead of the legacy 8 KiB DCS string buffer.
- Handles RGB/HLS palette definitions, repeats, raster dimensions, bands and transparent background mode.
- Stores bitmap slices in terminal cells, including scrollback, and draws the actual pixel raster via Android Canvas.
- Announces Sixel capability in primary device attributes. Kitty and iTerm2 image protocols are not implemented by this port.
- Rejects malformed/oversized streams without dumping the encoded data into the terminal display. CAN/SUB or ESC-backslash terminate a DCS sequence.
- Maximum decoded raster: 4096 pixels per axis, 4,194,304 total pixels; 16 MiB input, bounded raster work. Each terminal buffer retains at most 32 images and 32 MiB of pixel data. Older images may be evicted; resize/reset removes inline images. Bitmap cells are rendered at terminal-cell geometry, not arbitrarily larger than its viewport.
 
The bitmap-cell architecture is adapted from the official Termux graphics implementation (Matan Ziv-Av and agnostic-apollo), commit [3b270134a50ee50804fc722f6e17d3eac7e12407](https://github.com/termux/termux-app/commit/3b270134a50ee50804fc722f6e17d3eac7e12407). The bounded streaming decoder is an RC3-specific adaptation. Existing project license applies; no third-party APK binaries have been imported.
 
## Validation gates
1. Run the existing CI unit tests and debug APK build.
2. Use the disposable Termux wallpaper emulator first. Preserve the stable APK, data, and known-working snapshot; do not install the experimental build over the physical phone.
3. Confirm normal shell output and both wallpaper modes remain functional.
4. Install Chafa inside the test terminal (if needed):
   ```sh
   pkg install chafa
   ```
5. Test a known local image:
   ```sh
   chafa -f sixels --size 60x30 /path/to/image.png
   ```
   Test automatic format selection separately with `chafa /path/to/image.png`. Check the actual image, prompt after the image, scrolling, clear, resize, alternate screen, and repeated rendering.
6. Test malformed/oversized sequences and memory use. No raw Sixel payload should appear as text. Use an emulator snapshot for recovery.
 
Local verification used Java 21 with Java 11 source/target settings and lightweight Android graphics/JUnit test doubles. This confirms decoder logic and a simulated rendering path, not real Android Canvas behavior or APK compatibility. Real-device validation and a stable release require a separate approval.

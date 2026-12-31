![OPS TERMINAL — BLACKARCH OPS](assets/ops-terminal-aurora-banner.png)

<p align="center"><img src="art/ops-terminal.svg" width="76" alt="OPS TERMINAL"></p>
<h1 align="center">OPS TERMINAL</h1>
<p align="center"><strong>BLACKARCH OPS | Research &amp; Investigation</strong></p>

<p align="center">
  <a href="https://blackarch.org/"><img alt="BlackArch" src="https://img.shields.io/badge/BlackArch-101015?style=for-the-badge&amp;logo=archlinux&amp;logoColor=E82127"></a>
  <a href="https://github.com/termux/termux-app"><img alt="Termux" src="https://img.shields.io/badge/Termux-101015?style=for-the-badge&amp;logo=gnubash&amp;logoColor=E82127"></a>
  <img alt="Android" src="https://img.shields.io/badge/Android-101015?style=for-the-badge&amp;logo=android&amp;logoColor=22D3EE">
  <img alt="Native wallpaper" src="https://img.shields.io/badge/Native_Wallpaper-101015?style=for-the-badge&amp;logoColor=22D3EE">
  <a href="LICENSE.md"><img alt="GPL 3.0 only" src="https://img.shields.io/badge/GPL--3.0--only-101015?style=for-the-badge&amp;logo=gnu&amp;logoColor=E82127"></a>
</p>

[Español](README.es.md) · [Validation](docs/VALIDATION.md) · [Roadmap](ROADMAP.md) · [BLACKARCH OPS profile](https://github.com/Sylviomanuel-netizen)

## HD10.3 · HD Motion & Pane Preview

Loop a local GIF or MP4 as your wallpaper, or run `hypr play "clip.mp4"` to preview it once inside a pane. Both modes are silent and support clips up to 15 seconds. [Playback guide and limits](docs/HD10.3.md)

Keep one continuous background behind your terminal, extra keys and translucent keyboard. OPS Terminal is an independent fork of [Termux 0.118.3](https://github.com/termux/termux-app) with no official affiliation to Termux or BlackArch Linux.

**[Download from GitHub Releases](https://github.com/Sylviomanuel-netizen/OPS-Terminal/releases)** · [Install and verify](docs/HD10.3.md#verify) · [Test results](docs/VALIDATION.md#hd103)

HD10.3 is `v2.0.0-hd.5` (1009). [Download APK](https://github.com/Sylviomanuel-netizen/OPS-Terminal/releases/download/v2.0.0-hd.5/OPS-TERMINAL-2.0.0-hd.5-HD.apk). Already using `com.termux`? Back up and check the signer before updating. Keep your current installation if the signatures differ.

## 01 / Hypr Shell

<p align="center"><a href="assets/hd10.3/stack-cava.mp4"><img src="assets/hd10.3/stack-cava.webp" width="432" alt="Stack layout with the player above CAVA"></a></p>

Run `cava` in the second pane while music plays in the first. [Watch the silent demo · 12 s](assets/hd10.3/stack-cava.mp4)

Organize live shells across three workspaces with five layouts and seven themes. The app starts in classic mode. Tiling runs inside Android without root or a desktop server.

<p align="center">
  <a href="assets/hd10.1/aurora.webp"><img src="assets/hd10.1/aurora.webp" width="24%" alt="Moto · Aurora · 1 shell"></a>
  <a href="assets/hd10.1/stack.webp"><img src="assets/hd10.1/stack.webp" width="24%" alt="Moto · Stack · 2 shells"></a>
  <a href="assets/hd10.1/monochrome.webp"><img src="assets/hd10.1/monochrome.webp" width="24%" alt="Monochrome Stack with the lower shell focused and OPS GLASS visible"></a>
  <a href="assets/hd10.1/ice.webp"><img src="assets/hd10.1/ice.webp" width="24%" alt="Stack with character streams above the focused shell and an ice-blue wallpaper behind OPS GLASS"></a>
</p>

Moto screenshots with [OPS GLASS](https://github.com/Sylviomanuel-netizen/OPS-Glass-Keyboard). The keyboard and wallpaper image are separate from the APK.

1. Run `hypr stack` in a fresh local shell. Tap **+** to add a second pane.
2. Tap a pane to focus it. Hold **2** to move it to workspace 2.
3. Run `hypr style` to change the theme and opacity. Return to classic mode with `hypr off` while keeping your sessions open.

[Controls and shortcuts](docs/TILES.md#controls) · [Themes](docs/TILES.md#themes) · [Inline images and Neofetch](docs/INLINE-IMAGES.md) · [Landscape preview](assets/hypr-dwindle.png)

### Aurora · OPS GLASS × OPS Terminal

<p align="center"><a href="assets/hd10.1/ops-glass-aurora-stack.png"><img src="assets/hd10.1/ops-glass-aurora-stack.png" width="300" alt="Aurora development screenshot showing OPS Terminal Stack and translucent OPS GLASS keys"></a></p>

Development screenshot: two Stack shells, Aurora colors and a continuous wallpaper behind the keyboard. The keyboard is a separate prototype; this image is not a release or a device compatibility claim.

### Monochrome · Stack

<p align="center"><a href="assets/hd10.1/monochrome-stack-keyboard.png"><img src="assets/hd10.1/monochrome-stack-keyboard.png" width="300" alt="Development screenshot showing a black and white Stack layout, geometric wallpaper and monochrome keyboard"></a></p>

Development screenshot showing the monochrome visual treatment and wallpaper continuity behind the keyboard.

### Multicolor · Stack

<p align="center"><a href="assets/hd10.1/multicolor-stack-keyboard.png"><img src="assets/hd10.1/multicolor-stack-keyboard.png" width="300" alt="Development screenshot showing Stack shells and translucent keyboard over a multicolor geometric wallpaper"></a></p>

Development screenshot highlighting wallpaper continuity and translucent keyboard keys over a multicolor background.

### Alpine Sunset · Stack

<p align="center"><a href="assets/hd10.1/alpine-sunset-stack-keyboard.png"><img src="assets/hd10.1/alpine-sunset-stack-keyboard.png" width="300" alt="Development screenshot showing two Stack shells, translucent keyboard and a colorful mountain wallpaper"></a></p>

Development screenshot showing the mountain wallpaper running continuously behind the Stack panels and keyboard.

### Pink / Cyan · Dwindle

<p align="center"><a href="assets/hd10.1/pink-cyan-dwindle-keyboard.jpg"><img src="assets/hd10.1/pink-cyan-dwindle-keyboard.jpg" width="300" alt="Dwindle layout with three terminal panes, pink and cyan accents, and translucent keyboard"></a></p>

User customization example showing three Dwindle shells, the focused pane highlighted in pink and cyan, and continuous wallpaper behind translucent keys. The wallpaper and keyboard shown are separate from the OPS Terminal APK.

### Sol y Juan · Stack

<p align="center"><a href="assets/hd10.3/stack-sol-y-juan.webp"><img src="assets/hd10.3/stack-sol-y-juan.webp" width="300" alt="Two stacked panes over a green dragon and a translucent keyboard with SOL Y JUAN on the space bar"></a></p>

The cyan border and cursor show which pane receives input. The keyboard and wallpaper shown here are available separately.

### Neural Lab

<p align="center"><a href="assets/hd10.3/stack-neural-lab.webp"><img src="assets/hd10.3/stack-neural-lab.webp" width="300" alt="Sol and Juan beneath a red moon behind one terminal pane and a transparent keyboard"></a></p>

The brain hologram extends from the navigation keys down through the number row. The space bar reads **SOL Y JUAN**.

## 02 / Appearance

1. Long-press inside the terminal and select **Set terminal wallpaper**.
2. Open **Wallpaper & transparency** to adjust the wallpaper, grain, extra keys and sessions panel. Drag any slider to preview the result. Turn on **Preview sessions panel** to see the drawer.
3. **Save** keeps the settings. **Cancel** or Back discards changes. **Reset** previews the original settings until you save.
4. Use **Remove terminal wallpaper** to clear the background image. Grain can also be used on a solid background.

**Wallpaper brightness** keeps the previous visibility setting. **Wallpaper opacity** blends the picture with the terminal background. Set it to 0% to hide the picture. **Wallpaper blur** softens the picture before it is drawn. Set blur to 0% to restore the sharp image. The original wallpaper stays on disk unchanged. The default opacity is 100% and blur starts at 0%.

The sliders affect the surfaces behind the controls. Key labels, terminal text and inline images keep their original opacity. At high transparency, text underneath the sessions panel can be distracting. Reduce its transparency for better contrast.

The saved image was still visible after closing and reopening Termux on the clean emulator. The wallpaper renders directly in Termux. [Validation details](docs/VALIDATION.md)

### Recommended font

For the BLACKARCH OPS visual style, we recommend **ShureTechMono Nerd Font Mono** (Regular), the Nerd Fonts–patched version of Share Tech Mono. It is compact and includes monospaced terminal symbols. [Download ShareTechMono from Nerd Fonts](https://github.com/ryanoasis/nerd-fonts/releases/latest/download/ShareTechMono.zip) · [Upstream font catalog and license metadata](https://github.com/ryanoasis/nerd-fonts/blob/master/bin/scripts/lib/fonts.json).

The font is optional, distributed separately by Nerd Fonts under the SIL Open Font License 1.1. It is not included in the OPS Terminal APK.

## 03 / Installation compatibility

The candidate uses a BLACKARCH OPS signing certificate and the package name `com.termux`. An existing installation signed by a different distributor cannot be updated with this APK in place. Termux add-ons that share the app identity also require compatible signatures. Back up an existing Termux environment before planning any migration. [Upstream installation and troubleshooting](README.upstream.md)

## 04 / Build and validation

The source uses JDK 11, Gradle Wrapper 7.2, Android SDK 30 and NDK `22.1.7171670`. The app build pins the bootstrap downloads by SHA-256. Build the release variant with the Gradle wrapper.

```bash
./gradlew :app:assembleRelease
```

The tested APK was signed separately with the project certificate. See the [validation record](docs/VALIDATION.md) for the tested platforms, artifact digests and outstanding checks.

## 05 / References and license

BLACKARCH OPS added native wallpaper controls, inline images and the Hypr Shell workspace to this fork. The Termux project maintains the upstream terminal and package ecosystem. Repository branding identifies the BLACKARCH OPS fork. [Termux upstream](https://github.com/termux/termux-app) · [Upstream README](README.upstream.md) · [BlackArch Android](https://github.com/Sylviomanuel-netizen/BlackArch-Android)

The app source is covered by GPL-3.0-only, with the component exceptions documented upstream. [License notices](LICENSE.md) · [GPLv3 text](COPYING) · [Security policy](SECURITY.md) · [RC2 bootstrap source and licenses](docs/BOOTSTRAP-SOURCE-RC2.md)

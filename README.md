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

## Hypr Shell · HD10 source preview

Arrange live shells across **three workspaces**, choose from **five layouts**, and customize **seven themes**. Classic mode is the default on first use. Tiling runs inside the Android app without root or a separate desktop.

<table>
<tr>
  <th width="32%">Moto · Device screenshot</th>
  <th width="68%">Simulated landscape preview</th>
</tr>
<tr>
  <td align="center">
    <a href="assets/hd10-moto-dwindle.webp"><img src="assets/hd10-moto-dwindle.webp" width="240" alt="Dwindle on a Moto with two terminals, workspace 3 selected and the upper pane focused"></a>
  </td>
  <td>
    <a href="assets/hypr-dwindle.png"><img src="assets/hypr-dwindle.png" width="530" alt="Simulated three-pane Dwindle layout in Hypr Aurora"></a>
    <p><strong>Quick start</strong></p>
    <ol>
      <li>In a new local shell, run <code>hypr</code>. Starting with one shell, tap <strong>+</strong> twice.</li>
      <li>Tap a pane to focus it. Hold <strong>2</strong> to move that shell to workspace 2. Tap <strong>1</strong> to return.</li>
      <li>Tap the mountain or run <code>hypr style</code> to change colors, spacing and opacity. Select <strong>Save</strong> to apply.</li>
      <li>Run <code>hypr off</code> to return to classic mode. The other shells stay open.</li>
    </ol>
    <a href="assets/hypr-portrait.png">View the simulated three-pane portrait layout</a>
  </td>
</tr>
</table>

[Touch controls and keyboard shortcuts](docs/TILES.md#controls) · [Theme codes](docs/TILES.md#themes) · [Testing status](docs/VALIDATION.md#hd10)

An independent fork based on [Termux 0.118.3](https://github.com/termux/termux-app/releases/tag/v0.118.3), maintained and signed by BLACKARCH OPS. This is an unofficial release. The Termux and BlackArch Linux projects are separate from BLACKARCH OPS.

Set, adjust, or remove the terminal wallpaper from the context menu.

**[Inline images and Neofetch](docs/INLINE-IMAGES.md)** · The HD preview on this branch renders local pictures alongside shell output and keeps the wallpaper visible. Build `2.0.0-hd.2` (1006) from source to try it. The RC3 download below predates this feature.

**Updates** · GitHub debug APKs can change signing keys between builds. Keep your existing installation. Only a release APK signed locally with the RC certificate can follow the RC upgrade path. The unsigned HD artifact is for the maintainer.


**Keyboard companion · In development:** [OPS GLASS](https://github.com/Sylviomanuel-netizen/OPS-Glass-Keyboard) is a planned glass-inspired Android keyboard designed to complement OPS Terminal. No APK or compatibility validation is available yet.

## 01 / Project at a glance

| Field | Details |
|:---|:---|
| Source preview | HD10 Hypr Shell · `2.0.0-hd.2` (1006) · [Build and test notes](docs/VALIDATION.md#hd10) |
| Upstream base | Termux `0.118.3`, package `com.termux`. RC1 uses version code `1002`, RC2 uses `1003`, and RC3 uses `1004`. |
| Earlier wallpaper builds | Clean install on Pixel 9 with GrapheneOS (ARM64) and Android 16 x86_64 emulator. RC1 → RC2 passed on x86_64. The signed RC3 APK was installed over RC2 and launched on x86_64 with its SHA-256 verified. |
| Earlier pre-release, without Hypr Shell | [Download RC3](https://github.com/Sylviomanuel-netizen/OPS-Terminal/releases/tag/v2.0.0-rc.3) |

## 02 / Appearance

1. Long-press inside the terminal and select **Set terminal wallpaper**.
2. Open **Wallpaper & transparency** to adjust the wallpaper, grain, extra keys and sessions panel. Drag any slider to preview the result. Turn on **Preview sessions panel** to see the drawer.
3. **Save** keeps the settings. **Cancel** or Back discards changes. **Reset** previews the original settings until you save.
4. Use **Remove terminal wallpaper** to clear the background image. Grain can also be used on a solid background.

**Wallpaper brightness** keeps the previous visibility setting. **Wallpaper opacity** blends the picture with the terminal background. Set it to 0% to hide the picture. **Wallpaper blur** softens the picture before it is drawn. Set blur to 0% to restore the sharp image. The original wallpaper stays on disk unchanged. The default opacity is 100% and blur starts at 0%.

The sliders affect the surfaces behind the controls. Key labels, terminal text and inline images keep their original opacity. At high transparency, text underneath the sessions panel can be distracting. Reduce its transparency for better contrast.

The saved image was still visible after closing and reopening Termux on the clean emulator. The wallpaper renders directly in Termux. [Validation details](docs/VALIDATION.md)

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

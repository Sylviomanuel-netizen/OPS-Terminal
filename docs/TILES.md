# Hypr Shell · HD10

HD10.3 adds [silent pane previews](HD10.3.md) with `hypr play "clip.mp4"`.

[Español](TILES.es.md) · [Controls](#controls) · [Keyboard](#keyboard) · [Themes](#themes) · [Hardware checks](#hardware-checks)

Run `hypr` in a fresh local shell with OPS Terminal visible. Starting with one shell, tap **+** twice. In Dwindle, the main pane sits above two smaller panes in portrait and to their left in landscape. Tap a smaller pane and run `hypr status`. Only that pane should print `OPS · dwindle`.

| Moto · Two sessions | Simulation · Three sessions |
| :---: | :---: |
| <img src="../assets/hd10-moto-dwindle.webp" width="246" alt="Dwindle on a Moto with two terminals, workspace 3 selected and the upper pane focused"> | <img src="../assets/hypr-portrait.png" width="273" alt="Simulated three-pane Dwindle layout in Hypr Aurora"> |

In the Moto screenshot, **3** is the workspace number. The colored border and cursor identify the focused pane. With two shells open, tap **+** once to add a third. If there is room, Dwindle splits the lower pane in two. [Simulated landscape view](../assets/hypr-dwindle.png)

Tiling is optional and runs inside OPS Terminal. It needs no root, Wayland server or additional Android permission. Classic mode is the first-launch default. To turn on tiling without a command, open the session drawer, choose **Tiles & themes**, check **Enable tiled workspace**, then **Save**.

## Commands

| Command | Effect |
| --- | --- |
| `hypr` or `hypr on` | Restore the last tiled layout and leave zoom. |
| `hypr status` | Print the active layout or classic. |
| `hypr stack`, `hypr columns`, `hypr master`, `hypr dwindle`, `hypr float` | Enable tiling and save the named layout. |
| `hypr style` | Open the native theme editor. Save or cancel in the UI. |
| `hypr off` | Keep sessions running and return to a single visible terminal. |

An optional short Bash alias is `alias h=hypr`. It works in the current shell until removed with `unalias h` or until that shell exits. No startup file is changed. If your profile resets PATH or already defines hypr, use `sh "$OPS_HYPR"` and `sh "$OPS_HYPR" off` in a new local shell, or set `alias h='sh "$OPS_HYPR"'` for that session. This command belongs to the integrated build. HD09 and the earlier test apps cannot invoke it.

The app puts its own client in the private files directory under `.ops-hypr-v2/bin` and appends that directory to PATH for ordinary local login shells. The prefix, home, profile files, plugin launches and failsafe paths are left alone. A preexisting mismatched client is preserved and skipped. The UI accepts only predefined layout requests under a private inbox while visible. No shell command is evaluated by Android, and terminal output is never treated as a control request. Processes sharing the app UID and files can request the same UI actions. The command affects the visible workspace, including when invoked from another local pane.

The client waits about three seconds for an acknowledgement and never retries a change automatically. A timeout means delivery is unconfirmed. Check `hypr status` with the app in front. Other app menus can block changes. If needed, use the native drawer.

## Controls

A **session** is one running terminal. A **pane** displays it. A **workspace** groups sessions, and a **page** shows the ones that currently fit. The focused pane has the colored border and receives keyboard input, extra keys, scrolling and selection. The other panes still show live output.

| Target | Tap | Hold or drag |
| --- | --- | --- |
| Mountain | Open **Tiles & themes**. | |
| Another number, 1–3 | Switch workspaces. An empty workspace starts one shell. A dot marks a background workspace with sessions. | Hold a different number to move the focused session there and follow it. |
| Current number | Advance a page or cycle through panes if they all fit. | |
| Center layout button | Choose a layout. | Hold for **Window actions** to advance, swap, zoom or open themes. |
| **+** | Start a new shell on this workspace, up to the app session limit. | |
| Opposing arrows **⇄** | Swap the focused pane with the first on this page. If the first is focused, swap with the second. | |
| Four corners | Zoom the focused pane. Tap again to return. | |
| Inactive pane | Focus it. Tap inside again to request the keyboard. | |
| Active title | Zoom or restore. | Swipe a non-floating title horizontally to navigate pages or panes. |
| Three-dot grip | | Drag the first tiled pane's grip to adjust the split. In Float, drag the floating title to move it or its grip to resize it. |

| Layout | Arrangement | Maximum visible per page |
| --- | --- | --- |
| `hypr dwindle` | Alternate split directions as panes are added. | 4 |
| `hypr master` | One main pane with two smaller panes in the remaining space. | 3 |
| `hypr stack` | One above the other. | 2 |
| `hypr columns` | Side by side. | 2 |
| `hypr float` | A movable pane over a full-size terminal. | 2 |

The keyboard, font size and available space can reduce these counts. Hide the keyboard to get more room. Resizing a terminal can reflow text and require an inline image redraw. Groups can follow sessions that survive activity recreation. Relaunching the app cannot restore a shell that has ended.

## Keyboard

The on-screen **CTRL** and **ALT** keys modify input for the focused shell. For example, **Ctrl+A** moves to the start of the line in standard Bash editing. Use the top bar for workspace controls.

On a physical keyboard with hardware shortcuts enabled, hold **Ctrl+Alt** and press a key below. These shortcuts follow the app's session list, which can cross workspace boundaries. The number keys here select sessions. The numbers on the toolbar select workspaces.

| Key with Ctrl+Alt | Action |
| --- | --- |
| **C** | Create a shell. |
| **N** or **↓** / **P** or **↑** | Next / previous session. |
| **1–9** | Select a session by number. |
| **R** | Rename this session. |
| **→** / **←** | Open / close the session drawer. |
| **K** / **M** | Toggle the soft keyboard / open the context menu. |
| **+** / **−** | Increase / decrease font size. |
| **U** / **V** | Select a URL / paste into the shell. |

HD10 provides layout selection through the bar and the `hypr` command. Moving, swapping and zooming panes use the touch controls above. Desktop Hyprland Super-key bindings are not included.

## Themes

Run `hypr style` or tap the mountain. Tap the current theme name, choose a preset and adjust **Gap**, **Corners**, **Focused background** and **Other backgrounds**. **Save** applies the draft. **Cancel** discards it. In classic mode, also check **Enable tiled workspace** to show the theme.

Hypr Aurora uses a mint-to-violet border and a moonlit landscape. A personal wallpaper takes precedence. Themes set default text, pane and cursor colors. Applications can still specify their own ANSI colors.

| Preset | Copyable theme code |
| --- | --- |
| BlackArch Red | `OPS1:FF4958:F1EDF0:100C10:7:10:62:78` |
| Stealth Amber | `OPS1:FFBD48:FFE8B4:120F08:5:4:76:88` |
| Cyberpunk | `OPS1:FA70D6:91F4FF:170D28:8:14:65:83` |
| Matrix | `OPS1:53EF8E:A2F9B6:031108:4:2:76:84` |
| OLED Black | `OPS1:F0F0F0:FFFFFF:000000:2:0:100:100` |
| Glacier | `OPS1:63DBFF:D4EFFF:061520:8:12:66:83` |
| Hypr Aurora | `OPS1:58F5D5:EBF6FF:080E1D:9:13:56:70` |

For custom colors, select **Theme code**, replace the code, tap **Use theme**, then **Save**. **Copy** exports the current draft. Paste codes in the editor, outside the shell. Each code has seven fields after `OPS1`, separated by colons.

| Fields in order | Values |
| --- | --- |
| 1–3 | Accent and cursor, default text, pane background. Use six hexadecimal RGB digits each, without `#`. |
| 4–5 | Gap in dp (0–20), corner radius in dp (0–24). |
| 6–7 | Focused and other pane background opacity (0–100 percent). |

Example for a red border, pale text and a matte black background is `OPS1:FF4958:F1EDF0:000000:6:10:100:100`. The codes contain only the listed appearance fields. Layout, animation, split, floating size and wallpaper stay separate.

## Hardware checks

1. Run `hypr dwindle` and start three shells. Run `tty` in each to check for separate terminals. Verify input, zoom, restore, swap and the split grip.
2. Hold **2** to move one session, switch back to **1** and return to **2**. Check scrollback and keyboard focus. Rotate and try `hypr float` with two shells on the same workspace.
3. Save a preset. Open the editor again, pick a different color and cancel. Check that the saved theme survives rotation and reopening.
4. Run `hypr off`, then `hypr`. Verify the same shells and saved layout. Check the personal wallpaper, inline images, extra keys, composition, physical shortcuts and companion apps. See [current results](VALIDATION.md#hd10).

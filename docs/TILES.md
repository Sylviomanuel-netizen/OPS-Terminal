# OPS Terminal HD10 · Hypr Aurora

This optional workspace arranges native terminal sessions inside the app. It does not replace the Android launcher or run a Wayland compositor. It needs no extra permissions or root.

## 1. Use the shell command

Open a new local login shell in the full HD10 Hypr Shell build and keep the activity visible. Run **hypr** to enable tiling with the saved layout. A fresh setup uses Dwindle and Hypr Aurora. **hypr off** returns to classic without closing any shell. With only one session, use **+** twice for three panes. No extra sessions start automatically.

| Command | Effect |
| --- | --- |
| `hypr` or `hypr on` | Restore the last tiled layout and leave zoom. |
| `hypr status` | Print the active layout or classic. |
| `hypr stack`, `hypr columns`, `hypr master`, `hypr dwindle`, `hypr float` | Enable tiling and save the named layout. |
| `hypr style` | Open the native theme editor. Save or cancel in the UI. |
| `hypr off` | Keep sessions running and return to a single visible terminal. |

An optional short Bash alias is `alias h=hypr`. It works in the current shell until removed with `unalias h` or until that shell exits. No startup file is changed. If your profile resets PATH or already defines hypr, use `sh "$OPS_HYPR"` and `sh "$OPS_HYPR" off` in a new local shell, or set `alias h='sh "$OPS_HYPR"'` for that session. This command belongs to the integrated build. HD09 and the earlier test apps cannot invoke it.

The app puts its own client in the private files directory under `.ops-hypr-v1/bin` and appends that directory to PATH for ordinary local login shells. The prefix, home, profile files, plugin launches and failsafe paths are left alone. A preexisting mismatched client is preserved and skipped. The UI accepts only predefined layout requests under a private inbox while visible. No shell command is evaluated by Android, and terminal output is never treated as a control request. Processes sharing the app UID and files can request the same UI actions. The command affects the visible workspace, including when invoked from another local pane.

The client waits about three seconds for an acknowledgement and never retries a change automatically. A timeout means delivery is unconfirmed. Check `hypr status` with the app in front. Other app menus can block changes. If needed, use the native drawer.

## 2. Open the workspace

The full app still starts in classic mode. Open the session drawer, tap **Tiles & themes**, check **Enable tiled workspace**, choose **Dwindle** and **Hypr Aurora**, then save. Add two shells with **+** if you have only one. In portrait, a generous top pane sits above two smaller ones. Landscape puts the large pane on the left. Existing sessions keep their own shell profiles.

The previously distributed separate Moto lab starts three interactive Android test shells on its first workspace. The login time is a snapshot. Each pane accepts shell commands. A terminal may show a standard system prompt if its shell skips the lab startup file. The test app uses its own storage and settings.

## 3. Controls

| Control | Action |
| --- | --- |
| Mountain at the top left | Open **Tiles & themes**. |
| **1**, **2**, **3** | Switch workspaces. Tapping an empty workspace starts one shell. A small dot marks an occupied background workspace. |
| Hold another number | Move the focused shell to that workspace and follow it. |
| Tap the current number | Go to the next page, or the next pane when all panes fit. |
| Center layout button | Choose Stack, Columns, Master, Dwindle or Float. Hold for a labeled window menu. |
| Plus | Add a shell on the current workspace, up to the host session limit. |
| Opposing arrows | Swap the focused pane with the first. If it is already first, swap with the second. |
| Four corners | Zoom the focused pane. Tap again to restore the layout. The active title also toggles zoom. |
| Inactive pane | Focus its terminal. Tap inside again to raise the soft keyboard. |
| Three dots on the top pane | Drag to adjust the split and release to commit. |
| Floating title | Drag to move. Drag its three dots to resize. |

The active pane owns the keyboard, scrolling and text selection. Other panes show live buffers. Sessions are grouped by handle. Numbered groups are independent of how many panes fit on one page. Titles can be swiped to change pages. If the screen is very short, dismiss the keyboard to reach the top bar. Resizing a PTY can reflow text and may require an inline image redraw.

When the OS recreates the full activity, saved groups refer only to surviving sessions. A fresh launch after process death cannot restore terminated shells. In the lab, closing the activity ends its own test shells.

## 4. Style and recovery

Hypr Aurora uses a mint-to-violet focus border, dark translucent panes, and an original moonlit landscape when no personal wallpaper is loaded. In the full app your loaded wallpaper takes precedence. Explicit ANSI colors are preserved. Other presets include BlackArch Red, Stealth Amber, Cyberpunk, Matrix, OLED Black and Glacier. Changes stay in the editor until saved. The short transition can be disabled.

The **Theme code** dialog copies or accepts a bounded OPS1 palette and size code. It contains no shell history, file paths, wallpaper or commands. The Aurora preset is `OPS1:58F5D5:EBF6FF:080E1D:9:13:56:70`.

To return to classic mode, tap the mountain, clear **Enable tiled workspace** and save. The full app keeps the session drawer. In the lab, use the classic header or long-press the terminal to reopen the editor.

## 5. Hardware checks

1. In the full build, verify `hypr status`, `hypr`, `hypr float`, `hypr off` and `hypr` again. Verify the saved layout, current pane and running sessions. Enter `pwd` in one lower pane and verify only that pane receives it. Zoom, restore and swap. The output should follow the same shell.
2. Hold **2** to move the focused shell. Return to **1**, then **2**. Verify focus, scrollback and keyboard routing. Rotate and try Float.
3. Save a theme, reopen the editor, change a setting and cancel. Confirm the saved theme remains. Try closing a disposable shell. Siblings on the same desk take priority.
4. The full app also needs separate hardware validation of its session service, saved wallpaper, inline images, extra keys, keyboard composition, memory use and companion apps before an everyday upgrade.

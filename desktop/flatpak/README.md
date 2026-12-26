# Prism for Linux and Steam Machine

The Linux preview packages Prism Desktop for x86-64. The Flatpak includes Java and the native media libraries. You can build it on a Linux PC and copy the single `Prism.flatpak` file to your Steam Machine.

## Install

In Desktop Mode, open the bundle with your software center or run these commands from its folder.

```sh
flatpak install --user ./Prism.flatpak
flatpak run com.prism.music
```

Install a newer bundle with `flatpak install --user --or-update ./Prism.flatpak`. This is a local build. The Windows installer and its update checks are disabled on Linux. Windows media controls, Discord's Windows integration and Spotify's embedded browser sign-in are unavailable in this preview.

## Play from Steam

1. In Desktop Mode, add Prism to Steam as a non-Steam game. If it isn't listed, add `/usr/bin/flatpak` and name the shortcut Prism.
2. In the shortcut properties, set **Target** to `/usr/bin/flatpak` and **Launch Options** to `run com.prism.music --fullscreen`. Leave Proton off.
3. Choose Steam Input's **Gamepad** template. Launch Prism from your library. Use **Steam + X** for the on-screen keyboard after opening Search.

Prism also starts fullscreen when it detects Gamescope. Fullscreen launches skip the system tray, so closing the window quits Prism. Desktop Mode keeps your tray preference. The main window and its dialogs accept controller input while focused.

**Click the right stick (R3) or press Menu (☰)** to open Now Playing from any browsing page. Press the same button again or press B to return without interrupting playback. Play/pause gets focus when the player opens. With a controller connected, the title bar shows shortcuts and Home shows track and volume controls. Playback controls stay visible even when the mouse is idle.

If a previous build stays on the spinning Steam logo, stop Prism in Steam before updating. In Desktop Mode, quit any running copy of Prism, including one in the tray. Install the new bundle with `flatpak install --user --or-update ./Prism.flatpak` from its folder, using the downloaded filename. Use `--system` in place of `--user` for a system-wide install. The existing Steam shortcut can stay in place.

| Xbox layout | Action |
| --- | --- |
| D-pad or left stick | Move focus |
| Right stick click (R3) or Menu (Start) | Open or close Now Playing |
| Right stick left / right | Seek back / forward 10 seconds per flick |
| Right stick up / down | Previous / next control in Tab order, including in dialogs |
| A / B | Select / dismiss or go back |
| X / Y | Play or pause / focus Search |
| LB / RB | Previous / next track |
| LT / RT | Lower / raise volume |
| View (Back) | Open Settings |

Use Flatpak 1.15.6 or newer for [input device access](https://docs.flatpak.org/en/latest/sandbox-permissions.html#device-access). For a custom Steam Input keyboard layout, Ctrl+L toggles Now Playing, F7 and F9 seek, and F8 plays or pauses. Navigation uses arrows, Tab, Enter and Escape. Ctrl+K opens Search, Ctrl+Left/Right skips tracks, Ctrl+Down/Up changes volume and Ctrl+comma opens Settings. To prevent duplicate input with that layout, use `run --env=PRISM_GAMEPAD=0 com.prism.music --fullscreen`.

## Build from source

Use a Linux x86-64 machine with JDK 17, Flatpak and flatpak-builder. From the repository root, install the build dependencies once and run the packaging script.

```sh
flatpak remote-add --user --if-not-exists flathub https://flathub.org/repo/flathub.flatpakrepo
flatpak install --user flathub org.freedesktop.Sdk//25.08 org.freedesktop.Platform//25.08
./desktop/flatpak/build.sh
```

The script runs the standalone desktop Gradle build, then uses [the Flatpak manifest](com.prism.music.yml) to package the resulting app image. The output is `desktop/build/flatpak/Prism.flatpak`. The Android SDK is unnecessary. To run directly from source, use `./gradlew -p desktop run` with SDL 3 installed for gamepad support.

## Files and permissions

The sandbox uses X11 or XWayland, GPU acceleration, audio including microphone access, the network for streaming and Prism Connect, input devices for controllers, and read-only access to the Music folder. Sign in with Prism Connect from your phone on the same home network.

Flatpak keeps the library in `~/.var/app/com.prism.music/data/prism`. Linux stores the key for saved accounts and pairings in `~/.var/app/com.prism.music/config/prism/accounts.key` with owner-only permissions. This works in Gaming Mode without a desktop keyring. Anyone with access to both directories can open the saved accounts. Keep the key private.

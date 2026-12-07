# Nyawit Launcher (LauncherTv)

An Android TV launcher built with Jetpack Compose and MVI (`dev.nyawit.launcher`). Designed for D-pad remote navigation with 20 Dark & Light theme styles (each with its own dedicated UI components and CC0/Public Domain default background), a 3D centered horizontal app carousel, category filters, custom wallpaper blur & ambient clock mode, and automatic Day/Night theming.

## Modules

| Module | Purpose |
|---|---|
| `:app` | Composition root, `MainActivity`, navigation stack, `AppGraph`, `BootReceiver` |
| `:domain` | Pure Kotlin/JVM models, launcher rules, and ports |
| `:platform` | Android adapters: `PackageManager`, `SharedPreferences`, clock, wallpaper/blur, system status |
| `:core:ui` | Compose design system, MVI base (`MviViewModel`, `MviHost`), `TvCenterCarousel`, `TvList`, 20 style components |
| `:core:utils` | Clock & date formatting utilities |
| `:feature:home` | Home carousel, status bar shortcuts, tile menu, category picker, rename, ambient mode |
| `:feature:settings` | Two-pane TV Settings hub (Appearance, Hide Apps, Wallpaper & Ambient, Search, Auto Start, About) |

Dependencies strictly point downward: `:domain` has zero Android dependencies, and only `:app` wires all modules together.

## Install on Android TV

Download the latest release APK from [GitHub Releases](https://github.com/nyawit-dev/launcher-tv/releases).

1. On your Android TV, open **Settings → Device Preferences → About** and enable Developer Options (press **OK** 7 times on **Build**), then enable **USB debugging** or **Network debugging**.
2. Connect to your TV from your computer:

   ```bash
   adb connect 192.168.1.50:5555
   adb devices
   ```

3. Install the release APK:

   ```bash
   adb install -r nyawit-launcher-v1.0.0-release.apk
   ```

4. Open **Launcher** from your TV's app drawer.

## Set as Default Launcher

The app registers `MAIN` + `HOME` + `DEFAULT` in `AndroidManifest.xml`.

### Option 1: Using the TV remote (recommended)

1. Install the APK.
2. Press the **Home** button on your remote.
3. Choose **Launcher** in the Home app chooser dialog.
4. Select **Always**.

If the dialog does not appear, your TV OEM suppresses the Home chooser; use Option 2.

### Option 2: Using ADB

Set the home activity directly (Android 10+):

```bash
adb shell cmd package set-home-activity dev.nyawit.launcher/.MainActivity
```

Verify the active home component:

```bash
adb shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME
```

If it still points to the stock launcher, disable the stock package (make sure Nyawit Launcher is already installed first):

```bash
# Android TV 5.1–7.1
adb shell pm disable-user --user 0 com.google.android.leanbacklauncher

# Android TV 8.0+
adb shell pm disable-user --user 0 com.google.android.tvlauncher

# Google TV
adb shell pm disable-user --user 0 com.google.android.apps.tv.launcherx
```

On some Google TV devices, disable the setup wizard recovery screen if prompted:

```bash
adb shell pm disable-user --user 0 com.google.android.tungsten.setupwraith/.RecoveryActivity
```

### Restore the stock launcher

```bash
adb shell pm enable com.google.android.tvlauncher
```

> **Important:** Do not uninstall Nyawit Launcher while the stock launcher is disabled, otherwise pressing **Home** will have no target activity. On Fire TV devices, use **Launcher Manager** instead of disabling the stock launcher via ADB.

## Auto Start After Boot

In **Settings → Auto start**, choose an app to launch automatically once after TV boot (`RECEIVE_BOOT_COMPLETED` via `BootReceiver`). Some Android TV firmware versions restrict background activity launches; behavior depends on system OEM policies.

## Development Architecture

Every feature follows the same MVI flow:

```
Contract (State, Intent, Effect) → Pure Reducer → ViewModel → Compose Screen
```

- Business rules and port interfaces live in `:domain`, Android adapters live in `:platform`, and UI screens never access Android APIs directly.
- Add new features as packages under `:feature:*`, define ports in `:domain`, implement adapters in `:platform`, and wire them in `AppGraph`.

## License

This project is licensed under the **GNU General Public License v3.0 (GPL-3.0)** — see the [LICENSE](LICENSE) file for full details.

Bundled default background images under `core/ui/src/main/res/drawable-nodpi/` are sourced from CC0 / Public Domain assets (Wikimedia Commons, NASA/ESA, and pre-2017 CC0 Unsplash uploads).

## 🤝 Contributing

We welcome contributions! Please see [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines on:

- Code style and PR process
- Platform-specific testing
- How to add new transport support

## ☕ Donate

If this project helps yours, consider supporting development with a coffee:

**Trakteer**

👉 https://trakteer.id/ringga_dev/gift

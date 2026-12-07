# Contributing to Nyawit Launcher

Thank you for your interest in contributing to **LauncherTv (Nyawit Launcher)**!

## Code style and PR process

1. **Kotlin & Compose conventions**
   - Follow `kotlin.code.style=official` (configured in `gradle.properties`).
   - Keep module dependencies strictly layered:
     - `:domain` must remain pure Kotlin/JVM with zero Android framework dependencies.
     - `:platform` implements Android adapters for `:domain` ports.
     - `:core:ui` contains design-system primitives, MVI base (`MviViewModel`, `MviHost`), and per-style UI components.
     - `:feature:*` implements MVI screens (`Contract` -> pure `Reducer` -> `ViewModel` -> Compose `Screen`).
   - Every `ThemeStyle` must have its own standalone `ThemeStyleComponent` file under `core/ui/src/main/java/dev/nyawit/core/ui/designsystem/styles/<stylename>/` without sharing custom components between styles.
2. **Localization & resources**
   - Add strings in both `values/strings.xml` (English) and `values-in/strings.xml` (Indonesian).
   - Keep bundled backdrop assets under `core/ui/src/main/res/drawable-nodpi/` CC0 or Public Domain.
3. **Pull Request process**
   - Create a focused branch from `main`.
   - Ensure unit tests and debug APK build pass before pushing:
     ```bash
     ./gradlew test assembleDebug
     ```
   - Open a Pull Request describing the change and attach screenshots or TV D-pad verification notes for UI updates.

## Platform-specific testing

- **JVM unit tests** (domain rules, theme style uniqueness, reducers):
  ```bash
  ./gradlew :domain:test :core:utils:testDebugUnitTest :core:ui:testDebugUnitTest :feature:home:testDebugUnitTest :feature:settings:testDebugUnitTest
  ```
- **Release R8 / ProGuard verification**:
  ```bash
  ./gradlew :app:assembleRelease
  ```
- **Android TV / D-pad manual verification** (emulator or physical Android TV via ADB):
  - Verify D-pad `Left`/`Right`/`Up`/`Down`/`DPAD_CENTER`/Long-press `OK` and `Back` navigation without focus traps on `HomeScreen` and `SettingsScreen`.
  - Verify external intents (Wi-Fi, Bluetooth, System Settings, Uninstall) return cleanly to `MainActivity` on pressing `Back`.

## How to add new transport support

To add a new network, connectivity, or hardware transport/status signal (for example VPN, Cellular/tethering, or USB storage):

1. **Extend the domain model** (`domain/src/main/kotlin/dev/nyawit/domain/system/SystemStatus.kt`):
   - Add the new enum entry to `NetworkType` (or field on `SystemStatus`) without referencing Android APIs.
2. **Update the platform monitor** (`platform/src/main/java/dev/nyawit/platform/system/AndroidSystemStatusMonitor.kt`):
   - Inspect `NetworkCapabilities` (e.g., `TRANSPORT_VPN`, `TRANSPORT_CELLULAR`) or register the corresponding Android system callback/receiver inside `observe()`.
   - Guard optional/restricted hardware services cleanly so devices lacking that hardware or permission never throw.
3. **Add iconography & UI indicator** (`core/ui/.../AppIcons.kt` & `feature/home/.../HomeScreen.kt`):
   - Add a vector icon in `AppIcons` and map the new `NetworkType` / status in `TopBar`, plus corresponding intents/effects in `HomeContract.kt`, `HomeReducer.kt`, and `MainActivity.kt` if clicking the indicator opens a system screen.
4. **Add unit tests**:
   - Cover the new state/effect transitions in `feature/home/src/test/java/dev/nyawit/feature/home/HomeReducerTest.kt`.

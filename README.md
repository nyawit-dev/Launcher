# LauncherTv — Nyawit Launcher

Launcher Android TV dengan Compose dan MVI. Package `dev.nyawit.launcher`, tampilan TV
berbasis D-pad (tanpa touchscreen), dengan port arsitektur lama ke modul terpisah.

## Modul

| Modul | Isi |
|---|---|
| `:app` | Composition root, `MainActivity`, navigasi, `AppGraph`, `BootReceiver` |
| `:domain` | Kotlin JVM murni: model, aturan launcher, port |
| `:platform` | Adapter Android: PackageManager, SharedPreferences, clock, wallpaper |
| `:core:ui` | Design system Compose, MVI base (`MviViewModel`, `MviHost`), `TvList` |
| `:core:utils` | Format jam/tanggal |
| `:feature:home` | Home screen, tile, move mode, tile menu |
| `:feature:settings` | Settings, appearance, hide apps, wallpaper, search, auto-start, about |

Dependency hanya mengarah ke bawah: `:domain` tidak bergantung apa pun, dan hanya `:app`
yang mengetahui semua modul.

## Versi & build code

Versi aplikasi diatur di [`gradle.properties`](gradle.properties), bukan di `build.gradle.kts`:

```properties
launcher.versionCode=1
launcher.versionName=1.0
```

`app/build.gradle.kts` membacanya:

```kotlin
val launcherVersionCode = providers.gradleProperty("launcher.versionCode").getOrElse("1").toInt()
val launcherVersionName = providers.gradleProperty("launcher.versionName").getOrElse("1.0")
```

Cara mengubahnya:

1. Buka `gradle.properties`.
2. Naikkan `launcher.versionCode` satu angka setiap rilis (Android menolak memasang APK
   dengan code yang sama atau lebih kecil di atas versi yang sudah terpasang).
3. Ubah `launcher.versionName` menjadi versi yang ditampilkan ke pengguna.
4. Sync/rebuild. `versionName` otomatis tampil di layar **About** dan di daftar app TV.

Contoh untuk rilis berikutnya:

```properties
launcher.versionCode=2
launcher.versionName=1.1
```

## Build

Kebutuhan:

- JDK yang didukung Gradle (project ini memakai Java 11 sebagai target kompilasi).
- Android SDK dengan platform yang dipakai `compileSdk` (37).
- `local.properties` berisi `sdk.dir=...` ke Android SDK.

Dari root project (`D:\Android\project\LauncherTv`):

```bat
:: APK debug (langsung bisa dipasang)
.\gradlew.bat :app:assembleDebug

:: APK release (unsigned sampai signing dikonfigurasi)
.\gradlew.bat :app:assembleRelease
```

Hasil:

```
app\build\outputs\apk\debug\app-debug.apk
app\build\outputs\apk\release\app-release-unsigned.apk
```

Menjalankan semua check:

```bat
.\gradlew.bat :domain:test :core:ui:testDebugUnitTest :core:utils:testDebugUnitTest :feature:home:testDebugUnitTest :feature:settings:testDebugUnitTest
```

Untuk distribusi release, tambahkan signing config (keystore) di `app/build.gradle.kts`
atau tanda tangani APK-nya dengan `apksigner`.

## Instal ke Android TV

1. Di TV, buka **Settings → Device Preferences → About** dan aktifkan developer options
   (tekan 7 kali pada Build), lalu aktifkan **USB debugging** atau **Network debugging**.
2. Cari IP TV, lalu hubungkan dari komputer:

   ```bat
   adb connect 192.168.1.50:5555
   adb devices
   ```

3. Pasang APK-nya:

   ```bat
   adb install -r app\build\outputs\apk\debug\app-debug.apk
   ```

   Ganti path dengan APK release yang sudah ditandatangani bila ada.

4. Buka app dari daftar aplikasi TV untuk mencobanya.

## Menjadikan launcher default

App ini sudah mendaftar sebagai home screen lewat intent filter `MAIN` + `HOME` +
`DEFAULT` di `AndroidManifest.xml`.

### Cara 1: dari remote (paling mudah)

1. Pasang APK.
2. Tekan tombol **Home** di remote.
3. Pilih **Launcher** pada dialog pemilihan home app.
4. Pilih **Always** / **Selalu**.

Jika tidak ada dialog, berarti TV punya home app bawaan yang tidak menawarkan pilihan;
gunakan cara 2.

### Cara 2: lewat adb

Set home activity langsung (Android 10+):

```bat
adb shell cmd package set-home-activity dev.nyawit.launcher/.MainActivity
```

Cek hasilnya:

```bat
adb shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME
```

Jika masih menunjuk launcher bawaan, nonaktifkan launcher bawaan (pastikan LauncherTv
sudah terpasang sebelum melakukannya):

```bat
:: Android TV 5.1–7.1
adb shell pm disable-user --user 0 com.google.android.leanbacklauncher

:: Android TV 8.0+
adb shell pm disable-user --user 0 com.google.android.tvlauncher

:: Google TV
adb shell pm disable-user --user 0 com.google.android.apps.tv.launcherx
```

Pada beberapa perangkat Google TV, setelah launcher bawaan dinonaktifkan masih muncul
layar recovery setup wizard. Nonaktifkan juga:

```bat
adb shell pm disable-user --user 0 com.google.android.tungsten.setupwraith/.RecoveryActivity
```

Tekan **Home** lagi; LauncherTv sekarang jadi home screen.

### Mengembalikan launcher bawaan

```bat
adb shell pm enable com.google.android.tvlauncher
```

Sesuaikan nama package dengan perangkat Anda.

> **Penting:** jangan uninstall LauncherTv selama launcher bawaan masih dinonaktifkan,
> karena tombol Home tidak punya tujuan lain. Di Fire TV, gunakan **Launcher Manager**
> daripada menonaktifkan launcher bawaan lewat adb.

## Auto start setelah boot

Di **Settings → Auto start**, pilih satu app yang dibuka otomatis sekali setelah TV
selesai boot. Manifest sudah meminta `RECEIVE_BOOT_COMPLETED` dan mendaftarkan
`BootReceiver`. Beberapa versi Android membatasi pembukaan activity dari background;
kalau app tidak terbuka, batasan sistem yang menolaknya, bukan launcher.

## Struktur pengembangan

Setiap fitur mengikuti alur MVI yang sama:

```
Contract (State, Intent, Effect) → Reducer (fungsi murni) → ViewModel → Screen (Compose)
```

- Aturan dan port tinggal di `:domain`, adapter Android di `:platform`, dan tidak ada
  layar yang menyentuh API Android secara langsung.
- Tambah fitur baru sebagai package di `:feature:*`, port-nya di `:domain`, adapter-nya
  di `:platform`, dan daftarkan di `AppGraph`.

## 🤝 Contributing

We welcome contributions! Please see [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines on:

- Code style and PR process
- Platform-specific testing
- How to add new transport support

## ☕ Donasi

Jika library ini membantu proyek Anda, dukung pengembangan dengan mentraktir kopi:

**Trakteer Saya**

👉 https://trakteer.id/ringga_dev/gift

package dev.nyawit.launcher.di

import android.content.Context
import android.content.Intent
import dev.nyawit.domain.account.GoogleAccountStore
import dev.nyawit.domain.appearance.AppearanceSettings
import dev.nyawit.domain.apps.AppArrangements
import dev.nyawit.domain.apps.AppCustomizations
import dev.nyawit.domain.apps.AutoStartSettings
import dev.nyawit.domain.apps.IconPackStore
import dev.nyawit.domain.apps.InstalledApps
import dev.nyawit.domain.backup.BackupManager
import dev.nyawit.domain.clock.Clock
import dev.nyawit.domain.companion.WebCompanionServer
import dev.nyawit.domain.launcher.DefaultLauncherController
import dev.nyawit.domain.media.NowPlayingMonitor
import dev.nyawit.domain.pictures.WallpaperSettings
import dev.nyawit.domain.security.SecuritySettings
import dev.nyawit.domain.shortcuts.ShortcutStore
import dev.nyawit.domain.system.SystemStatusMonitor
import dev.nyawit.domain.update.AppUpdater
import dev.nyawit.domain.weather.WeatherRepository
import dev.nyawit.platform.apps.AppArtworks
import dev.nyawit.platform.launcher.AndroidDefaultLauncherController
import dev.nyawit.platform.pictures.WallpaperImages
import org.koin.core.KoinApplication
import org.koin.dsl.koinApplication

/**
 * Composition root: owns the Koin container ([appModule]) and hands each screen its adapters.
 * The surface is what it was before Koin — every property resolves the same singleton the
 * container creates on first use, so startup only pays for what the first screen needs.
 */
class AppGraph(context: Context) {

    private val koinApp: KoinApplication = koinApplication {
        modules(appModule(context.applicationContext))
    }

    val installedApps: InstalledApps by lazy { koinApp.koin.get() }

    val clock: Clock by lazy { koinApp.koin.get() }

    val appearanceSettings: AppearanceSettings by lazy { koinApp.koin.get() }

    val appArrangements: AppArrangements by lazy { koinApp.koin.get() }

    val appCustomizations: AppCustomizations by lazy { koinApp.koin.get() }

    val wallpaperSettings: WallpaperSettings by lazy { koinApp.koin.get() }

    val autoStartSettings: AutoStartSettings by lazy { koinApp.koin.get() }

    val googleAccountStore: GoogleAccountStore by lazy { koinApp.koin.get() }

    val systemStatusMonitor: SystemStatusMonitor by lazy { koinApp.koin.get() }

    /** Checks GitHub Releases for a newer build, downloads it, and opens the system installer. */
    val appUpdater: AppUpdater by lazy { koinApp.koin.get() }

    /** Exports and imports launcher configuration as portable JSON. */
    val backupManager: BackupManager by lazy { koinApp.koin.get() }

    /** Discovers installed icon packs and resolves themed icons. */
    val iconPackStore: IconPackStore by lazy { koinApp.koin.get() }

    /** Manages PIN lock, Settings lock, per-app lock, and Kid Mode. */
    val securitySettings: SecuritySettings by lazy { koinApp.koin.get() }

    /** Stores and observes custom virtual shortcut tiles. */
    val shortcutStore: ShortcutStore by lazy { koinApp.koin.get() }

    /** Fetches weather forecasts and persists weather widget configuration. */
    val weatherRepository: WeatherRepository by lazy { koinApp.koin.get() }

    /** Observes active MediaSession playback and exposes transport controls. */
    val nowPlayingMonitor: NowPlayingMonitor by lazy { koinApp.koin.get() }

    /** Controls the local Wi-Fi Web Companion HTTP server. */
    val webCompanionServer: WebCompanionServer by lazy { koinApp.koin.get() }

    /** Draws the wallpaper from the picture the user chose. */
    val wallpaperImages: WallpaperImages by lazy { koinApp.koin.get() }

    /** Loads cached app icons and TV banners without requiring extra permissions. */
    val appArtworks: AppArtworks by lazy { koinApp.koin.get() }

    /** Inspects default Home status and manages No-ADB default launcher onboarding. */
    val defaultLauncherController: DefaultLauncherController by lazy { koinApp.koin.get() }

    /** Builds ordered candidate Intents for opening the system default Home chooser. */
    fun buildDefaultHomeIntents(): List<Intent> =
        koinApp.koin.get<AndroidDefaultLauncherController>().buildDefaultHomeIntents()
}

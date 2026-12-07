package dev.nyawit.launcher.di

import android.content.Context
import dev.nyawit.domain.account.GoogleAccountStore
import dev.nyawit.domain.appearance.AppearanceSettings
import dev.nyawit.domain.apps.AppArrangements
import dev.nyawit.domain.apps.AppCustomizations
import dev.nyawit.domain.apps.AutoStartSettings
import dev.nyawit.domain.apps.InstalledApps
import dev.nyawit.domain.clock.Clock
import dev.nyawit.domain.pictures.WallpaperSettings
import dev.nyawit.domain.system.SystemStatusMonitor
import dev.nyawit.domain.update.AppUpdater
import dev.nyawit.platform.apps.AppArtworks
import dev.nyawit.platform.pictures.WallpaperImages
import org.koin.core.KoinApplication
import org.koin.core.context.koinApplication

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

    /** Draws the wallpaper from the picture the user chose. */
    val wallpaperImages: WallpaperImages by lazy { koinApp.koin.get() }

    /** Loads cached app icons and TV banners without requiring extra permissions. */
    val appArtworks: AppArtworks by lazy { koinApp.koin.get() }
}

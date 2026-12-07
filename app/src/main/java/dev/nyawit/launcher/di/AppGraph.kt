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
import dev.nyawit.platform.account.AndroidGoogleAccountStore
import dev.nyawit.platform.appearance.PreferencesAppearanceSettings
import dev.nyawit.platform.apps.AppArtworks
import dev.nyawit.platform.apps.PackageManagerInstalledApps
import dev.nyawit.platform.apps.PreferencesAppArrangements
import dev.nyawit.platform.apps.PreferencesAppCustomizations
import dev.nyawit.platform.apps.PreferencesAutoStart
import dev.nyawit.platform.clock.AndroidClock
import dev.nyawit.platform.pictures.PreferencesWallpaperSettings
import dev.nyawit.platform.pictures.WallpaperImages
import dev.nyawit.platform.system.AndroidSystemStatusMonitor
import dev.nyawit.platform.update.GithubAppUpdater

/**
 * Composition root: the only place that creates adapters and decides which implementation
 * backs each domain port. Everything is created on first use, so startup only pays for what
 * the first screen needs.
 */
class AppGraph(context: Context) {

    private val appContext: Context = context.applicationContext

    val installedApps: InstalledApps by lazy { PackageManagerInstalledApps(appContext) }

    val clock: Clock by lazy { AndroidClock(appContext) }

    val appearanceSettings: AppearanceSettings by lazy { PreferencesAppearanceSettings(appContext) }

    val appArrangements: AppArrangements by lazy { PreferencesAppArrangements(appContext) }

    val appCustomizations: AppCustomizations by lazy { PreferencesAppCustomizations(appContext) }

    val wallpaperSettings: WallpaperSettings by lazy { PreferencesWallpaperSettings(appContext) }

    val autoStartSettings: AutoStartSettings by lazy { PreferencesAutoStart(appContext) }

    val googleAccountStore: GoogleAccountStore by lazy { AndroidGoogleAccountStore(appContext) }

    val systemStatusMonitor: SystemStatusMonitor by lazy { AndroidSystemStatusMonitor(appContext) }

    /** Checks GitHub Releases for a newer build, downloads it, and opens the system installer. */
    val appUpdater: AppUpdater by lazy { GithubAppUpdater(appContext) }

    /** Draws the wallpaper from the picture the user chose. */
    val wallpaperImages: WallpaperImages by lazy { WallpaperImages(appContext) }

    /** Loads cached app icons and TV banners without requiring extra permissions. */
    val appArtworks: AppArtworks by lazy { AppArtworks(appContext) }
}

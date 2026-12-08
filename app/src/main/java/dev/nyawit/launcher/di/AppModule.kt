package dev.nyawit.launcher.di

import android.content.Context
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
import dev.nyawit.platform.account.AndroidGoogleAccountStore
import dev.nyawit.platform.appearance.PreferencesAppearanceSettings
import dev.nyawit.platform.apps.AndroidIconPackStore
import dev.nyawit.platform.apps.AppArtworks
import dev.nyawit.platform.apps.PackageManagerInstalledApps
import dev.nyawit.platform.apps.PreferencesAppArrangements
import dev.nyawit.platform.apps.PreferencesAppCustomizations
import dev.nyawit.platform.apps.PreferencesAutoStart
import dev.nyawit.platform.backup.JsonBackupManager
import dev.nyawit.platform.clock.AndroidClock
import dev.nyawit.platform.companion.LocalWebCompanionServer
import dev.nyawit.platform.launcher.AndroidDefaultLauncherController
import dev.nyawit.platform.media.AndroidNowPlayingMonitor
import dev.nyawit.platform.pictures.PreferencesWallpaperSettings
import dev.nyawit.platform.pictures.WallpaperImages
import dev.nyawit.platform.security.PreferencesSecuritySettings
import dev.nyawit.platform.shortcuts.PreferencesShortcutStore
import dev.nyawit.platform.system.AndroidSystemStatusMonitor
import dev.nyawit.platform.update.GithubAppUpdater
import dev.nyawit.platform.weather.OpenMeteoWeatherRepository
import org.koin.dsl.bind
import org.koin.dsl.module

/**
 * The app's Koin definitions: every domain port bound to its platform adapter, created once
 * per process. [AppGraph] owns the container and hands these out; singletons are still
 * created lazily on first use, so startup only pays for what the first screen needs.
 */
fun appModule(appContext: Context) = module {
    single<InstalledApps> { PackageManagerInstalledApps(appContext) }
    single<Clock> { AndroidClock(appContext) }
    single<AppearanceSettings> { PreferencesAppearanceSettings(appContext) }
    single<AppArrangements> { PreferencesAppArrangements(appContext) }
    single<AppCustomizations> { PreferencesAppCustomizations(appContext) }
    single { AndroidIconPackStore(appContext) } bind IconPackStore::class
    single<WallpaperSettings> { PreferencesWallpaperSettings(appContext) }
    single<AutoStartSettings> { PreferencesAutoStart(appContext) }
    single<GoogleAccountStore> { AndroidGoogleAccountStore(appContext) }
    single<SystemStatusMonitor> { AndroidSystemStatusMonitor(appContext) }
    single<AppUpdater> { GithubAppUpdater(appContext) }
    single<BackupManager> { JsonBackupManager(appContext) }
    single<SecuritySettings> { PreferencesSecuritySettings(appContext) }
    single<ShortcutStore> { PreferencesShortcutStore(appContext) }
    single<WeatherRepository> { OpenMeteoWeatherRepository(appContext) }
    single<NowPlayingMonitor> { AndroidNowPlayingMonitor(appContext) }
    single<WebCompanionServer> { LocalWebCompanionServer(appContext, get(), get(), get(), get(), get()) }
    single { WallpaperImages(appContext) }
    single { AppArtworks(appContext, get()) }
    single { AndroidDefaultLauncherController(appContext) } bind DefaultLauncherController::class
}

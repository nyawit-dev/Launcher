package dev.nyawit.launcher

import android.accounts.AccountManager
import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.nyawit.domain.appearance.Appearance
import dev.nyawit.domain.apps.InstalledApp
import dev.nyawit.feature.home.HomeRoute
import dev.nyawit.feature.home.HomeViewModel
import dev.nyawit.feature.settings.AboutScreen
import dev.nyawit.feature.settings.update.UpdateRoute
import dev.nyawit.feature.settings.update.UpdateViewModel
import dev.nyawit.feature.settings.AutoStartRoute
import dev.nyawit.feature.settings.AutoStartViewModel
import dev.nyawit.feature.settings.SearchRoute
import dev.nyawit.feature.settings.SearchViewModel
import dev.nyawit.feature.settings.SettingsEntry
import dev.nyawit.feature.settings.SettingsScreen
import dev.nyawit.feature.settings.appearance.AppearanceRoute
import dev.nyawit.feature.settings.appearance.AppearanceViewModel
import dev.nyawit.feature.settings.backup.BackupRoute
import dev.nyawit.feature.settings.backup.BackupViewModel
import dev.nyawit.feature.settings.companion.CompanionRoute
import dev.nyawit.feature.settings.companion.CompanionViewModel
import dev.nyawit.feature.settings.hideapps.HideAppsRoute
import dev.nyawit.feature.settings.hideapps.HideAppsViewModel
import dev.nyawit.feature.settings.launcher.DefaultLauncherRoute
import dev.nyawit.feature.settings.launcher.DefaultLauncherViewModel
import dev.nyawit.feature.settings.parental.ParentalRoute
import dev.nyawit.feature.settings.parental.ParentalViewModel
import dev.nyawit.feature.settings.pictures.WallpaperRoute
import dev.nyawit.feature.settings.pictures.WallpaperViewModel
import dev.nyawit.feature.settings.shortcuts.ShortcutsRoute
import dev.nyawit.feature.settings.shortcuts.ShortcutsViewModel
import dev.nyawit.feature.settings.widgets.WidgetsRoute
import dev.nyawit.feature.settings.widgets.WidgetsViewModel
import dev.nyawit.launcher.di.AppGraph
import dev.nyawit.launcher.di.viewModelFactory

/** Top-level screens of the launcher; Back goes up the stack. */
sealed interface Screen {
    data object Home : Screen
    data object Settings : Screen
    data object Search : Screen
}

/**
 * The launcher's screens over one another, the home screen at the bottom. Each screen gets its
 * ViewModel from [graph], and what it asks the platform for is handed to the activity.
 */
@Composable
fun LauncherNav(
    graph: AppGraph,
    versionName: String,
    onOpenApp: (InstalledApp) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onUninstallApp: (String) -> Unit,
    onOpenNetworkSettings: () -> Unit,
    onOpenBluetoothSettings: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onOpenTvInputs: () -> Unit,
) {
    var stack by remember { mutableStateOf<List<Screen>>(listOf(Screen.Home)) }
    val context = LocalContext.current

    val accountPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val email = result.data?.getStringExtra(AccountManager.KEY_ACCOUNT_NAME)
            if (!email.isNullOrBlank()) {
                graph.googleAccountStore.setAccount(email)
            } else {
                graph.googleAccountStore.refresh()
            }
        } else {
            graph.googleAccountStore.refresh()
        }
    }

    fun openAccountPicker() {
        val chooseIntent = AccountManager.newChooseAccountIntent(
            null,
            null,
            arrayOf("com.google"),
            null,
            null,
            null,
            null,
        )
        runCatching {
            accountPickerLauncher.launch(chooseIntent)
        }.onFailure {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_SYNC_SETTINGS))
            }
        }
    }

    fun push(screen: Screen) {
        stack = stack + screen
    }

    fun pop() {
        if (stack.size > 1) stack = stack.dropLast(1)
    }

    BackHandler(enabled = stack.size > 1) { pop() }

    val screenStates = rememberSaveableStateHolder()
    val current = stack.last()

    AnimatedContent(
        targetState = current,
        transitionSpec = {
            (fadeIn() + slideInHorizontally { it / 16 }) togetherWith
                (fadeOut() + slideOutHorizontally { -it / 16 })
        },
        label = "launcherNav",
    ) { screen ->
        screenStates.SaveableStateProvider(screen.toString()) {
            ScreenContent(
                screen = screen,
                graph = graph,
                versionName = versionName,
                onOpenApp = onOpenApp,
                onOpenAppInfo = onOpenAppInfo,
                onUninstallApp = onUninstallApp,
                onOpenNetworkSettings = onOpenNetworkSettings,
                onOpenBluetoothSettings = onOpenBluetoothSettings,
                onOpenSystemSettings = onOpenSystemSettings,
                onOpenTvInputs = onOpenTvInputs,
                onOpenAccountPicker = ::openAccountPicker,
                push = ::push,
            )
        }
    }
}

@Composable
private fun ScreenContent(
    screen: Screen,
    graph: AppGraph,
    versionName: String,
    onOpenApp: (InstalledApp) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onUninstallApp: (String) -> Unit,
    onOpenNetworkSettings: () -> Unit,
    onOpenBluetoothSettings: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onOpenTvInputs: () -> Unit,
    onOpenAccountPicker: () -> Unit,
    push: (Screen) -> Unit,
) {
    when (screen) {
        Screen.Home -> {
            val viewModel: HomeViewModel = viewModel(
                factory = viewModelFactory {
                    HomeViewModel(
                        installedApps = graph.installedApps,
                        arrangements = graph.appArrangements,
                        customizations = graph.appCustomizations,
                        appearanceSettings = graph.appearanceSettings,
                        wallpaperSettings = graph.wallpaperSettings,
                        clock = graph.clock,
                        googleAccountStore = graph.googleAccountStore,
                        systemStatusMonitor = graph.systemStatusMonitor,
                        shortcutStore = graph.shortcutStore,
                        securitySettings = graph.securitySettings,
                        weatherRepository = graph.weatherRepository,
                        nowPlayingMonitor = graph.nowPlayingMonitor,
                    )
                },
            )
            HomeRoute(
                viewModel = viewModel,
                onOpenApp = onOpenApp,
                onOpenSearch = { push(Screen.Search) },
                onOpenSettings = { push(Screen.Settings) },
                onOpenAccountPicker = onOpenAccountPicker,
                onOpenAppInfo = onOpenAppInfo,
                onUninstallApp = onUninstallApp,
                onOpenNetworkSettings = onOpenNetworkSettings,
                onOpenBluetoothSettings = onOpenBluetoothSettings,
                onOpenSystemSettings = onOpenSystemSettings,
                onOpenTvInputs = onOpenTvInputs,
                loadWallpaper = { uri, blurDp -> graph.wallpaperImages.load(uri, blurDp) },
                loadAppIcon = { pkg, act -> graph.appArtworks.load(pkg, act).icon },
                loadAppBanner = { pkg, act -> graph.appArtworks.load(pkg, act).banner },
                loadAppArtwork = { pkg, act, customIcon, customBanner, iconPack ->
                    val art = graph.appArtworks.load(pkg, act, customIcon, customBanner, iconPack)
                    art.icon to art.banner
                },
                saveCustomArtwork = { key, uri, isBanner ->
                    graph.appArtworks.saveCustomArtwork(key, uri, isBanner)
                },
                deleteCustomArtwork = { path -> graph.appArtworks.deleteCustomArtwork(path) },
                invalidateArtwork = { pkg, act -> graph.appArtworks.invalidate(pkg, act) },
                verifyPin = { pin -> graph.securitySettings.verifyPin(pin) },
                onToggleKidMode = { enabled -> graph.securitySettings.setKidMode(enabled) },
            )
        }

        Screen.Search -> {
            val loadAppIcon = rememberThemedAppIconLoader(graph)
            val viewModel: SearchViewModel = viewModel(
                factory = viewModelFactory { SearchViewModel(graph.installedApps) },
            )
            SearchRoute(
                viewModel = viewModel,
                onOpenApp = onOpenApp,
                loadAppIcon = loadAppIcon,
                fullScreen = true,
            )
        }

        Screen.Settings -> {
            val loadAppIcon = rememberThemedAppIconLoader(graph)
            SettingsScreen(
                detailContent = { entry ->
                    when (entry) {
                        SettingsEntry.APPEARANCE -> {
                            val viewModel: AppearanceViewModel = viewModel(
                                factory = viewModelFactory {
                                    AppearanceViewModel(graph.appearanceSettings, graph.iconPackStore)
                                },
                            )
                            AppearanceRoute(viewModel)
                        }

                        SettingsEntry.HIDE_APPS -> {
                            val viewModel: HideAppsViewModel = viewModel(
                                factory = viewModelFactory {
                                    HideAppsViewModel(graph.installedApps, graph.appCustomizations)
                                },
                            )
                            HideAppsRoute(
                                viewModel = viewModel,
                                loadAppIcon = loadAppIcon,
                            )
                        }

                        SettingsEntry.WALLPAPER -> {
                            val viewModel: WallpaperViewModel = viewModel(
                                factory = viewModelFactory {
                                    WallpaperViewModel(graph.wallpaperSettings, graph.appearanceSettings)
                                },
                            )
                            WallpaperRoute(
                                viewModel = viewModel,
                                listFolderImages = { uri -> graph.wallpaperImages.listFolderImages(uri) },
                            )
                        }

                        SettingsEntry.SHORTCUTS -> {
                            val viewModel: ShortcutsViewModel = viewModel(
                                factory = viewModelFactory { ShortcutsViewModel(graph.shortcutStore) },
                            )
                            ShortcutsRoute(viewModel)
                        }

                        SettingsEntry.WIDGETS -> {
                            val viewModel: WidgetsViewModel = viewModel(
                                factory = viewModelFactory {
                                    WidgetsViewModel(graph.weatherRepository, graph.nowPlayingMonitor)
                                },
                            )
                            WidgetsRoute(viewModel)
                        }

                        SettingsEntry.COMPANION -> {
                            val viewModel: CompanionViewModel = viewModel(
                                factory = viewModelFactory {
                                    CompanionViewModel(graph.webCompanionServer)
                                },
                            )
                            CompanionRoute(viewModel)
                        }

                        SettingsEntry.PARENTAL -> {
                            val viewModel: ParentalViewModel = viewModel(
                                factory = viewModelFactory {
                                    ParentalViewModel(graph.installedApps, graph.securitySettings)
                                },
                            )
                            ParentalRoute(
                                viewModel = viewModel,
                                loadAppIcon = loadAppIcon,
                            )
                        }

                        SettingsEntry.SEARCH -> {
                            val viewModel: SearchViewModel = viewModel(
                                factory = viewModelFactory { SearchViewModel(graph.installedApps) },
                            )
                            SearchRoute(
                                viewModel = viewModel,
                                onOpenApp = onOpenApp,
                                loadAppIcon = loadAppIcon,
                                fullScreen = false,
                            )
                        }

                        SettingsEntry.AUTO_START -> {
                            val viewModel: AutoStartViewModel = viewModel(
                                factory = viewModelFactory {
                                    AutoStartViewModel(graph.installedApps, graph.autoStartSettings)
                                },
                            )
                            AutoStartRoute(
                                viewModel = viewModel,
                                loadAppIcon = loadAppIcon,
                            )
                        }

                        SettingsEntry.BACKUP -> {
                            val viewModel: BackupViewModel = viewModel(
                                factory = viewModelFactory {
                                    BackupViewModel(graph.backupManager)
                                },
                            )
                            BackupRoute(viewModel)
                        }

                        SettingsEntry.DEFAULT_LAUNCHER -> {
                            val viewModel: DefaultLauncherViewModel = viewModel(
                                factory = viewModelFactory {
                                    DefaultLauncherViewModel(graph.defaultLauncherController)
                                },
                            )
                            DefaultLauncherRoute(
                                viewModel = viewModel,
                                defaultHomeIntents = { graph.buildDefaultHomeIntents() },
                            )
                        }

                        SettingsEntry.ABOUT -> {
                            val appearance by graph.appearanceSettings.observe()
                                .collectAsStateWithLifecycle(initialValue = Appearance.Default)
                            val updateViewModel: UpdateViewModel = viewModel(
                                factory = viewModelFactory {
                                    UpdateViewModel(graph.appUpdater)
                                },
                            )
                            UpdateRoute(viewModel = updateViewModel) { state, dispatch ->
                                AboutScreen(
                                    versionName = versionName,
                                    themeAppearance = appearance.effectiveTheme(),
                                    updateState = state,
                                    onUpdateIntent = dispatch,
                                )
                            }
                        }
                    }
                },
            )
        }
    }
}

@Composable
private fun rememberThemedAppIconLoader(graph: AppGraph): suspend (String, String) -> Bitmap? {
    val appearance by graph.appearanceSettings.observe()
        .collectAsStateWithLifecycle(initialValue = Appearance.Default)
    val customizations by graph.appCustomizations.observe()
        .collectAsStateWithLifecycle(initialValue = emptyMap())
    val iconPackPackage = appearance.iconPackPackage
    return remember(graph, iconPackPackage, customizations) {
        { pkg, act ->
            val custom = customizations["$pkg/$act"]
            graph.appArtworks.load(
                packageName = pkg,
                activityName = act,
                customIconPath = custom?.customIconPath,
                customBannerPath = custom?.customBannerPath,
                iconPackPackage = iconPackPackage,
            ).icon
        }
    }
}

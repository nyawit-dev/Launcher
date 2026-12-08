package dev.nyawit.feature.home

import androidx.lifecycle.viewModelScope
import dev.nyawit.core.ui.mvi.MviViewModel
import dev.nyawit.domain.account.GoogleAccountStore
import dev.nyawit.domain.appearance.AppearanceSettings
import dev.nyawit.domain.apps.AppArrangements
import dev.nyawit.domain.apps.AppCustomizations
import dev.nyawit.domain.apps.Category
import dev.nyawit.domain.apps.InstalledApps
import dev.nyawit.domain.clock.Clock
import dev.nyawit.domain.media.NowPlayingMonitor
import dev.nyawit.domain.pictures.WallpaperSettings
import dev.nyawit.domain.security.SecuritySettings
import dev.nyawit.domain.shortcuts.ShortcutStore
import dev.nyawit.domain.system.SystemStatusMonitor
import dev.nyawit.domain.weather.WeatherRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * The home screen's MVI loop: it watches the apps, shortcuts, user settings, parental controls,
 * Google account, system connectivity status, and the clock only while the screen is started.
 */
class HomeViewModel(
    private val installedApps: InstalledApps,
    private val arrangements: AppArrangements,
    private val customizations: AppCustomizations,
    private val appearanceSettings: AppearanceSettings,
    private val wallpaperSettings: WallpaperSettings,
    private val clock: Clock,
    private val googleAccountStore: GoogleAccountStore,
    private val systemStatusMonitor: SystemStatusMonitor? = null,
    private val shortcutStore: ShortcutStore? = null,
    private val securitySettings: SecuritySettings? = null,
    private val weatherRepository: WeatherRepository? = null,
    private val nowPlayingMonitor: NowPlayingMonitor? = null,
) : MviViewModel<HomeState, HomeIntent, HomeEffect>(HomeState()) {

    private var watching: Job? = null

    override fun dispatch(intent: HomeIntent) {
        when (intent) {
            HomeIntent.Started -> startWatching()
            HomeIntent.Stopped -> stopWatching()
            is HomeIntent.AppClicked -> {
                if (currentState.move == null &&
                    currentState.menu == null &&
                    currentState.rename == null &&
                    currentState.categoryPicker == null &&
                    currentState.pinPrompt == null &&
                    !(currentState.security.hasPin && intent.key in currentState.security.lockedAppKeys)
                ) {
                    recordAppOpened(intent.key)
                }
                applyIntent(intent)
            }
            is HomeIntent.MenuAction -> when (intent.action) {
                TileAction.OPEN -> {
                    currentState.menu?.let { menu ->
                        if (!(currentState.security.hasPin && menu.appKey in currentState.security.lockedAppKeys)) {
                            recordAppOpened(menu.appKey)
                        }
                    }
                    applyIntent(intent)
                }
                TileAction.PIN -> togglePinFromMenu()
                TileAction.HIDE -> hideFromMenu()
                TileAction.TOGGLE_LOCK -> {
                    currentState.menu?.let { menu ->
                        val lockedNow = menu.appKey in currentState.security.lockedAppKeys
                        securitySettings?.setAppLocked(menu.appKey, !lockedNow)
                    }
                    applyIntent(intent)
                }
                TileAction.CLEAR_CUSTOM_ARTWORK -> {
                    currentState.menu?.let { menu ->
                        customizations.setCustomIcon(menu.appKey, null)
                        customizations.setCustomBanner(menu.appKey, null)
                    }
                    applyIntent(intent)
                }
                TileAction.UNINSTALL -> {
                    val menu = currentState.menu
                    val shortcut = menu?.let { m ->
                        currentState.apps.firstOrNull { it.key == m.appKey }?.app?.shortcut
                    }
                    if (shortcut != null) {
                        shortcutStore?.remove(shortcut.id)
                    }
                    applyIntent(intent)
                }
                else -> applyIntent(intent)
            }
            HomeIntent.ToggleKidModeClicked -> {
                if (!(currentState.security.kidMode && currentState.security.hasPin)) {
                    securitySettings?.setKidMode(!currentState.security.kidMode)
                }
                applyIntent(intent)
            }
            HomeIntent.PinVerified -> {
                when (val prompt = currentState.pinPrompt) {
                    is PinPrompt.OpenApp -> recordAppOpened(prompt.app.key)
                    PinPrompt.ToggleKidMode -> securitySettings?.setKidMode(!currentState.security.kidMode)
                    PinPrompt.OpenSettings, null -> Unit
                }
                applyIntent(intent)
            }
            is HomeIntent.SetCustomArtwork -> {
                if (intent.isBanner) {
                    customizations.setCustomBanner(intent.key, intent.path)
                } else {
                    customizations.setCustomIcon(intent.key, intent.path)
                }
                applyIntent(intent)
            }
            is HomeIntent.ClearCustomArtwork -> {
                customizations.setCustomIcon(intent.key, null)
                customizations.setCustomBanner(intent.key, null)
                applyIntent(intent)
            }
            is HomeIntent.ToggleLockApp -> {
                val lockedNow = intent.key in currentState.security.lockedAppKeys
                securitySettings?.setAppLocked(intent.key, !lockedNow)
                applyIntent(intent)
            }
            is HomeIntent.RenameSubmitted -> renameCurrent(intent.name)
            is HomeIntent.CategoryAssigned -> assignCategoryCurrent(intent.category)
            HomeIntent.MoveConfirm -> {
                saveMove()
                applyIntent(HomeIntent.MoveCancel)
            }
            HomeIntent.MediaPlayPauseClicked -> nowPlayingMonitor?.playPause()
            HomeIntent.MediaNextClicked -> nowPlayingMonitor?.next()
            HomeIntent.MediaPreviousClicked -> nowPlayingMonitor?.previous()
            else -> applyIntent(intent)
        }
    }

    private fun applyIntent(intent: HomeIntent) {
        val transition = reduceHome(currentState, intent)
        setState { transition.state }
        transition.effect?.let { effect ->
            viewModelScope.launch { emit(effect) }
        }
    }

    private fun recordAppOpened(key: String) {
        runCatching {
            customizations.recordLaunch(key, clock.read().epochMillis)
        }
    }

    private fun togglePinFromMenu() {
        currentState.menu?.let { menu ->
            val pinnedNow = currentState.customizations[menu.appKey]?.pinned == true
            customizations.setPinned(menu.appKey, !pinnedNow)
        }
        applyIntent(HomeIntent.MenuDismissed)
    }

    private fun hideFromMenu() {
        currentState.menu?.let { menu -> customizations.setHidden(menu.appKey, hidden = true) }
        applyIntent(HomeIntent.MenuDismissed)
    }

    private fun renameCurrent(name: String) {
        currentState.rename?.let { rename ->
            customizations.rename(rename.appKey, name.trim().ifBlank { null })
        }
        applyIntent(HomeIntent.RenameDismissed)
    }

    private fun assignCategoryCurrent(category: Category?) {
        currentState.categoryPicker?.let { picker ->
            customizations.setCategory(picker.appKey, category)
        }
        applyIntent(HomeIntent.CategoryPickerDismissed)
    }

    /** Keeps the order the user moved the apps to, with every app it didn't show after it. */
    private fun saveMove() {
        val move = currentState.move ?: return
        val allKeys = currentState.installed.map { it.key } + currentState.shortcuts.map { "shortcut/${it.id}" }
        val rest = currentState.order.filter { it !in move.keys && it in allKeys } +
            allKeys.filter { it !in move.keys && it !in currentState.order }
        arrangements.write(move.keys + rest)
    }

    private fun startWatching() {
        if (watching != null) return
        watching = viewModelScope.launch {
            launch { installedApps.observe().collect { applyIntent(HomeIntent.AppsChanged(it)) } }
            shortcutStore?.let { store ->
                launch { store.observe().collect { applyIntent(HomeIntent.ShortcutsChanged(it)) } }
            }
            launch { arrangements.observe().collect { applyIntent(HomeIntent.OrderChanged(it)) } }
            launch { customizations.observe().collect { applyIntent(HomeIntent.CustomizationsChanged(it)) } }
            launch { appearanceSettings.observe().collect { applyIntent(HomeIntent.AppearanceChanged(it)) } }
            launch { wallpaperSettings.observeConfig().collect { applyIntent(HomeIntent.WallpaperConfigChanged(it)) } }
            launch { clock.observe().collect { applyIntent(HomeIntent.ClockChanged(it)) } }
            launch { googleAccountStore.observe().collect { applyIntent(HomeIntent.GoogleAccountChanged(it)) } }
            systemStatusMonitor?.let { monitor ->
                launch { monitor.observe().collect { applyIntent(HomeIntent.SystemStatusChanged(it)) } }
            }
            securitySettings?.let { settings ->
                launch { settings.observe().collect { applyIntent(HomeIntent.SecurityChanged(it)) } }
            }
            weatherRepository?.let { repo ->
                launch {
                    repo.observeConfig().collect { config ->
                        applyIntent(HomeIntent.WeatherConfigChanged(config))
                        if (config.enabled) {
                            viewModelScope.launch { runCatching { repo.refresh() } }
                        }
                    }
                }
                launch { repo.observeWeather().collect { applyIntent(HomeIntent.WeatherChanged(it)) } }
            }
            nowPlayingMonitor?.let { monitor ->
                launch { monitor.observe().collect { applyIntent(HomeIntent.NowPlayingChanged(it)) } }
            }
        }
        googleAccountStore.refresh()
        systemStatusMonitor?.refresh()
        weatherRepository?.let { repo ->
            viewModelScope.launch { runCatching { repo.refresh() } }
        }
        applyIntent(HomeIntent.Started)
    }

    private fun stopWatching() {
        watching?.cancel()
        watching = null
        applyIntent(HomeIntent.Stopped)
    }

    override fun onCleared() {
        watching?.cancel()
        watching = null
    }
}

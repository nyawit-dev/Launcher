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
import dev.nyawit.domain.pictures.WallpaperSettings
import dev.nyawit.domain.system.SystemStatusMonitor
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * The home screen's MVI loop: it watches the apps, the user's settings, Google account, system
 * connectivity status, and the clock only while the screen is started.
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
) : MviViewModel<HomeState, HomeIntent, HomeEffect>(HomeState()) {

    private var watching: Job? = null

    override fun dispatch(intent: HomeIntent) {
        when (intent) {
            HomeIntent.Started -> startWatching()
            HomeIntent.Stopped -> stopWatching()
            is HomeIntent.AppClicked -> {
                if (currentState.move == null && currentState.menu == null &&
                    currentState.rename == null && currentState.categoryPicker == null
                ) {
                    recordAppOpened(intent.key)
                }
                applyIntent(intent)
            }
            is HomeIntent.MenuAction -> when (intent.action) {
                TileAction.OPEN -> {
                    currentState.menu?.let { menu -> recordAppOpened(menu.appKey) }
                    applyIntent(intent)
                }
                TileAction.PIN -> togglePinFromMenu()
                TileAction.HIDE -> hideFromMenu()
                else -> applyIntent(intent)
            }
            is HomeIntent.RenameSubmitted -> renameCurrent(intent.name)
            is HomeIntent.CategoryAssigned -> assignCategoryCurrent(intent.category)
            HomeIntent.MoveConfirm -> {
                saveMove()
                applyIntent(HomeIntent.MoveCancel)
            }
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
        val installedKeys = currentState.installed.map { it.key }
        val rest = currentState.order.filter { it !in move.keys && it in installedKeys } +
            installedKeys.filter { it !in move.keys && it !in currentState.order }
        arrangements.write(move.keys + rest)
    }

    private fun startWatching() {
        if (watching != null) return
        watching = viewModelScope.launch {
            launch { installedApps.observe().collect { applyIntent(HomeIntent.AppsChanged(it)) } }
            launch { arrangements.observe().collect { applyIntent(HomeIntent.OrderChanged(it)) } }
            launch { customizations.observe().collect { applyIntent(HomeIntent.CustomizationsChanged(it)) } }
            launch { appearanceSettings.observe().collect { applyIntent(HomeIntent.AppearanceChanged(it)) } }
            launch { wallpaperSettings.observe().collect { applyIntent(HomeIntent.WallpaperChanged(it)) } }
            launch { clock.observe().collect { applyIntent(HomeIntent.ClockChanged(it)) } }
            launch { googleAccountStore.observe().collect { applyIntent(HomeIntent.GoogleAccountChanged(it)) } }
            systemStatusMonitor?.let { monitor ->
                launch { monitor.observe().collect { applyIntent(HomeIntent.SystemStatusChanged(it)) } }
            }
        }
        googleAccountStore.refresh()
        systemStatusMonitor?.refresh()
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

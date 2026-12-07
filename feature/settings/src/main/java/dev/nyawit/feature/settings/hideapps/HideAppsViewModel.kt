package dev.nyawit.feature.settings.hideapps

import androidx.lifecycle.viewModelScope
import dev.nyawit.domain.apps.AppCustomizations
import dev.nyawit.domain.apps.InstalledApps
import dev.nyawit.core.ui.mvi.MviViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * The hide apps screen's MVI loop: it lists the installed apps with whether each is hidden, and
 * stores every toggle.
 */
class HideAppsViewModel(
    private val installedApps: InstalledApps,
    private val customizations: AppCustomizations,
) : MviViewModel<HideAppsState, HideAppsIntent, HideAppsEffect>(HideAppsState()) {

    private var watching: Job? = null

    override fun dispatch(intent: HideAppsIntent) {
        when (intent) {
            HideAppsIntent.Started -> startWatching()
            HideAppsIntent.Stopped -> stopWatching()
            is HideAppsIntent.Toggled -> {
                val after = reduceHideApps(currentState, intent).state
                setState { after }
                customizations.setHidden(intent.key, intent.key in after.hidden)
            }
        }
    }

    private fun startWatching() {
        if (watching != null) return
        watching = viewModelScope.launch {
            combine(installedApps.observe(), customizations.observe()) { apps, custom ->
                apps to custom.filterValues { it.hidden }.keys
            }.collect { (apps, hidden) ->
                setState { state -> state.copy(apps = apps, hidden = hidden, loading = false) }
            }
        }
    }

    private fun stopWatching() {
        watching?.cancel()
        watching = null
    }

    override fun onCleared() {
        watching?.cancel()
        watching = null
    }
}

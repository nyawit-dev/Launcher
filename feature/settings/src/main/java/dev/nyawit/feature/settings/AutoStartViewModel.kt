package dev.nyawit.feature.settings

import androidx.lifecycle.viewModelScope
import dev.nyawit.domain.apps.AutoStartSettings
import dev.nyawit.domain.apps.InstalledApps
import dev.nyawit.core.ui.mvi.MviViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** The auto start screen's MVI loop: it lists the apps, and stores the chosen one. */
class AutoStartViewModel(
    private val installedApps: InstalledApps,
    private val autoStart: AutoStartSettings,
) : MviViewModel<AutoStartState, AutoStartIntent, AutoStartEffect>(AutoStartState()) {

    private var watching: Job? = null

    override fun dispatch(intent: AutoStartIntent) {
        when (intent) {
            AutoStartIntent.Started -> startWatching()
            AutoStartIntent.Stopped -> stopWatching()
            is AutoStartIntent.AppSelected -> {
                setState { reduceAutoStart(it, intent).state }
                autoStart.write(intent.packageName)
            }
        }
    }

    private fun startWatching() {
        if (watching != null) return
        watching = viewModelScope.launch {
            launch {
                installedApps.observe().collect { apps -> setState { it.copy(apps = apps) } }
            }
            launch {
                autoStart.observe().collect { packageName -> setState { it.copy(chosen = packageName) } }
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

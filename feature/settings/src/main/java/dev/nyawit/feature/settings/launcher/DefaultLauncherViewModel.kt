package dev.nyawit.feature.settings.launcher

import androidx.lifecycle.viewModelScope
import dev.nyawit.core.ui.mvi.MviViewModel
import dev.nyawit.domain.launcher.DefaultLauncherController
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Default Launcher MVI loop: observes [DefaultLauncherController] status, opens Android's
 * Accessibility settings or triggers the system Home-app picker, and persists the override toggle.
 */
class DefaultLauncherViewModel(
    private val controller: DefaultLauncherController,
) : MviViewModel<DefaultLauncherState, DefaultLauncherIntent, DefaultLauncherEffect>(
    DefaultLauncherState(),
) {

    private var watching: Job? = null

    override fun dispatch(intent: DefaultLauncherIntent) {
        when (intent) {
            DefaultLauncherIntent.Started -> startWatching()
            DefaultLauncherIntent.Stopped -> stopWatching()
            DefaultLauncherIntent.Refresh -> controller.refresh()
            DefaultLauncherIntent.ToggleOverrideHome -> {
                val after = reduceDefaultLauncher(currentState, intent).state
                setState { after }
                controller.setOverrideHomeEnabled(after.status.overrideHomeEnabled)
            }
            DefaultLauncherIntent.SystemDefaultResult -> {
                setState { reduceDefaultLauncher(it, intent).state }
                controller.refresh()
            }
            else -> {
                val transition = reduceDefaultLauncher(currentState, intent)
                setState { transition.state }
                when (val effect = transition.effect) {
                    DefaultLauncherEffect.LaunchSystemDefaultPicker -> {
                        viewModelScope.launch { emit(effect) }
                    }
                    DefaultLauncherEffect.OpenAccessibilitySettings -> {
                        controller.openAccessibilitySettings()
                    }
                    null -> Unit
                }
            }
        }
    }

    private fun startWatching() {
        controller.refresh()
        if (watching != null) return
        watching = viewModelScope.launch {
            controller.observe().collect { status ->
                setState { state -> state.copy(status = status) }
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

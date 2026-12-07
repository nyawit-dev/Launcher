package dev.nyawit.feature.settings.appearance

import androidx.lifecycle.viewModelScope
import dev.nyawit.domain.appearance.AppearanceSettings
import dev.nyawit.core.ui.mvi.MviViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * The appearance editor's MVI loop: it reads the stored appearance while shown, and stores every
 * change as the user makes it, so the whole app follows at once.
 */
class AppearanceViewModel(
    private val settings: AppearanceSettings,
) : MviViewModel<AppearanceState, AppearanceIntent, AppearanceEffect>(AppearanceState()) {

    private var watching: Job? = null

    override fun dispatch(intent: AppearanceIntent) {
        when (intent) {
            AppearanceIntent.Started -> startWatching()
            AppearanceIntent.Stopped -> stopWatching()
            else -> {
                val before = currentState.appearance
                val after = reduceAppearance(currentState, intent).state
                setState { after }
                if (after.appearance != before) settings.write(after.appearance)
            }
        }
    }

    private fun startWatching() {
        if (watching != null) return
        watching = viewModelScope.launch {
            settings.observe().collect { appearance ->
                setState { state -> state.copy(appearance = appearance) }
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

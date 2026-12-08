package dev.nyawit.feature.settings.appearance

import androidx.lifecycle.viewModelScope
import dev.nyawit.core.ui.mvi.MviViewModel
import dev.nyawit.domain.appearance.AppearanceSettings
import dev.nyawit.domain.apps.IconPackStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * The appearance editor's MVI loop: it reads the stored appearance while shown, and stores every
 * change as the user makes it, so the whole app follows at once.
 */
class AppearanceViewModel(
    private val appearanceSettings: AppearanceSettings,
    private val iconPackStore: IconPackStore? = null,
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
                if (after.appearance != before) appearanceSettings.write(after.appearance)
            }
        }
    }

    private fun startWatching() {
        if (watching != null) return
        watching = viewModelScope.launch {
            if (iconPackStore != null) {
                launch {
                    val packs = withContext(Dispatchers.IO) { iconPackStore.listIconPacks() }
                    setState { state -> state.copy(iconPacks = packs) }
                }
            }
            launch {
                appearanceSettings.observe().collect { appearance ->
                    setState { state -> state.copy(appearance = appearance) }
                }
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

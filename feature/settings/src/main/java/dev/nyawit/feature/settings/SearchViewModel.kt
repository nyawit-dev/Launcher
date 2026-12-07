package dev.nyawit.feature.settings

import androidx.lifecycle.viewModelScope
import dev.nyawit.domain.apps.InstalledApps
import dev.nyawit.core.ui.mvi.MviViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** The search screen's MVI loop: it watches the installed apps only while shown. */
class SearchViewModel(
    private val installedApps: InstalledApps,
) : MviViewModel<SearchState, SearchIntent, SearchEffect>(SearchState()) {

    private var watching: Job? = null

    override fun dispatch(intent: SearchIntent) {
        when (intent) {
            SearchIntent.Started -> startWatching()
            SearchIntent.Stopped -> stopWatching()
            else -> applyIntent(intent)
        }
    }

    private fun applyIntent(intent: SearchIntent) {
        val transition = reduceSearch(currentState, intent)
        setState { transition.state }
        transition.effect?.let { effect ->
            viewModelScope.launch { emit(effect) }
        }
    }

    private fun startWatching() {
        if (watching != null) return
        watching = viewModelScope.launch {
            installedApps.observe().collect { apps -> applyIntent(SearchIntent.AppsChanged(apps)) }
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

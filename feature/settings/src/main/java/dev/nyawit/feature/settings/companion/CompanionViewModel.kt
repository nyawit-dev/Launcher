package dev.nyawit.feature.settings.companion

import androidx.lifecycle.viewModelScope
import dev.nyawit.core.ui.mvi.MviViewModel
import dev.nyawit.domain.companion.WebCompanionServer
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Web Companion MVI loop: observes [WebCompanionServer] status and handles Start / Stop commands.
 */
class CompanionViewModel(
    private val server: WebCompanionServer,
) : MviViewModel<CompanionState, CompanionIntent, CompanionEffect>(CompanionState()) {

    private var watching: Job? = null

    override fun dispatch(intent: CompanionIntent) {
        when (intent) {
            CompanionIntent.Started -> startWatching()
            CompanionIntent.Stopped -> stopWatching()
            else -> {
                val transition = reduceCompanion(currentState, intent)
                setState { transition.state }
                when (transition.effect) {
                    CompanionEffect.StartServer -> server.start()
                    CompanionEffect.StopServer -> server.stop()
                    null -> Unit
                }
            }
        }
    }

    private fun startWatching() {
        if (watching != null) return
        watching = viewModelScope.launch {
            server.observe().collect { status ->
                dispatch(CompanionIntent.StatusUpdated(status))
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

package dev.nyawit.feature.settings.shortcuts

import androidx.lifecycle.viewModelScope
import dev.nyawit.core.ui.mvi.MviViewModel
import dev.nyawit.domain.shortcuts.ShortcutStore
import dev.nyawit.domain.shortcuts.ShortcutTile
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Custom shortcuts MVI loop: observes [ShortcutStore], persists newly created shortcut tiles,
 * and deletes removed shortcuts.
 */
class ShortcutsViewModel(
    private val shortcutStore: ShortcutStore,
) : MviViewModel<ShortcutsState, ShortcutsIntent, ShortcutsEffect>(ShortcutsState()) {

    private var watching: Job? = null

    override fun dispatch(intent: ShortcutsIntent) {
        when (intent) {
            ShortcutsIntent.Started -> startWatching()
            ShortcutsIntent.Stopped -> stopWatching()
            ShortcutsIntent.SaveClicked -> {
                val label = currentState.draftLabel.trim()
                val target = currentState.draftTarget.trim()
                if (label.isNotEmpty() && target.isNotEmpty()) {
                    shortcutStore.upsert(
                        ShortcutTile(
                            id = UUID.randomUUID().toString(),
                            label = label,
                            kind = currentState.draftKind,
                            target = target,
                            category = currentState.draftCategory,
                        ),
                    )
                }
                setState { reduceShortcuts(it, intent).state }
            }
            is ShortcutsIntent.DeleteClicked -> {
                setState { reduceShortcuts(it, intent).state }
                shortcutStore.remove(intent.id)
            }
            else -> setState { reduceShortcuts(it, intent).state }
        }
    }

    private fun startWatching() {
        if (watching != null) return
        watching = viewModelScope.launch {
            shortcutStore.observe().collect { tiles ->
                setState { state -> state.copy(shortcuts = tiles, loading = false) }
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

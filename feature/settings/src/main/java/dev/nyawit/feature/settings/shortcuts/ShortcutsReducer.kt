package dev.nyawit.feature.settings.shortcuts

import dev.nyawit.core.ui.mvi.Transition
import dev.nyawit.domain.apps.Category
import dev.nyawit.domain.shortcuts.ShortcutKind

/** Pure transitions for the custom shortcuts manager. */
fun reduceShortcuts(
    state: ShortcutsState,
    intent: ShortcutsIntent,
): Transition<ShortcutsState, ShortcutsEffect> = when (intent) {
    ShortcutsIntent.Started, ShortcutsIntent.Stopped -> Transition(state)

    ShortcutsIntent.AddClicked -> Transition(
        state.copy(
            showAddDialog = true,
            draftKind = ShortcutKind.URL,
            draftLabel = "",
            draftTarget = "",
            draftCategory = Category.OTHER,
        ),
    )

    ShortcutsIntent.AddDismissed -> Transition(
        state.copy(
            showAddDialog = false,
            draftLabel = "",
            draftTarget = "",
        ),
    )

    is ShortcutsIntent.DraftKindSelected -> Transition(state.copy(draftKind = intent.kind))

    is ShortcutsIntent.DraftLabelChanged -> Transition(state.copy(draftLabel = intent.label))

    is ShortcutsIntent.DraftTargetChanged -> Transition(state.copy(draftTarget = intent.target))

    is ShortcutsIntent.DraftCategorySelected -> {
        val category = if (intent.category == Category.ALL) Category.OTHER else intent.category
        Transition(state.copy(draftCategory = category))
    }

    ShortcutsIntent.SaveClicked -> {
        if (!state.canSave) {
            Transition(state)
        } else {
            Transition(
                state.copy(
                    showAddDialog = false,
                    draftKind = ShortcutKind.URL,
                    draftLabel = "",
                    draftTarget = "",
                    draftCategory = Category.OTHER,
                ),
            )
        }
    }

    is ShortcutsIntent.DeleteClicked -> Transition(
        state.copy(shortcuts = state.shortcuts.filterNot { it.id == intent.id }),
    )
}

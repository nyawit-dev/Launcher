package dev.nyawit.feature.settings.shortcuts

import androidx.compose.runtime.Immutable
import dev.nyawit.core.ui.mvi.UiEffect
import dev.nyawit.core.ui.mvi.UiIntent
import dev.nyawit.core.ui.mvi.UiState
import dev.nyawit.domain.apps.Category
import dev.nyawit.domain.shortcuts.ShortcutKind
import dev.nyawit.domain.shortcuts.ShortcutTile

@Immutable
data class ShortcutsState(
    val shortcuts: List<ShortcutTile> = emptyList(),
    val loading: Boolean = true,
    val showAddDialog: Boolean = false,
    val draftKind: ShortcutKind = ShortcutKind.URL,
    val draftLabel: String = "",
    val draftTarget: String = "",
    val draftCategory: Category = Category.OTHER,
) : UiState {
    val canSave: Boolean get() = draftLabel.isNotBlank() && draftTarget.isNotBlank()
}

sealed interface ShortcutsIntent : UiIntent {
    data object Started : ShortcutsIntent
    data object Stopped : ShortcutsIntent
    data object AddClicked : ShortcutsIntent
    data object AddDismissed : ShortcutsIntent
    data class DraftKindSelected(val kind: ShortcutKind) : ShortcutsIntent
    data class DraftLabelChanged(val label: String) : ShortcutsIntent
    data class DraftTargetChanged(val target: String) : ShortcutsIntent
    data class DraftCategorySelected(val category: Category) : ShortcutsIntent
    data object SaveClicked : ShortcutsIntent
    data class DeleteClicked(val id: String) : ShortcutsIntent
}

sealed interface ShortcutsEffect : UiEffect

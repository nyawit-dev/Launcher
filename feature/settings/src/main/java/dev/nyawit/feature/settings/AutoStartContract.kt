package dev.nyawit.feature.settings

import androidx.compose.runtime.Immutable
import dev.nyawit.domain.apps.InstalledApp
import dev.nyawit.core.ui.mvi.UiEffect
import dev.nyawit.core.ui.mvi.UiIntent
import dev.nyawit.core.ui.mvi.UiState

@Immutable
data class AutoStartState(
    val apps: List<InstalledApp> = emptyList(),
    val chosen: String? = null,
) : UiState

sealed interface AutoStartIntent : UiIntent {
    data object Started : AutoStartIntent
    data object Stopped : AutoStartIntent
    data class AppSelected(val packageName: String?) : AutoStartIntent
}

sealed interface AutoStartEffect : UiEffect

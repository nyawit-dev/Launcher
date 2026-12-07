package dev.nyawit.feature.settings.hideapps

import androidx.compose.runtime.Immutable
import dev.nyawit.domain.apps.InstalledApp
import dev.nyawit.core.ui.mvi.UiEffect
import dev.nyawit.core.ui.mvi.UiIntent
import dev.nyawit.core.ui.mvi.UiState

@Immutable
data class HideAppsState(
    val apps: List<InstalledApp> = emptyList(),
    val hidden: Set<String> = emptySet(),
    val loading: Boolean = true,
) : UiState

sealed interface HideAppsIntent : UiIntent {
    data object Started : HideAppsIntent
    data object Stopped : HideAppsIntent
    data class Toggled(val key: String) : HideAppsIntent
}

sealed interface HideAppsEffect : UiEffect

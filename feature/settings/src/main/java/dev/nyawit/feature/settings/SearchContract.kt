package dev.nyawit.feature.settings

import androidx.compose.runtime.Immutable
import dev.nyawit.domain.apps.InstalledApp
import dev.nyawit.core.ui.mvi.UiEffect
import dev.nyawit.core.ui.mvi.UiIntent
import dev.nyawit.core.ui.mvi.UiState

@Immutable
data class SearchState(
    val query: String = "",
    val apps: List<InstalledApp> = emptyList(),
    val results: List<InstalledApp> = emptyList(),
) : UiState

sealed interface SearchIntent : UiIntent {
    data object Started : SearchIntent
    data object Stopped : SearchIntent
    data class QueryChanged(val query: String) : SearchIntent
    data class AppsChanged(val apps: List<InstalledApp>) : SearchIntent
    data class AppClicked(val key: String) : SearchIntent
}

sealed interface SearchEffect : UiEffect {
    data class OpenApp(val app: InstalledApp) : SearchEffect
}

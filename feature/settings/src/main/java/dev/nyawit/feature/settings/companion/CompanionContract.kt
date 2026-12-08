package dev.nyawit.feature.settings.companion

import androidx.compose.runtime.Immutable
import dev.nyawit.core.ui.mvi.UiEffect
import dev.nyawit.core.ui.mvi.UiIntent
import dev.nyawit.core.ui.mvi.UiState
import dev.nyawit.domain.companion.WebCompanionStatus

@Immutable
data class CompanionState(
    val status: WebCompanionStatus = WebCompanionStatus(),
) : UiState

sealed interface CompanionIntent : UiIntent {
    data object Started : CompanionIntent
    data object Stopped : CompanionIntent
    data class StatusUpdated(val status: WebCompanionStatus) : CompanionIntent
    data object ToggleServerClicked : CompanionIntent
}

sealed interface CompanionEffect : UiEffect {
    data object StartServer : CompanionEffect
    data object StopServer : CompanionEffect
}

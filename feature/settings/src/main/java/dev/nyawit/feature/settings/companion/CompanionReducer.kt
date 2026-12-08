package dev.nyawit.feature.settings.companion

import dev.nyawit.core.ui.mvi.Transition

/** Pure state transitions for the Web Companion server settings screen. */
fun reduceCompanion(
    state: CompanionState,
    intent: CompanionIntent,
): Transition<CompanionState, CompanionEffect> = when (intent) {
    CompanionIntent.Started,
    CompanionIntent.Stopped,
    -> Transition(state)

    is CompanionIntent.StatusUpdated -> Transition(
        state.copy(status = intent.status),
    )

    CompanionIntent.ToggleServerClicked -> Transition(
        state = state,
        effect = if (state.status.running) {
            CompanionEffect.StopServer
        } else {
            CompanionEffect.StartServer
        },
    )
}

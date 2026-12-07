package dev.nyawit.feature.settings.update

import dev.nyawit.core.ui.mvi.Transition

/**
 * The click intents' immediate transitions. The network and installer work itself runs in the
 * ViewModel, which reports back through [UpdateState] copies; [UpdateIntent.Started] changes
 * nothing here because the ViewModel starts the first check itself.
 */
fun reduceUpdate(
    state: UpdateState,
    intent: UpdateIntent,
): Transition<UpdateState, UpdateEffect> = when (intent) {
    UpdateIntent.Started -> Transition(state)
    UpdateIntent.PrimaryClicked -> when (state.status) {
        UpdateStatus.Available ->
            Transition(state.copy(status = UpdateStatus.Downloading, progressPercent = 0, error = null))
        UpdateStatus.Idle, UpdateStatus.UpToDate, UpdateStatus.Error ->
            Transition(state.copy(status = UpdateStatus.Checking, error = null))
        UpdateStatus.Checking,
        UpdateStatus.Downloading,
        UpdateStatus.Downloaded,
        UpdateStatus.Installing,
        UpdateStatus.NeedsInstallPermission,
        -> Transition(state)
    }
}

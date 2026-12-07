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
    UpdateIntent.Started, UpdateIntent.InstallClicked -> Transition(state)
    UpdateIntent.CheckClicked ->
        if (state.status == UpdateStatus.Checking || state.status == UpdateStatus.Downloading) {
            Transition(state)
        } else {
            Transition(state.copy(status = UpdateStatus.Checking, error = null))
        }
    UpdateIntent.DownloadClicked ->
        if (state.status == UpdateStatus.Available) {
            Transition(state.copy(status = UpdateStatus.Downloading, progressPercent = 0, error = null))
        } else {
            Transition(state)
        }
    UpdateIntent.AllowInstallsClicked ->
        if (state.status == UpdateStatus.NeedsInstallPermission) {
            Transition(state.copy(status = UpdateStatus.Downloaded))
        } else {
            Transition(state)
        }
}

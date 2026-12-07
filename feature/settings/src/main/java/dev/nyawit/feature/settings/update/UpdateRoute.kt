package dev.nyawit.feature.settings.update

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.LifecycleStartEffect
import dev.nyawit.core.ui.mvi.MviHost

/**
 * Connects the update section to its [UpdateViewModel] for as long as it is shown: showing it
 * starts the quiet check, and leaving the About screen cancels any running check/download.
 */
@Composable
fun UpdateRoute(
    viewModel: UpdateViewModel,
    content: @Composable (state: UpdateState, dispatch: (UpdateIntent) -> Unit) -> Unit,
) {
    LifecycleStartEffect(viewModel) {
        viewModel.dispatch(UpdateIntent.Started)
        onStopOrDispose { }
    }

    MviHost(viewModel, onEffect = {}) { state, dispatch ->
        content(state, dispatch)
    }
}

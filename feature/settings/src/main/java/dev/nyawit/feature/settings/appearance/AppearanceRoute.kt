package dev.nyawit.feature.settings.appearance

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.LifecycleStartEffect
import dev.nyawit.core.ui.mvi.MviHost

/** Connects the appearance editor to its [AppearanceViewModel] for as long as it's shown. */
@Composable
fun AppearanceRoute(viewModel: AppearanceViewModel) {
    LifecycleStartEffect(viewModel) {
        viewModel.dispatch(AppearanceIntent.Started)
        onStopOrDispose { viewModel.dispatch(AppearanceIntent.Stopped) }
    }

    MviHost(viewModel, onEffect = {}) { state, dispatch ->
        AppearanceScreen(state = state, onIntent = dispatch)
    }
}

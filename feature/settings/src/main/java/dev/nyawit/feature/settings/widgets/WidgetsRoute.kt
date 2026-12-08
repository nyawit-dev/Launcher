package dev.nyawit.feature.settings.widgets

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.LifecycleStartEffect
import dev.nyawit.core.ui.mvi.MviHost

/** Connects the widgets settings screen to its [WidgetsViewModel] and refreshes access on start. */
@Composable
fun WidgetsRoute(viewModel: WidgetsViewModel) {
    LifecycleStartEffect(viewModel) {
        viewModel.dispatch(WidgetsIntent.Started)
        onStopOrDispose { viewModel.dispatch(WidgetsIntent.Stopped) }
    }

    MviHost(viewModel, onEffect = {}) { state, dispatch ->
        WidgetsScreen(state = state, onIntent = dispatch)
    }
}

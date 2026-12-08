package dev.nyawit.feature.settings.shortcuts

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.LifecycleStartEffect
import dev.nyawit.core.ui.mvi.MviHost

/** Connects the custom shortcuts screen to its [ShortcutsViewModel] for as long as it's shown. */
@Composable
fun ShortcutsRoute(viewModel: ShortcutsViewModel) {
    LifecycleStartEffect(viewModel) {
        viewModel.dispatch(ShortcutsIntent.Started)
        onStopOrDispose { viewModel.dispatch(ShortcutsIntent.Stopped) }
    }

    MviHost(viewModel, onEffect = {}) { state, dispatch ->
        ShortcutsScreen(state = state, onIntent = dispatch)
    }
}

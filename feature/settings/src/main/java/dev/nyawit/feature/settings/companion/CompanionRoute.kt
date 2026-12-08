package dev.nyawit.feature.settings.companion

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.LifecycleStartEffect
import dev.nyawit.core.ui.mvi.MviHost

/** Connects the Web Companion settings screen to its [CompanionViewModel]. */
@Composable
fun CompanionRoute(viewModel: CompanionViewModel) {
    LifecycleStartEffect(viewModel) {
        viewModel.dispatch(CompanionIntent.Started)
        onStopOrDispose { viewModel.dispatch(CompanionIntent.Stopped) }
    }

    MviHost(viewModel, onEffect = {}) { state, dispatch ->
        CompanionScreen(state = state, onIntent = dispatch)
    }
}

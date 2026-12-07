package dev.nyawit.feature.settings

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.LifecycleStartEffect
import dev.nyawit.core.ui.mvi.MviHost

/** Connects the auto start screen to its [AutoStartViewModel] for as long as it's shown. */
@Composable
fun AutoStartRoute(
    viewModel: AutoStartViewModel,
    loadAppIcon: suspend (packageName: String, activityName: String) -> Bitmap? = { _, _ -> null },
) {
    LifecycleStartEffect(viewModel) {
        viewModel.dispatch(AutoStartIntent.Started)
        onStopOrDispose { viewModel.dispatch(AutoStartIntent.Stopped) }
    }

    MviHost(viewModel, onEffect = {}) { state, dispatch ->
        AutoStartScreen(
            state = state,
            onIntent = dispatch,
            loadAppIcon = loadAppIcon,
        )
    }
}

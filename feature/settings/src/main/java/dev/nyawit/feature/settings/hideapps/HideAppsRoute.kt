package dev.nyawit.feature.settings.hideapps

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.LifecycleStartEffect
import dev.nyawit.core.ui.mvi.MviHost

/** Connects the hide apps screen to its [HideAppsViewModel] for as long as it's shown. */
@Composable
fun HideAppsRoute(
    viewModel: HideAppsViewModel,
    loadAppIcon: suspend (packageName: String, activityName: String) -> Bitmap? = { _, _ -> null },
) {
    LifecycleStartEffect(viewModel) {
        viewModel.dispatch(HideAppsIntent.Started)
        onStopOrDispose { viewModel.dispatch(HideAppsIntent.Stopped) }
    }

    MviHost(viewModel, onEffect = {}) { state, dispatch ->
        HideAppsScreen(
            state = state,
            onIntent = dispatch,
            loadAppIcon = loadAppIcon,
        )
    }
}

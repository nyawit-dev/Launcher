package dev.nyawit.feature.settings.parental

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.LifecycleStartEffect
import dev.nyawit.core.ui.mvi.MviHost

/** Connects the parental controls screen to its [ParentalViewModel] for as long as it's shown. */
@Composable
fun ParentalRoute(
    viewModel: ParentalViewModel,
    loadAppIcon: suspend (String, String) -> Bitmap? = { _, _ -> null },
) {
    LifecycleStartEffect(viewModel) {
        viewModel.dispatch(ParentalIntent.Started)
        onStopOrDispose { viewModel.dispatch(ParentalIntent.Stopped) }
    }

    MviHost(viewModel, onEffect = {}) { state, dispatch ->
        ParentalScreen(
            state = state,
            onIntent = dispatch,
            loadAppIcon = loadAppIcon,
        )
    }
}

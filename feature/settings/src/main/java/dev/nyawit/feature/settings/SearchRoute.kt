package dev.nyawit.feature.settings

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleStartEffect
import dev.nyawit.core.ui.mvi.MviHost
import dev.nyawit.domain.apps.InstalledApp

/** Connects the search screen to its [SearchViewModel]; opening a result is the caller's. */
@Composable
fun SearchRoute(
    viewModel: SearchViewModel,
    onOpenApp: (InstalledApp) -> Unit,
    loadAppIcon: suspend (packageName: String, activityName: String) -> Bitmap? = { _, _ -> null },
    fullScreen: Boolean = false,
    modifier: Modifier = Modifier,
) {
    LifecycleStartEffect(viewModel) {
        viewModel.dispatch(SearchIntent.Started)
        onStopOrDispose { viewModel.dispatch(SearchIntent.Stopped) }
    }

    MviHost(
        viewModel = viewModel,
        onEffect = { effect ->
            when (effect) {
                is SearchEffect.OpenApp -> onOpenApp(effect.app)
            }
        },
    ) { state, dispatch ->
        SearchScreen(
            state = state,
            onIntent = dispatch,
            loadAppIcon = loadAppIcon,
            fullScreen = fullScreen,
            modifier = modifier,
        )
    }
}

package dev.nyawit.feature.settings.pictures

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.LifecycleStartEffect
import dev.nyawit.core.ui.mvi.MviHost

/** Connects the wallpaper editor to its [WallpaperViewModel] for as long as it's shown. */
@Composable
fun WallpaperRoute(
    viewModel: WallpaperViewModel,
    listFolderImages: suspend (String) -> List<String> = { emptyList() },
) {
    LifecycleStartEffect(viewModel) {
        viewModel.dispatch(WallpaperIntent.Started)
        onStopOrDispose { viewModel.dispatch(WallpaperIntent.Stopped) }
    }

    MviHost(viewModel, onEffect = {}) { state, dispatch ->
        WallpaperScreen(
            state = state,
            onIntent = dispatch,
            listFolderImages = listFolderImages,
        )
    }
}

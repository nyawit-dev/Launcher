package dev.nyawit.feature.settings.pictures

import androidx.compose.runtime.Immutable
import dev.nyawit.core.ui.mvi.UiEffect
import dev.nyawit.core.ui.mvi.UiIntent
import dev.nyawit.core.ui.mvi.UiState
import dev.nyawit.domain.appearance.Appearance

@Immutable
data class WallpaperState(
    val uri: String? = null,
    val slideshowUris: List<String> = emptyList(),
    val slideshowIntervalMinutes: Int = 0,
    val appearance: Appearance = Appearance.Default,
) : UiState

sealed interface WallpaperIntent : UiIntent {
    data object Started : WallpaperIntent
    data object Stopped : WallpaperIntent
    data class PictureChosen(val uri: String) : WallpaperIntent
    data object PictureCleared : WallpaperIntent
    data class SlideshowPhotosAdded(val uris: List<String>) : WallpaperIntent
    data class SlideshowPhotoRemoved(val uri: String) : WallpaperIntent
    data class SlideshowIntervalSelected(val minutes: Int) : WallpaperIntent
    data object SlideshowCleared : WallpaperIntent
    data object DimUp : WallpaperIntent
    data object DimDown : WallpaperIntent
    data class BlurSelected(val blurDp: Int) : WallpaperIntent
    data class AmbientSelected(val minutes: Int) : WallpaperIntent
}

sealed interface WallpaperEffect : UiEffect

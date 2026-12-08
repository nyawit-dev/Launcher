package dev.nyawit.feature.settings.pictures

import dev.nyawit.core.ui.mvi.Transition
import dev.nyawit.domain.appearance.Appearance

/** The wallpaper editor's decisions, pure. */
fun reduceWallpaper(
    state: WallpaperState,
    intent: WallpaperIntent,
): Transition<WallpaperState, WallpaperEffect> = when (intent) {
    WallpaperIntent.Started, WallpaperIntent.Stopped -> Transition(state)

    is WallpaperIntent.PictureChosen -> Transition(state.copy(uri = intent.uri))

    WallpaperIntent.PictureCleared -> Transition(state.copy(uri = null))

    is WallpaperIntent.SlideshowPhotosAdded -> {
        val merged = (state.slideshowUris + intent.uris.filter { it.isNotBlank() }).distinct()
        Transition(state.copy(slideshowUris = merged))
    }

    is WallpaperIntent.SlideshowPhotoRemoved -> Transition(
        state.copy(slideshowUris = state.slideshowUris.filterNot { it == intent.uri }),
    )

    is WallpaperIntent.SlideshowIntervalSelected -> Transition(
        state.copy(slideshowIntervalMinutes = intent.minutes.coerceAtLeast(0)),
    )

    WallpaperIntent.SlideshowCleared -> Transition(
        state.copy(slideshowUris = emptyList(), slideshowIntervalMinutes = 0),
    )

    WallpaperIntent.DimUp -> Transition(
        state.copy(
            appearance = state.appearance.copy(
                backgroundDim = (state.appearance.backgroundDim + Appearance.DimStep).coerceAtMost(100),
            ),
        ),
    )

    WallpaperIntent.DimDown -> Transition(
        state.copy(
            appearance = state.appearance.copy(
                backgroundDim = (state.appearance.backgroundDim - Appearance.DimStep).coerceAtLeast(0),
            ),
        ),
    )

    is WallpaperIntent.BlurSelected -> Transition(
        state.copy(
            appearance = state.appearance.copy(
                wallpaperBlurDp = intent.blurDp.coerceIn(0, Appearance.MaxBlur),
            ),
        ),
    )

    is WallpaperIntent.AmbientSelected -> Transition(
        state.copy(
            appearance = state.appearance.copy(
                ambientAfterMinutes = intent.minutes.coerceAtLeast(0),
            ),
        ),
    )
}

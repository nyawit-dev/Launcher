package dev.nyawit.feature.settings.pictures

import androidx.lifecycle.viewModelScope
import dev.nyawit.core.ui.mvi.MviViewModel
import dev.nyawit.domain.appearance.AppearanceSettings
import dev.nyawit.domain.pictures.WallpaperSettings
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * The wallpaper editor's MVI loop: it keeps the chosen picture's access and stores it, and stores
 * the dim, blur, and ambient clock timer as they change.
 */
class WallpaperViewModel(
    private val wallpaper: WallpaperSettings,
    private val appearanceSettings: AppearanceSettings,
) : MviViewModel<WallpaperState, WallpaperIntent, WallpaperEffect>(WallpaperState()) {

    private var watching: Job? = null

    override fun dispatch(intent: WallpaperIntent) {
        when (intent) {
            WallpaperIntent.Started -> startWatching()
            WallpaperIntent.Stopped -> stopWatching()
            is WallpaperIntent.PictureChosen -> {
                wallpaper.keep(intent.uri)
                setState { state -> reduceWallpaper(state, intent).state }
            }
            WallpaperIntent.PictureCleared -> {
                wallpaper.clear()
                setState { state -> reduceWallpaper(state, intent).state }
            }
            is WallpaperIntent.SlideshowPhotosAdded,
            is WallpaperIntent.SlideshowPhotoRemoved,
            is WallpaperIntent.SlideshowIntervalSelected,
            -> {
                val after = reduceWallpaper(currentState, intent).state
                setState { after }
                wallpaper.setSlideshow(after.slideshowUris, after.slideshowIntervalMinutes)
            }
            WallpaperIntent.SlideshowCleared -> {
                val after = reduceWallpaper(currentState, intent).state
                setState { after }
                wallpaper.clearSlideshow()
            }
            WallpaperIntent.DimUp,
            WallpaperIntent.DimDown,
            is WallpaperIntent.BlurSelected,
            is WallpaperIntent.AmbientSelected,
            -> {
                val after = reduceWallpaper(currentState, intent).state
                setState { after }
                appearanceSettings.write(after.appearance)
            }
        }
    }

    private fun startWatching() {
        if (watching != null) return
        watching = viewModelScope.launch {
            launch {
                wallpaper.observeConfig().collect { config ->
                    setState { state ->
                        state.copy(
                            uri = config.uri,
                            slideshowUris = config.slideshowUris,
                            slideshowIntervalMinutes = config.slideshowIntervalMinutes,
                        )
                    }
                }
            }
            launch {
                appearanceSettings.observe().collect { appearance ->
                    setState { state -> state.copy(appearance = appearance) }
                }
            }
        }
    }

    private fun stopWatching() {
        watching?.cancel()
        watching = null
    }

    override fun onCleared() {
        watching?.cancel()
        watching = null
    }
}

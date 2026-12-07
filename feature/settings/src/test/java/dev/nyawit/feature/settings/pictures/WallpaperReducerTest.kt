package dev.nyawit.feature.settings.pictures

import dev.nyawit.domain.appearance.Appearance
import org.junit.Assert.assertEquals
import org.junit.Test

class WallpaperReducerTest {

    @Test
    fun `blur and ambient timeout update appearance`() {
        val blurred = reduceWallpaper(WallpaperState(), WallpaperIntent.BlurSelected(16)).state
        assertEquals(16, blurred.appearance.wallpaperBlurDp)

        val ambient = reduceWallpaper(blurred, WallpaperIntent.AmbientSelected(5)).state
        assertEquals(5, ambient.appearance.ambientAfterMinutes)

        val clamped = reduceWallpaper(ambient, WallpaperIntent.BlurSelected(100)).state
        assertEquals(Appearance.MaxBlur, clamped.appearance.wallpaperBlurDp)
    }
}

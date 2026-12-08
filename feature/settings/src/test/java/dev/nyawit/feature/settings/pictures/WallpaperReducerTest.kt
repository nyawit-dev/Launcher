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

    @Test
    fun `slideshow photos can be added, deduplicated, removed, interval updated, and cleared`() {
        val added = reduceWallpaper(
            WallpaperState(),
            WallpaperIntent.SlideshowPhotosAdded(listOf("content://a", "content://b", "content://a", "")),
        ).state
        assertEquals(listOf("content://a", "content://b"), added.slideshowUris)

        val withMore = reduceWallpaper(
            added,
            WallpaperIntent.SlideshowPhotosAdded(listOf("content://b", "content://c")),
        ).state
        assertEquals(listOf("content://a", "content://b", "content://c"), withMore.slideshowUris)

        val intervalSet = reduceWallpaper(
            withMore,
            WallpaperIntent.SlideshowIntervalSelected(15),
        ).state
        assertEquals(15, intervalSet.slideshowIntervalMinutes)

        val removed = reduceWallpaper(
            intervalSet,
            WallpaperIntent.SlideshowPhotoRemoved("content://b"),
        ).state
        assertEquals(listOf("content://a", "content://c"), removed.slideshowUris)

        val cleared = reduceWallpaper(removed, WallpaperIntent.SlideshowCleared).state
        assertEquals(emptyList<String>(), cleared.slideshowUris)
        assertEquals(0, cleared.slideshowIntervalMinutes)
    }
}

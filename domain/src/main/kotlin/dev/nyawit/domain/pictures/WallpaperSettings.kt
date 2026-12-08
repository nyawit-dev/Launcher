package dev.nyawit.domain.pictures

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Curated built-in procedural wallpapers addressable through [WallpaperSettings]. */
enum class WallpaperPreset(val uri: String) {
    AURORA("preset://aurora"),
    MIDNIGHT("preset://midnight"),
    HORIZON("preset://horizon"),
    GRID("preset://grid"),
    ;

    companion object {
        fun fromUri(uri: String?): WallpaperPreset? = entries.firstOrNull { it.uri == uri }
    }
}

/** Combined wallpaper and slideshow configuration stored by [WallpaperSettings]. */
data class WallpaperConfig(
    val uri: String? = null,
    val slideshowUris: List<String> = emptyList(),
    val slideshowIntervalMinutes: Int = 0,
)

/**
 * Port: the wallpaper the user chose, a picture's URI (or built-in [WallpaperPreset.uri]) the
 * launcher may keep reading, optional slideshow playlist, and whether there is one at all.
 */
interface WallpaperSettings {

    fun observe(): Flow<String?>

    fun observeConfig(): Flow<WallpaperConfig> = observe().map { WallpaperConfig(uri = it) }

    /** Keeps the access to [uri] across starts, and stores it. */
    fun keep(uri: String)

    fun clear()

    /** Saves a slideshow list of URIs and rotation interval in minutes (0 disables rotation). */
    fun setSlideshow(uris: List<String>, intervalMinutes: Int) {}

    fun clearSlideshow() {}
}

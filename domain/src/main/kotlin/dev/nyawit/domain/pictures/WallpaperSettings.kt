package dev.nyawit.domain.pictures

import kotlinx.coroutines.flow.Flow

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

/**
 * Port: the wallpaper the user chose, a picture's URI (or built-in [WallpaperPreset.uri]) the
 * launcher may keep reading, and whether there is one at all.
 */
interface WallpaperSettings {

    fun observe(): Flow<String?>

    /** Keeps the access to [uri] across starts, and stores it. */
    fun keep(uri: String)

    fun clear()
}

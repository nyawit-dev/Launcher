package dev.nyawit.platform.pictures

import android.content.Context
import android.content.Intent
import android.net.Uri
import dev.nyawit.domain.pictures.WallpaperConfig
import dev.nyawit.domain.pictures.WallpaperPreset
import dev.nyawit.domain.pictures.WallpaperSettings
import dev.nyawit.platform.preferences.changes
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** [WallpaperSettings] in one preferences file, keeping picked picture grants and preset URIs. */
class PreferencesWallpaperSettings(context: Context) : WallpaperSettings {

    private val appContext = context.applicationContext

    private val preferences = appContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    override fun observe(): Flow<String?> =
        preferences.changes().map { preferences.getString(KEY_URI, null) }.distinctUntilChanged()

    override fun observeConfig(): Flow<WallpaperConfig> =
        preferences.changes().map { readConfig() }.distinctUntilChanged()

    override fun keep(uri: String) {
        takePersistableReadPermission(uri)
        preferences.edit().putString(KEY_URI, uri).apply()
    }

    override fun clear() {
        preferences.edit().remove(KEY_URI).apply()
    }

    override fun setSlideshow(uris: List<String>, intervalMinutes: Int) {
        val cleanedUris = uris.map { it.trim() }.filter { it.isNotEmpty() }
        cleanedUris.forEach { takePersistableReadPermission(it) }
        preferences.edit()
            .apply {
                if (cleanedUris.isEmpty()) {
                    remove(KEY_SLIDESHOW_URIS)
                } else {
                    putString(KEY_SLIDESHOW_URIS, cleanedUris.joinToString(SEPARATOR))
                }
            }
            .putInt(KEY_SLIDESHOW_INTERVAL_MINUTES, intervalMinutes.coerceAtLeast(0))
            .apply()
    }

    override fun clearSlideshow() {
        preferences.edit()
            .remove(KEY_SLIDESHOW_URIS)
            .remove(KEY_SLIDESHOW_INTERVAL_MINUTES)
            .apply()
    }

    private fun readConfig(): WallpaperConfig {
        val slideshowUris = preferences.getString(KEY_SLIDESHOW_URIS, null)
            ?.split(SEPARATOR)
            ?.filter { it.isNotBlank() }
            ?: emptyList()
        return WallpaperConfig(
            uri = preferences.getString(KEY_URI, null),
            slideshowUris = slideshowUris,
            slideshowIntervalMinutes = preferences.getInt(KEY_SLIDESHOW_INTERVAL_MINUTES, 0),
        )
    }

    private fun takePersistableReadPermission(uri: String) {
        if (WallpaperPreset.fromUri(uri) != null) return
        runCatching {
            appContext.contentResolver.takePersistableUriPermission(
                Uri.parse(uri),
                Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        }
    }

    private companion object {
        const val FILE = "wallpaper"
        const val KEY_URI = "uri"
        const val KEY_SLIDESHOW_URIS = "slideshow_uris"
        const val KEY_SLIDESHOW_INTERVAL_MINUTES = "slideshow_interval_minutes"
        const val SEPARATOR = "\n"
    }
}

package dev.nyawit.platform.pictures

import android.content.Context
import android.content.Intent
import android.net.Uri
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

    override fun keep(uri: String) {
        if (WallpaperPreset.fromUri(uri) == null) {
            runCatching {
                appContext.contentResolver.takePersistableUriPermission(
                    Uri.parse(uri),
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
        }
        preferences.edit().putString(KEY_URI, uri).apply()
    }

    override fun clear() {
        preferences.edit().remove(KEY_URI).apply()
    }

    private companion object {
        const val FILE = "wallpaper"
        const val KEY_URI = "uri"
    }
}

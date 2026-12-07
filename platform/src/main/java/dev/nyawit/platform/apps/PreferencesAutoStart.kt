package dev.nyawit.platform.apps

import android.content.Context
import dev.nyawit.platform.preferences.changes
import dev.nyawit.domain.apps.AutoStartSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** [AutoStartSettings] in one preferences file: the chosen app's package name. */
class PreferencesAutoStart(context: Context) : AutoStartSettings {

    private val preferences =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    override fun observe(): Flow<String?> =
        preferences.changes().map { preferences.getString(KEY_PACKAGE, null) }.distinctUntilChanged()

    override fun write(packageName: String?) {
        preferences.edit().apply {
            if (packageName == null) remove(KEY_PACKAGE) else putString(KEY_PACKAGE, packageName)
        }.apply()
    }

    companion object {
        const val FILE = "auto_start"
        const val KEY_PACKAGE = "package"
    }
}

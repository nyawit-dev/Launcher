package dev.nyawit.platform.apps

import android.content.Context
import dev.nyawit.platform.preferences.changes
import dev.nyawit.domain.apps.AppArrangements
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** [AppArrangements] in one preferences file: the order as keys, one per line. */
class PreferencesAppArrangements(context: Context) : AppArrangements {

    private val preferences =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    override fun observe(): Flow<List<String>> =
        preferences.changes().map { read() }.distinctUntilChanged()

    override fun write(order: List<String>) {
        preferences.edit().putString(KEY_ORDER, order.joinToString(SEPARATOR)).apply()
    }

    private fun read(): List<String> =
        preferences.getString(KEY_ORDER, null)
            ?.split(SEPARATOR)
            ?.filter { it.isNotBlank() }
            ?: emptyList()

    private companion object {
        const val FILE = "arrangement"
        const val KEY_ORDER = "order"
        const val SEPARATOR = "\n"
    }
}

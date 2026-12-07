package dev.nyawit.platform.apps

import android.content.Context
import dev.nyawit.domain.apps.AppCustomization
import dev.nyawit.domain.apps.AppCustomizations
import dev.nyawit.domain.apps.Category
import dev.nyawit.platform.preferences.changes
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * [AppCustomizations] in one preferences file: hidden apps, pinned apps, renamed apps ([NAME_PREFIX]),
 * manual category overrides ([CAT_PREFIX]), and recent launch timestamps ([OPENED_PREFIX]).
 */
class PreferencesAppCustomizations(context: Context) : AppCustomizations {

    private val preferences =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    override fun observe(): Flow<Map<String, AppCustomization>> =
        preferences.changes().map { read() }.distinctUntilChanged()

    override fun setHidden(key: String, hidden: Boolean) {
        val hiddenKeys = preferences.getStringSet(KEY_HIDDEN, emptySet()).orEmpty().toMutableSet()
        if (hidden) hiddenKeys += key else hiddenKeys -= key
        preferences.edit().putStringSet(KEY_HIDDEN, hiddenKeys).apply()
    }

    override fun rename(key: String, name: String?) {
        preferences.edit().apply {
            if (name.isNullOrBlank()) remove(NAME_PREFIX + key) else putString(NAME_PREFIX + key, name)
        }.apply()
    }

    override fun setPinned(key: String, pinned: Boolean) {
        val pinnedKeys = preferences.getStringSet(KEY_PINNED, emptySet()).orEmpty().toMutableSet()
        if (pinned) pinnedKeys += key else pinnedKeys -= key
        preferences.edit().putStringSet(KEY_PINNED, pinnedKeys).apply()
    }

    override fun setCategory(key: String, category: Category?) {
        preferences.edit().apply {
            if (category == null || category == Category.ALL) {
                remove(CAT_PREFIX + key)
            } else {
                putString(CAT_PREFIX + key, category.name)
            }
        }.apply()
    }

    override fun recordLaunch(key: String, timestampMillis: Long) {
        preferences.edit().putLong(OPENED_PREFIX + key, timestampMillis).apply()
    }

    private fun read(): Map<String, AppCustomization> {
        val hidden = preferences.getStringSet(KEY_HIDDEN, emptySet()).orEmpty()
        val pinned = preferences.getStringSet(KEY_PINNED, emptySet()).orEmpty()
        val names = mutableMapOf<String, String>()
        val categories = mutableMapOf<String, Category>()
        val opened = mutableMapOf<String, Long>()

        preferences.all.forEach { (prefKey, value) ->
            when {
                prefKey.startsWith(NAME_PREFIX) && value is String ->
                    names[prefKey.removePrefix(NAME_PREFIX)] = value

                prefKey.startsWith(CAT_PREFIX) && value is String ->
                    Category.entries.firstOrNull { it.name == value && it != Category.ALL }?.let { cat ->
                        categories[prefKey.removePrefix(CAT_PREFIX)] = cat
                    }

                prefKey.startsWith(OPENED_PREFIX) && value is Long ->
                    opened[prefKey.removePrefix(OPENED_PREFIX)] = value
            }
        }

        val keys = hidden + pinned + names.keys + categories.keys + opened.keys
        return keys.associateWith { key ->
            AppCustomization(
                name = names[key],
                hidden = key in hidden,
                pinned = key in pinned,
                categoryOverride = categories[key],
                lastOpenedAt = opened[key] ?: 0L,
            )
        }
    }

    private companion object {
        const val FILE = "app_customizations"
        const val KEY_HIDDEN = "hidden"
        const val KEY_PINNED = "pinned"
        const val NAME_PREFIX = "name:"
        const val CAT_PREFIX = "cat:"
        const val OPENED_PREFIX = "opened:"
    }
}

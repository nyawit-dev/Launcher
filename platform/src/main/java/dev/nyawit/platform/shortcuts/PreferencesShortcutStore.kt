package dev.nyawit.platform.shortcuts

import android.content.Context
import dev.nyawit.domain.apps.Category
import dev.nyawit.domain.shortcuts.ShortcutKind
import dev.nyawit.domain.shortcuts.ShortcutStore
import dev.nyawit.domain.shortcuts.ShortcutTile
import dev.nyawit.platform.preferences.changes
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

/**
 * [ShortcutStore] backed by a JSON array stored in SharedPreferences (`shortcuts`).
 */
class PreferencesShortcutStore(context: Context) : ShortcutStore {

    private val preferences =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    override fun observe(): Flow<List<ShortcutTile>> =
        preferences.changes().map { read() }.distinctUntilChanged()

    override fun upsert(tile: ShortcutTile) {
        val current = read().toMutableList()
        val index = current.indexOfFirst { it.id == tile.id }
        if (index >= 0) {
            current[index] = tile
        } else {
            current += tile
        }
        write(current)
    }

    override fun remove(id: String) {
        val updated = read().filterNot { it.id == id }
        write(updated)
    }

    private fun read(): List<ShortcutTile> {
        val raw = preferences.getString(KEY_SHORTCUTS, null)?.takeIf { it.isNotBlank() }
            ?: return emptyList()
        val array = runCatching { JSONArray(raw) }.getOrNull() ?: return emptyList()
        return parseShortcutsJson(array)
    }

    private fun write(tiles: List<ShortcutTile>) {
        val array = encodeShortcutsJson(tiles)
        preferences.edit().putString(KEY_SHORTCUTS, array.toString()).apply()
    }

    internal companion object {
        const val FILE = "shortcuts"
        const val KEY_SHORTCUTS = "shortcuts"

        internal fun encodeShortcutsJson(tiles: List<ShortcutTile>): JSONArray =
            JSONArray().apply {
                tiles.forEach { tile ->
                    put(
                        JSONObject().apply {
                            put("id", tile.id)
                            put("label", tile.label)
                            put("kind", tile.kind.name)
                            put("target", tile.target)
                            put("category", tile.category.name)
                        },
                    )
                }
            }

        internal fun parseShortcutsJson(array: JSONArray): List<ShortcutTile> {
            val result = ArrayList<ShortcutTile>(array.length())
            for (index in 0 until array.length()) {
                val obj = array.optJSONObject(index) ?: continue
                parseShortcutTile(obj)?.let { result += it }
            }
            return result
        }

        internal fun parseShortcutTile(obj: JSONObject): ShortcutTile? {
            val id = (obj.opt("id") as? String)?.takeIf { it.isNotBlank() } ?: return null
            val label = (obj.opt("label") as? String)?.takeIf { it.isNotBlank() } ?: return null
            val target = (obj.opt("target") as? String)?.takeIf { it.isNotBlank() } ?: return null
            val kindName = obj.opt("kind") as? String ?: return null
            val kind = ShortcutKind.entries.firstOrNull { it.name == kindName } ?: return null
            val categoryName = obj.opt("category") as? String
            val category = Category.entries
                .firstOrNull { it.name == categoryName && it != Category.ALL }
                ?: Category.OTHER
            return ShortcutTile(
                id = id,
                label = label,
                kind = kind,
                target = target,
                category = category,
            )
        }
    }
}

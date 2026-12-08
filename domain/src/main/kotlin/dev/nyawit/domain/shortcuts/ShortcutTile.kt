package dev.nyawit.domain.shortcuts

import dev.nyawit.domain.apps.Category
import kotlinx.coroutines.flow.Flow

/** Action kind launched by a custom virtual tile on the home screen. */
enum class ShortcutKind {
    URL,
    DEEP_LINK,
    TV_INPUT,
}

/** A user-defined virtual shortcut tile (website, deep link, or TV/HDMI input). */
data class ShortcutTile(
    val id: String,
    val label: String,
    val kind: ShortcutKind,
    val target: String,
    val category: Category = Category.OTHER,
)

/** Port: stores and observes custom virtual shortcut tiles. */
interface ShortcutStore {
    fun observe(): Flow<List<ShortcutTile>>
    fun upsert(tile: ShortcutTile)
    fun remove(id: String)
}

package dev.nyawit.domain.backup

/** Summary of restoring launcher settings from an exported JSON backup. */
data class BackupRestoreResult(
    val restoredSections: Int,
    val skippedItems: Int = 0,
)

/** Port: exports and imports all launcher configuration as portable JSON. */
interface BackupManager {

    /** Serializes appearance, arrangement, app customizations, wallpaper, and auto-start into JSON. */
    suspend fun exportJson(): String

    /** Parses [json] and writes restored sections back to device storage. Throws on invalid JSON. */
    suspend fun importJson(json: String): BackupRestoreResult
}

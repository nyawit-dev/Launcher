package dev.nyawit.platform.backup

import android.content.Context
import android.content.SharedPreferences
import dev.nyawit.domain.appearance.AppSortOrder
import dev.nyawit.domain.appearance.Appearance
import dev.nyawit.domain.appearance.ClockStyle
import dev.nyawit.domain.appearance.HomeLayout
import dev.nyawit.domain.appearance.ThemeStyle
import dev.nyawit.domain.appearance.TileStyle
import dev.nyawit.domain.apps.Category
import dev.nyawit.domain.backup.BackupManager
import dev.nyawit.domain.backup.BackupRestoreResult
import dev.nyawit.domain.shortcuts.ShortcutTile
import dev.nyawit.platform.shortcuts.PreferencesShortcutStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * [BackupManager] backed by `org.json` that exports and imports all launcher SharedPreferences
 * (`appearance`, `arrangement`, `app_customizations`, `wallpaper`, `auto_start`, `shortcuts`, `security`, `weather`).
 */
class JsonBackupManager(context: Context) : BackupManager {

    private val appContext = context.applicationContext

    override suspend fun exportJson(): String = withContext(Dispatchers.IO) {
        JSONObject().apply {
            put(KEY_VERSION, BACKUP_VERSION)
            put(KEY_EXPORTED_AT, System.currentTimeMillis())
            put(SECTION_APPEARANCE, exportAppearance())
            put(SECTION_ARRANGEMENT, exportArrangement())
            put(SECTION_CUSTOMIZATIONS, exportCustomizations())
            put(SECTION_WALLPAPER, exportWallpaper())
            put(SECTION_WALLPAPER_SLIDESHOW, exportWallpaperSlideshow())
            put(SECTION_AUTO_START, exportAutoStart())
            put(SECTION_SHORTCUTS, exportShortcuts())
            put(SECTION_SECURITY, exportSecurity())
            put(SECTION_WEATHER, exportWeather())
        }.toString(2)
    }

    override suspend fun importJson(json: String): BackupRestoreResult = withContext(Dispatchers.IO) {
        if (json.isBlank()) throw IllegalArgumentException("Backup JSON is empty")
        val root = try {
            JSONObject(json)
        } catch (e: JSONException) {
            throw IllegalArgumentException("Malformed backup JSON", e)
        }

        var restoredSections = 0
        var skippedItems = 0

        if (root.has(SECTION_APPEARANCE)) {
            val section = root.optJSONObject(SECTION_APPEARANCE)
            if (section != null) {
                skippedItems += importAppearance(section)
                restoredSections++
            } else {
                skippedItems++
            }
        }

        if (root.has(SECTION_ARRANGEMENT)) {
            val section = root.optJSONArray(SECTION_ARRANGEMENT)
            if (section != null) {
                skippedItems += importArrangement(section)
                restoredSections++
            } else {
                skippedItems++
            }
        }

        if (root.has(SECTION_CUSTOMIZATIONS)) {
            val section = root.optJSONObject(SECTION_CUSTOMIZATIONS)
            if (section != null) {
                skippedItems += importCustomizations(section)
                restoredSections++
            } else {
                skippedItems++
            }
        }

        if (root.has(SECTION_WALLPAPER)) {
            val section = root.optJSONObject(SECTION_WALLPAPER)
            if (section != null) {
                skippedItems += importSingleStringSection(
                    obj = section,
                    jsonKey = KEY_WALLPAPER_URI,
                    prefsFile = FILE_WALLPAPER,
                    prefKey = KEY_WALLPAPER_URI,
                )
                restoredSections++
            } else {
                skippedItems++
            }
        }

        if (root.has(SECTION_WALLPAPER_SLIDESHOW)) {
            val section = root.optJSONObject(SECTION_WALLPAPER_SLIDESHOW)
            if (section != null) {
                skippedItems += importWallpaperSlideshow(section)
                restoredSections++
            } else {
                skippedItems++
            }
        }

        if (root.has(SECTION_AUTO_START)) {
            val section = root.optJSONObject(SECTION_AUTO_START)
            if (section != null) {
                skippedItems += importSingleStringSection(
                    obj = section,
                    jsonKey = KEY_AUTO_START_PACKAGE,
                    prefsFile = FILE_AUTO_START,
                    prefKey = KEY_AUTO_START_PACKAGE,
                )
                restoredSections++
            } else {
                skippedItems++
            }
        }

        if (root.has(SECTION_SHORTCUTS)) {
            val section = root.optJSONArray(SECTION_SHORTCUTS)
            if (section != null) {
                skippedItems += importShortcuts(section)
                restoredSections++
            } else {
                skippedItems++
            }
        }

        if (root.has(SECTION_SECURITY)) {
            val section = root.optJSONObject(SECTION_SECURITY)
            if (section != null) {
                skippedItems += importSecurity(section)
                restoredSections++
            } else {
                skippedItems++
            }
        }

        if (root.has(SECTION_WEATHER)) {
            val section = root.optJSONObject(SECTION_WEATHER)
            if (section != null) {
                skippedItems += importWeather(section)
                restoredSections++
            } else {
                skippedItems++
            }
        }

        if (restoredSections == 0) {
            throw IllegalArgumentException("Backup JSON contains no recognized sections")
        }

        BackupRestoreResult(
            restoredSections = restoredSections,
            skippedItems = skippedItems,
        )
    }

    private fun exportAppearance(): JSONObject {
        val preferences = prefs(FILE_APPEARANCE)
        val defaults = Appearance.Default
        return JSONObject().apply {
            put(KEY_THEME_STYLE, (enumByName<ThemeStyle>(preferences.getString(KEY_THEME_STYLE, null)) ?: defaults.theme.style).name)
            put(KEY_SHOW_APP_NAMES, preferences.getBoolean(KEY_SHOW_APP_NAMES, defaults.showAppNames))
            put(KEY_TILE_SIZE_DP, preferences.getInt(KEY_TILE_SIZE_DP, defaults.tileSizeDp))
            put(KEY_BACKGROUND_DIM, preferences.getInt(KEY_BACKGROUND_DIM, defaults.backgroundDim))
            put(KEY_WALLPAPER_BLUR_DP, preferences.getInt(KEY_WALLPAPER_BLUR_DP, defaults.wallpaperBlurDp))
            put(KEY_TILE_STYLE, (enumByName<TileStyle>(preferences.getString(KEY_TILE_STYLE, null)) ?: defaults.tileStyle).name)
            put(KEY_CLOCK_STYLE, (enumByName<ClockStyle>(preferences.getString(KEY_CLOCK_STYLE, null)) ?: defaults.clockStyle).name)
            put(KEY_HOME_LAYOUT, (enumByName<HomeLayout>(preferences.getString(KEY_HOME_LAYOUT, null)) ?: defaults.homeLayout).name)
            put(KEY_SORT_ORDER, (enumByName<AppSortOrder>(preferences.getString(KEY_SORT_ORDER, null)) ?: defaults.sortOrder).name)
            put(KEY_AMBIENT_MINUTES, preferences.getInt(KEY_AMBIENT_MINUTES, defaults.ambientAfterMinutes))
            put(KEY_AUTO_THEME_ENABLED, preferences.getBoolean(KEY_AUTO_THEME_ENABLED, defaults.autoTheme.enabled))
            put(KEY_AUTO_THEME_DAY_STYLE, (enumByName<ThemeStyle>(preferences.getString(KEY_AUTO_THEME_DAY_STYLE, null)) ?: defaults.autoTheme.dayStyle).name)
            put(KEY_AUTO_THEME_NIGHT_STYLE, (enumByName<ThemeStyle>(preferences.getString(KEY_AUTO_THEME_NIGHT_STYLE, null)) ?: defaults.autoTheme.nightStyle).name)
            put(KEY_AUTO_THEME_DAY_HOUR, preferences.getInt(KEY_AUTO_THEME_DAY_HOUR, defaults.autoTheme.dayStartHour))
            put(KEY_AUTO_THEME_NIGHT_HOUR, preferences.getInt(KEY_AUTO_THEME_NIGHT_HOUR, defaults.autoTheme.nightStartHour))
            put(KEY_ICON_PACK_PACKAGE, preferences.getString(KEY_ICON_PACK_PACKAGE, null)?.takeIf { it.isNotBlank() } ?: JSONObject.NULL)
        }
    }

    private fun exportArrangement(): JSONArray {
        val order = prefs(FILE_ARRANGEMENT)
            .getString(KEY_ORDER, null)
            ?.split(ORDER_SEPARATOR)
            ?.filter { it.isNotBlank() }
            ?: emptyList()
        return JSONArray(order)
    }

    private fun exportCustomizations(): JSONObject {
        val preferences = prefs(FILE_CUSTOMIZATIONS)
        val hidden = preferences.getStringSet(KEY_HIDDEN, emptySet()).orEmpty()
        val pinned = preferences.getStringSet(KEY_PINNED, emptySet()).orEmpty()
        val names = mutableMapOf<String, String>()
        val categories = mutableMapOf<String, Category>()
        val opened = mutableMapOf<String, Long>()
        val customIcons = mutableMapOf<String, String>()
        val customBanners = mutableMapOf<String, String>()

        preferences.all.forEach { (prefKey, value) ->
            when {
                prefKey.startsWith(NAME_PREFIX) && value is String ->
                    names[prefKey.removePrefix(NAME_PREFIX)] = value

                prefKey.startsWith(CAT_PREFIX) && value is String ->
                    enumByName<Category>(value)?.takeIf { it != Category.ALL }?.let { category ->
                        categories[prefKey.removePrefix(CAT_PREFIX)] = category
                    }

                prefKey.startsWith(OPENED_PREFIX) && value is Long ->
                    opened[prefKey.removePrefix(OPENED_PREFIX)] = value

                prefKey.startsWith(ICON_PREFIX) && value is String ->
                    customIcons[prefKey.removePrefix(ICON_PREFIX)] = value

                prefKey.startsWith(BANNER_PREFIX) && value is String ->
                    customBanners[prefKey.removePrefix(BANNER_PREFIX)] = value
            }
        }

        val keys = (hidden + pinned + names.keys + categories.keys + opened.keys + customIcons.keys + customBanners.keys).sorted()
        return JSONObject().apply {
            keys.forEach { key ->
                val entry = JSONObject().apply {
                    names[key]?.let { put(KEY_CUSTOM_NAME, it) }
                    if (key in hidden) put(KEY_HIDDEN, true)
                    if (key in pinned) put(KEY_PINNED, true)
                    categories[key]?.let { put(KEY_CUSTOM_CATEGORY, it.name) }
                    opened[key]?.takeIf { it > 0L }?.let { put(KEY_CUSTOM_LAST_OPENED_AT, it) }
                    customIcons[key]?.let { put(KEY_CUSTOM_ICON_PATH, it) }
                    customBanners[key]?.let { put(KEY_CUSTOM_BANNER_PATH, it) }
                }
                put(key, entry)
            }
        }
    }

    private fun exportWallpaper(): JSONObject {
        val uri = prefs(FILE_WALLPAPER).getString(KEY_WALLPAPER_URI, null)
        return JSONObject().put(KEY_WALLPAPER_URI, uri ?: JSONObject.NULL)
    }

    private fun exportWallpaperSlideshow(): JSONObject {
        val preferences = prefs(FILE_WALLPAPER)
        val uris = preferences.getString(KEY_SLIDESHOW_URIS, null)
            ?.split(ORDER_SEPARATOR)
            ?.filter { it.isNotBlank() }
            ?: emptyList()
        val intervalMinutes = preferences.getInt(KEY_SLIDESHOW_INTERVAL_MINUTES, 0)
        return JSONObject().apply {
            put(KEY_JSON_SLIDESHOW_URIS, JSONArray(uris))
            put(KEY_JSON_SLIDESHOW_INTERVAL_MINUTES, intervalMinutes)
        }
    }

    private fun exportAutoStart(): JSONObject {
        val pkg = prefs(FILE_AUTO_START).getString(KEY_AUTO_START_PACKAGE, null)
        return JSONObject().put(KEY_AUTO_START_PACKAGE, pkg ?: JSONObject.NULL)
    }

    private fun exportShortcuts(): JSONArray {
        val raw = prefs(PreferencesShortcutStore.FILE)
            .getString(PreferencesShortcutStore.KEY_SHORTCUTS, null)
            ?.takeIf { it.isNotBlank() }
            ?: return JSONArray()
        val parsed = runCatching { JSONArray(raw) }.getOrNull() ?: return JSONArray()
        return PreferencesShortcutStore.encodeShortcutsJson(
            PreferencesShortcutStore.parseShortcutsJson(parsed),
        )
    }

    private fun exportSecurity(): JSONObject {
        val preferences = prefs(FILE_SECURITY)
        val lockedApps = preferences.getStringSet(KEY_LOCKED_APPS, emptySet()).orEmpty().sorted()
        return JSONObject().apply {
            put(KEY_JSON_KID_MODE, preferences.getBoolean(KEY_KID_MODE, false))
            put(KEY_JSON_LOCK_SETTINGS, preferences.getBoolean(KEY_LOCK_SETTINGS, false))
            put(KEY_JSON_LOCKED_APP_KEYS, JSONArray(lockedApps))
        }
    }

    private fun exportWeather(): JSONObject {
        val preferences = prefs(FILE_WEATHER)
        val lat = readPrefDouble(preferences, KEY_WEATHER_LAT)
        val lon = readPrefDouble(preferences, KEY_WEATHER_LON)
        return JSONObject().apply {
            put(KEY_JSON_WEATHER_ENABLED, preferences.getBoolean(KEY_WEATHER_ENABLED, false))
            put(KEY_JSON_WEATHER_CITY_NAME, preferences.getString(KEY_WEATHER_CITY_NAME, "").orEmpty())
            put(KEY_JSON_WEATHER_LATITUDE, lat ?: JSONObject.NULL)
            put(KEY_JSON_WEATHER_LONGITUDE, lon ?: JSONObject.NULL)
        }
    }

    private fun importAppearance(obj: JSONObject): Int {
        var skipped = 0
        val editor = prefs(FILE_APPEARANCE).edit()

        skipped += restoreEnum(obj, KEY_THEME_STYLE, editor, ThemeStyle.entries)
        skipped += restoreBoolean(obj, KEY_SHOW_APP_NAMES, editor)
        skipped += restoreInt(obj, KEY_TILE_SIZE_DP, editor)
        skipped += restoreInt(obj, KEY_BACKGROUND_DIM, editor)
        skipped += restoreInt(obj, KEY_WALLPAPER_BLUR_DP, editor)
        skipped += restoreEnum(obj, KEY_TILE_STYLE, editor, TileStyle.entries)
        skipped += restoreEnum(obj, KEY_CLOCK_STYLE, editor, ClockStyle.entries)
        skipped += restoreEnum(obj, KEY_HOME_LAYOUT, editor, HomeLayout.entries)
        skipped += restoreEnum(obj, KEY_SORT_ORDER, editor, AppSortOrder.entries)
        skipped += restoreInt(obj, KEY_AMBIENT_MINUTES, editor)
        skipped += restoreBoolean(obj, KEY_AUTO_THEME_ENABLED, editor)
        skipped += restoreEnum(obj, KEY_AUTO_THEME_DAY_STYLE, editor, ThemeStyle.entries)
        skipped += restoreEnum(obj, KEY_AUTO_THEME_NIGHT_STYLE, editor, ThemeStyle.entries)
        skipped += restoreInt(obj, KEY_AUTO_THEME_DAY_HOUR, editor)
        skipped += restoreInt(obj, KEY_AUTO_THEME_NIGHT_HOUR, editor)
        skipped += restoreOptionalString(obj, KEY_ICON_PACK_PACKAGE, editor)

        editor.commit()
        return skipped
    }

    private fun importArrangement(array: JSONArray): Int {
        var skipped = 0
        val order = ArrayList<String>(array.length())
        for (index in 0 until array.length()) {
            val item = array.opt(index)
            if (item is String && item.isNotBlank()) {
                order += item
            } else {
                skipped++
            }
        }
        prefs(FILE_ARRANGEMENT).edit()
            .putString(KEY_ORDER, order.joinToString(ORDER_SEPARATOR))
            .commit()
        return skipped
    }

    private fun importCustomizations(obj: JSONObject): Int {
        var skipped = 0
        val hidden = mutableSetOf<String>()
        val pinned = mutableSetOf<String>()
        val editor = prefs(FILE_CUSTOMIZATIONS).edit().clear()

        val iterator = obj.keys()
        while (iterator.hasNext()) {
            val appKey = iterator.next()
            val entry = obj.optJSONObject(appKey)
            if (appKey.isBlank() || entry == null) {
                skipped++
                continue
            }

            if (entry.has(KEY_CUSTOM_NAME) && !entry.isNull(KEY_CUSTOM_NAME)) {
                val name = entry.opt(KEY_CUSTOM_NAME) as? String
                if (name != null && name.isNotBlank()) {
                    editor.putString(NAME_PREFIX + appKey, name)
                } else {
                    skipped++
                }
            }

            if (entry.has(KEY_HIDDEN) && !entry.isNull(KEY_HIDDEN)) {
                val isHidden = entry.opt(KEY_HIDDEN) as? Boolean
                if (isHidden == true) {
                    hidden += appKey
                } else if (isHidden == null) {
                    skipped++
                }
            }

            if (entry.has(KEY_PINNED) && !entry.isNull(KEY_PINNED)) {
                val isPinned = entry.opt(KEY_PINNED) as? Boolean
                if (isPinned == true) {
                    pinned += appKey
                } else if (isPinned == null) {
                    skipped++
                }
            }

            if (entry.has(KEY_CUSTOM_CATEGORY) && !entry.isNull(KEY_CUSTOM_CATEGORY)) {
                val rawCategory = entry.opt(KEY_CUSTOM_CATEGORY) as? String
                val category = enumByName<Category>(rawCategory)
                if (category == null) {
                    skipped++
                } else if (category != Category.ALL) {
                    editor.putString(CAT_PREFIX + appKey, category.name)
                }
            }

            if (entry.has(KEY_CUSTOM_LAST_OPENED_AT) && !entry.isNull(KEY_CUSTOM_LAST_OPENED_AT)) {
                val openedAt = (entry.opt(KEY_CUSTOM_LAST_OPENED_AT) as? Number)?.toLong()
                if (openedAt != null && openedAt > 0L) {
                    editor.putLong(OPENED_PREFIX + appKey, openedAt)
                } else if (openedAt == null) {
                    skipped++
                }
            }

            if (entry.has(KEY_CUSTOM_ICON_PATH) && !entry.isNull(KEY_CUSTOM_ICON_PATH)) {
                val iconPath = entry.opt(KEY_CUSTOM_ICON_PATH) as? String
                if (iconPath != null && iconPath.isNotBlank()) {
                    editor.putString(ICON_PREFIX + appKey, iconPath)
                } else if (iconPath == null) {
                    skipped++
                }
            }

            if (entry.has(KEY_CUSTOM_BANNER_PATH) && !entry.isNull(KEY_CUSTOM_BANNER_PATH)) {
                val bannerPath = entry.opt(KEY_CUSTOM_BANNER_PATH) as? String
                if (bannerPath != null && bannerPath.isNotBlank()) {
                    editor.putString(BANNER_PREFIX + appKey, bannerPath)
                } else if (bannerPath == null) {
                    skipped++
                }
            }
        }

        editor.putStringSet(KEY_HIDDEN, hidden)
            .putStringSet(KEY_PINNED, pinned)
            .commit()
        return skipped
    }

    private fun importWallpaperSlideshow(obj: JSONObject): Int {
        var skipped = 0
        val editor = prefs(FILE_WALLPAPER).edit()

        if (obj.has(KEY_JSON_SLIDESHOW_URIS)) {
            if (obj.isNull(KEY_JSON_SLIDESHOW_URIS)) {
                editor.remove(KEY_SLIDESHOW_URIS)
            } else {
                val array = obj.optJSONArray(KEY_JSON_SLIDESHOW_URIS)
                if (array != null) {
                    val uris = ArrayList<String>(array.length())
                    for (index in 0 until array.length()) {
                        val item = array.opt(index)
                        if (item is String && item.isNotBlank()) {
                            uris += item.trim()
                        } else {
                            skipped++
                        }
                    }
                    if (uris.isEmpty()) {
                        editor.remove(KEY_SLIDESHOW_URIS)
                    } else {
                        editor.putString(KEY_SLIDESHOW_URIS, uris.joinToString(ORDER_SEPARATOR))
                    }
                } else {
                    skipped++
                }
            }
        }

        if (obj.has(KEY_JSON_SLIDESHOW_INTERVAL_MINUTES) && !obj.isNull(KEY_JSON_SLIDESHOW_INTERVAL_MINUTES)) {
            val interval = (obj.opt(KEY_JSON_SLIDESHOW_INTERVAL_MINUTES) as? Number)?.toInt()
            if (interval != null) {
                editor.putInt(KEY_SLIDESHOW_INTERVAL_MINUTES, interval.coerceAtLeast(0))
            } else {
                skipped++
            }
        }

        editor.commit()
        return skipped
    }

    private fun importShortcuts(array: JSONArray): Int {
        var skipped = 0
        val restored = ArrayList<ShortcutTile>(array.length())
        for (index in 0 until array.length()) {
            val obj = array.optJSONObject(index)
            val tile = obj?.let { PreferencesShortcutStore.parseShortcutTile(it) }
            if (tile != null) {
                restored += tile
            } else {
                skipped++
            }
        }
        prefs(PreferencesShortcutStore.FILE).edit()
            .putString(
                PreferencesShortcutStore.KEY_SHORTCUTS,
                PreferencesShortcutStore.encodeShortcutsJson(restored).toString(),
            )
            .commit()
        return skipped
    }

    private fun importSecurity(obj: JSONObject): Int {
        var skipped = 0
        // Never clear FILE_SECURITY here so an existing PIN hash is preserved unless explicitly supplied.
        val editor = prefs(FILE_SECURITY).edit()

        if (obj.has(KEY_JSON_KID_MODE) && !obj.isNull(KEY_JSON_KID_MODE)) {
            val kidMode = obj.opt(KEY_JSON_KID_MODE) as? Boolean
            if (kidMode != null) {
                editor.putBoolean(KEY_KID_MODE, kidMode)
            } else {
                skipped++
            }
        }

        if (obj.has(KEY_JSON_LOCK_SETTINGS) && !obj.isNull(KEY_JSON_LOCK_SETTINGS)) {
            val lockSettings = obj.opt(KEY_JSON_LOCK_SETTINGS) as? Boolean
            if (lockSettings != null) {
                editor.putBoolean(KEY_LOCK_SETTINGS, lockSettings)
            } else {
                skipped++
            }
        }

        if (obj.has(KEY_JSON_LOCKED_APP_KEYS)) {
            if (obj.isNull(KEY_JSON_LOCKED_APP_KEYS)) {
                editor.putStringSet(KEY_LOCKED_APPS, emptySet())
            } else {
                val array = obj.optJSONArray(KEY_JSON_LOCKED_APP_KEYS)
                if (array != null) {
                    val locked = mutableSetOf<String>()
                    for (index in 0 until array.length()) {
                        val item = array.opt(index)
                        if (item is String && item.isNotBlank()) {
                            locked += item
                        } else {
                            skipped++
                        }
                    }
                    editor.putStringSet(KEY_LOCKED_APPS, locked)
                } else {
                    skipped++
                }
            }
        }

        if (obj.has(KEY_JSON_PIN_HASH) && !obj.isNull(KEY_JSON_PIN_HASH)) {
            val pinHash = obj.opt(KEY_JSON_PIN_HASH) as? String
            if (pinHash != null && pinHash.isNotBlank()) {
                editor.putString(KEY_PIN_HASH, pinHash)
            } else {
                skipped++
            }
        }

        editor.commit()
        return skipped
    }

    private fun importWeather(obj: JSONObject): Int {
        var skipped = 0
        val editor = prefs(FILE_WEATHER).edit()

        skipped += restoreBoolean(obj, KEY_JSON_WEATHER_ENABLED, editor)

        if (obj.has(KEY_JSON_WEATHER_CITY_NAME)) {
            if (obj.isNull(KEY_JSON_WEATHER_CITY_NAME)) {
                editor.putString(KEY_WEATHER_CITY_NAME, "")
            } else {
                val cityName = obj.opt(KEY_JSON_WEATHER_CITY_NAME) as? String
                if (cityName != null) {
                    editor.putString(KEY_WEATHER_CITY_NAME, cityName)
                } else {
                    skipped++
                }
            }
        }

        skipped += restoreOptionalDoubleAsString(obj, KEY_JSON_WEATHER_LATITUDE, KEY_WEATHER_LAT, editor)
        skipped += restoreOptionalDoubleAsString(obj, KEY_JSON_WEATHER_LONGITUDE, KEY_WEATHER_LON, editor)

        editor.commit()
        return skipped
    }

    private fun restoreOptionalDoubleAsString(
        obj: JSONObject,
        jsonKey: String,
        prefKey: String,
        editor: SharedPreferences.Editor,
    ): Int {
        if (!obj.has(jsonKey)) return 0
        if (obj.isNull(jsonKey)) {
            editor.remove(prefKey)
            return 0
        }
        val num = (obj.opt(jsonKey) as? Number)?.toDouble()?.takeIf { !it.isNaN() } ?: return 1
        editor.putString(prefKey, num.toString())
        return 0
    }

    private fun readPrefDouble(preferences: SharedPreferences, key: String): Double? {
        val raw = preferences.all[key] ?: return null
        return when (raw) {
            is Number -> raw.toDouble().takeIf { !it.isNaN() }
            is String -> raw.toDoubleOrNull()?.takeIf { !it.isNaN() }
            else -> null
        }
    }

    private fun importSingleStringSection(
        obj: JSONObject,
        jsonKey: String,
        prefsFile: String,
        prefKey: String,
    ): Int {
        val editor = prefs(prefsFile).edit()
        if (!obj.has(jsonKey) || obj.isNull(jsonKey)) {
            editor.remove(prefKey).commit()
            return 0
        }
        val value = obj.opt(jsonKey) as? String
        return if (value != null) {
            if (value.isBlank()) editor.remove(prefKey) else editor.putString(prefKey, value)
            editor.commit()
            0
        } else {
            1
        }
    }

    private fun <T : Enum<T>> restoreEnum(
        obj: JSONObject,
        key: String,
        editor: SharedPreferences.Editor,
        entries: List<T>,
    ): Int {
        if (!obj.has(key) || obj.isNull(key)) return 0
        val raw = obj.opt(key) as? String ?: return 1
        val matched = entries.firstOrNull { it.name == raw } ?: return 1
        editor.putString(key, matched.name)
        return 0
    }

    private fun restoreBoolean(
        obj: JSONObject,
        key: String,
        editor: SharedPreferences.Editor,
    ): Int {
        if (!obj.has(key) || obj.isNull(key)) return 0
        val value = obj.opt(key) as? Boolean ?: return 1
        editor.putBoolean(key, value)
        return 0
    }

    private fun restoreInt(
        obj: JSONObject,
        key: String,
        editor: SharedPreferences.Editor,
    ): Int {
        if (!obj.has(key) || obj.isNull(key)) return 0
        val value = obj.opt(key) as? Number ?: return 1
        editor.putInt(key, value.toInt())
        return 0
    }

    private fun restoreOptionalString(
        obj: JSONObject,
        key: String,
        editor: SharedPreferences.Editor,
    ): Int {
        if (!obj.has(key)) return 0
        if (obj.isNull(key)) {
            editor.remove(key)
            return 0
        }
        val value = obj.opt(key) as? String ?: return 1
        if (value.isBlank()) editor.remove(key) else editor.putString(key, value)
        return 0
    }

    private inline fun <reified T : Enum<T>> enumByName(name: String?): T? =
        if (name == null) null else enumValues<T>().firstOrNull { it.name == name }

    private fun prefs(name: String): SharedPreferences =
        appContext.getSharedPreferences(name, Context.MODE_PRIVATE)

    private companion object {
        const val BACKUP_VERSION = 1

        const val KEY_VERSION = "version"
        const val KEY_EXPORTED_AT = "exportedAt"

        const val SECTION_APPEARANCE = "appearance"
        const val SECTION_ARRANGEMENT = "arrangement"
        const val SECTION_CUSTOMIZATIONS = "customizations"
        const val SECTION_WALLPAPER = "wallpaper"
        const val SECTION_WALLPAPER_SLIDESHOW = "wallpaperSlideshow"
        const val SECTION_AUTO_START = "autoStart"
        const val SECTION_SHORTCUTS = "shortcuts"
        const val SECTION_SECURITY = "security"
        const val SECTION_WEATHER = "weather"

        const val FILE_APPEARANCE = "appearance"
        const val KEY_THEME_STYLE = "theme_style"
        const val KEY_SHOW_APP_NAMES = "show_app_names"
        const val KEY_TILE_SIZE_DP = "tile_size_dp"
        const val KEY_BACKGROUND_DIM = "background_dim"
        const val KEY_WALLPAPER_BLUR_DP = "wallpaper_blur_dp"
        const val KEY_TILE_STYLE = "tile_style"
        const val KEY_CLOCK_STYLE = "clock_style"
        const val KEY_HOME_LAYOUT = "home_layout"
        const val KEY_SORT_ORDER = "sort_order"
        const val KEY_AMBIENT_MINUTES = "ambient_after_minutes"
        const val KEY_AUTO_THEME_ENABLED = "auto_theme_enabled"
        const val KEY_AUTO_THEME_DAY_STYLE = "auto_theme_day_style"
        const val KEY_AUTO_THEME_NIGHT_STYLE = "auto_theme_night_style"
        const val KEY_AUTO_THEME_DAY_HOUR = "auto_theme_day_hour"
        const val KEY_AUTO_THEME_NIGHT_HOUR = "auto_theme_night_hour"
        const val KEY_ICON_PACK_PACKAGE = "icon_pack_package"

        const val FILE_ARRANGEMENT = "arrangement"
        const val KEY_ORDER = "order"
        const val ORDER_SEPARATOR = "\n"

        const val FILE_CUSTOMIZATIONS = "app_customizations"
        const val KEY_HIDDEN = "hidden"
        const val KEY_PINNED = "pinned"
        const val NAME_PREFIX = "name:"
        const val CAT_PREFIX = "cat:"
        const val OPENED_PREFIX = "opened:"
        const val ICON_PREFIX = "icon:"
        const val BANNER_PREFIX = "banner:"
        const val KEY_CUSTOM_NAME = "name"
        const val KEY_CUSTOM_CATEGORY = "category"
        const val KEY_CUSTOM_LAST_OPENED_AT = "lastOpenedAt"
        const val KEY_CUSTOM_ICON_PATH = "customIconPath"
        const val KEY_CUSTOM_BANNER_PATH = "customBannerPath"

        const val FILE_WALLPAPER = "wallpaper"
        const val KEY_WALLPAPER_URI = "uri"
        const val KEY_SLIDESHOW_URIS = "slideshow_uris"
        const val KEY_SLIDESHOW_INTERVAL_MINUTES = "slideshow_interval_minutes"
        const val KEY_JSON_SLIDESHOW_URIS = "slideshowUris"
        const val KEY_JSON_SLIDESHOW_INTERVAL_MINUTES = "slideshowIntervalMinutes"

        const val FILE_AUTO_START = "auto_start"
        const val KEY_AUTO_START_PACKAGE = "package"

        const val FILE_SECURITY = "security"
        const val KEY_PIN_HASH = "pin_hash"
        const val KEY_KID_MODE = "kid_mode"
        const val KEY_LOCK_SETTINGS = "lock_settings"
        const val KEY_LOCKED_APPS = "locked_apps"
        const val KEY_JSON_PIN_HASH = "pinHash"
        const val KEY_JSON_KID_MODE = "kidMode"
        const val KEY_JSON_LOCK_SETTINGS = "lockSettings"
        const val KEY_JSON_LOCKED_APP_KEYS = "lockedAppKeys"

        const val FILE_WEATHER = "weather"
        const val KEY_WEATHER_ENABLED = "enabled"
        const val KEY_WEATHER_CITY_NAME = "city_name"
        const val KEY_WEATHER_LAT = "lat"
        const val KEY_WEATHER_LON = "lon"
        const val KEY_JSON_WEATHER_ENABLED = "enabled"
        const val KEY_JSON_WEATHER_CITY_NAME = "cityName"
        const val KEY_JSON_WEATHER_LATITUDE = "latitude"
        const val KEY_JSON_WEATHER_LONGITUDE = "longitude"
    }
}

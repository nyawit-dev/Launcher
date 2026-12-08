package dev.nyawit.platform.appearance

import android.content.Context
import dev.nyawit.domain.appearance.AppSortOrder
import dev.nyawit.domain.appearance.Appearance
import dev.nyawit.domain.appearance.AppearanceSettings
import dev.nyawit.domain.appearance.AutoThemeSchedule
import dev.nyawit.domain.appearance.ClockStyle
import dev.nyawit.domain.appearance.HomeLayout
import dev.nyawit.domain.appearance.ThemeAppearance
import dev.nyawit.domain.appearance.ThemeStyle
import dev.nyawit.domain.appearance.TileStyle
import dev.nyawit.platform.preferences.changes
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** [AppearanceSettings] in one preferences file, a key per value. */
class PreferencesAppearanceSettings(context: Context) : AppearanceSettings {

    private val preferences =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    override fun observe(): Flow<Appearance> =
        preferences.changes().map { read() }.distinctUntilChanged()

    override fun write(appearance: Appearance) {
        preferences.edit()
            .putString(KEY_STYLE, appearance.theme.style.name)
            .putBoolean(KEY_SHOW_APP_NAMES, appearance.showAppNames)
            .putInt(KEY_TILE_SIZE, appearance.tileSizeDp)
            .putInt(KEY_BACKGROUND_DIM, appearance.backgroundDim)
            .putInt(KEY_WALLPAPER_BLUR, appearance.wallpaperBlurDp)
            .putString(KEY_TILE_STYLE, appearance.tileStyle.name)
            .putString(KEY_CLOCK_STYLE, appearance.clockStyle.name)
            .putString(KEY_HOME_LAYOUT, appearance.homeLayout.name)
            .putString(KEY_SORT_ORDER, appearance.sortOrder.name)
            .putInt(KEY_AMBIENT_MINUTES, appearance.ambientAfterMinutes)
            .putBoolean(KEY_AUTO_ENABLED, appearance.autoTheme.enabled)
            .putString(KEY_AUTO_DAY_STYLE, appearance.autoTheme.dayStyle.name)
            .putString(KEY_AUTO_NIGHT_STYLE, appearance.autoTheme.nightStyle.name)
            .putInt(KEY_AUTO_DAY_HOUR, appearance.autoTheme.dayStartHour)
            .putInt(KEY_AUTO_NIGHT_HOUR, appearance.autoTheme.nightStartHour)
            .apply {
                val iconPack = appearance.iconPackPackage?.takeIf { it.isNotBlank() }
                if (iconPack == null) {
                    remove(KEY_ICON_PACK_PACKAGE)
                } else {
                    putString(KEY_ICON_PACK_PACKAGE, iconPack)
                }
            }
            .apply()
    }

    private fun read(): Appearance {
        val defaults = Appearance.Default
        val style = ThemeStyle.entries.firstOrNull { it.name == preferences.getString(KEY_STYLE, null) }
            ?: defaults.theme.style
        val dayStyle = ThemeStyle.entries.firstOrNull { it.name == preferences.getString(KEY_AUTO_DAY_STYLE, null) }
            ?: defaults.autoTheme.dayStyle
        val nightStyle = ThemeStyle.entries.firstOrNull { it.name == preferences.getString(KEY_AUTO_NIGHT_STYLE, null) }
            ?: defaults.autoTheme.nightStyle

        return Appearance(
            theme = ThemeAppearance(style = style),
            showAppNames = preferences.getBoolean(KEY_SHOW_APP_NAMES, defaults.showAppNames),
            tileSizeDp = preferences.getInt(KEY_TILE_SIZE, defaults.tileSizeDp),
            backgroundDim = preferences.getInt(KEY_BACKGROUND_DIM, defaults.backgroundDim),
            wallpaperBlurDp = preferences.getInt(KEY_WALLPAPER_BLUR, defaults.wallpaperBlurDp),
            tileStyle = TileStyle.entries.firstOrNull { it.name == preferences.getString(KEY_TILE_STYLE, null) }
                ?: defaults.tileStyle,
            clockStyle = ClockStyle.entries.firstOrNull { it.name == preferences.getString(KEY_CLOCK_STYLE, null) }
                ?: defaults.clockStyle,
            homeLayout = HomeLayout.entries.firstOrNull { it.name == preferences.getString(KEY_HOME_LAYOUT, null) }
                ?: defaults.homeLayout,
            sortOrder = AppSortOrder.entries.firstOrNull { it.name == preferences.getString(KEY_SORT_ORDER, null) }
                ?: defaults.sortOrder,
            ambientAfterMinutes = preferences.getInt(KEY_AMBIENT_MINUTES, defaults.ambientAfterMinutes),
            autoTheme = AutoThemeSchedule(
                enabled = preferences.getBoolean(KEY_AUTO_ENABLED, defaults.autoTheme.enabled),
                dayStyle = dayStyle,
                nightStyle = nightStyle,
                dayStartHour = preferences.getInt(KEY_AUTO_DAY_HOUR, defaults.autoTheme.dayStartHour),
                nightStartHour = preferences.getInt(KEY_AUTO_NIGHT_HOUR, defaults.autoTheme.nightStartHour),
            ),
            iconPackPackage = preferences.getString(KEY_ICON_PACK_PACKAGE, null)?.takeIf { it.isNotBlank() },
        )
    }

    private companion object {
        const val FILE = "appearance"
        const val KEY_STYLE = "theme_style"
        const val KEY_SHOW_APP_NAMES = "show_app_names"
        const val KEY_TILE_SIZE = "tile_size_dp"
        const val KEY_BACKGROUND_DIM = "background_dim"
        const val KEY_WALLPAPER_BLUR = "wallpaper_blur_dp"
        const val KEY_TILE_STYLE = "tile_style"
        const val KEY_CLOCK_STYLE = "clock_style"
        const val KEY_HOME_LAYOUT = "home_layout"
        const val KEY_SORT_ORDER = "sort_order"
        const val KEY_AMBIENT_MINUTES = "ambient_after_minutes"
        const val KEY_AUTO_ENABLED = "auto_theme_enabled"
        const val KEY_AUTO_DAY_STYLE = "auto_theme_day_style"
        const val KEY_AUTO_NIGHT_STYLE = "auto_theme_night_style"
        const val KEY_AUTO_DAY_HOUR = "auto_theme_day_hour"
        const val KEY_AUTO_NIGHT_HOUR = "auto_theme_night_hour"
        const val KEY_ICON_PACK_PACKAGE = "icon_pack_package"
    }
}

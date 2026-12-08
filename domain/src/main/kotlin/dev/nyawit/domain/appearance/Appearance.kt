package dev.nyawit.domain.appearance

import java.util.Calendar
import java.util.TimeZone

/** How app tiles render their visual artwork on the home screen. */
enum class TileStyle {
    AUTO,
    ICON_CARD,
    MONOGRAM,
    COMPACT,
}

/** How the clock widget in the home bar is presented. */
enum class ClockStyle {
    COMPACT,
    EDITORIAL,
    HIDDEN,
}

/** How apps are arranged on the home screen. */
enum class HomeLayout {
    CAROUSEL,
    GRID,
    SPOTLIGHT_GRID,
}

/** How apps in the home carousel are sorted (pinned apps always stay first). */
enum class AppSortOrder {
    CUSTOM,
    RECENT,
    NAME,
}

/**
 * Automatic daytime/nighttime theme switching schedule.
 * [dayStyle] is active from [dayStartHour] (inclusive) until [nightStartHour] (exclusive).
 */
data class AutoThemeSchedule(
    val enabled: Boolean = false,
    val dayStyle: ThemeStyle = ThemeStyle.DEFAULT_LIGHT,
    val nightStyle: ThemeStyle = ThemeStyle.DEFAULT_DARK,
    val dayStartHour: Int = 6,
    val nightStartHour: Int = 18,
) {
    fun resolveStyle(hourOfDay: Int): ThemeStyle {
        val normalizedHour = ((hourOfDay % 24) + 24) % 24
        val isDay = if (dayStartHour <= nightStartHour) {
            normalizedHour in dayStartHour until nightStartHour
        } else {
            normalizedHour >= dayStartHour || normalizedHour < nightStartHour
        }
        return if (isDay) dayStyle else nightStyle
    }
}

/**
 * How the launcher looks: the theme (or auto day/night schedule), tile presentation,
 * wallpaper dim/blur, sort order, clock presentation, and idle ambient clock timer.
 */
data class Appearance(
    val theme: ThemeAppearance = ThemeAppearance.Default,
    val showAppNames: Boolean = true,
    val tileSizeDp: Int = MediumTile,
    val backgroundDim: Int = 40,
    val wallpaperBlurDp: Int = 0,
    val tileStyle: TileStyle = TileStyle.AUTO,
    val clockStyle: ClockStyle = ClockStyle.COMPACT,
    val homeLayout: HomeLayout = HomeLayout.CAROUSEL,
    val sortOrder: AppSortOrder = AppSortOrder.CUSTOM,
    val ambientAfterMinutes: Int = 0,
    val autoTheme: AutoThemeSchedule = AutoThemeSchedule(),
    val iconPackPackage: String? = null,
) {
    /** Returns the active [ThemeAppearance] for the current [hourOfDay] (or for local device clock). */
    fun effectiveTheme(hourOfDay: Int = currentLocalHour()): ThemeAppearance =
        if (autoTheme.enabled) {
            ThemeAppearance(style = autoTheme.resolveStyle(hourOfDay))
        } else {
            theme
        }

    /** Returns the active [ThemeAppearance] derived from [epochMillis] and [timeZoneId]. */
    fun effectiveThemeAt(epochMillis: Long, timeZoneId: String): ThemeAppearance {
        if (!autoTheme.enabled) return theme
        val calendar = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).apply {
            timeInMillis = epochMillis
        }
        return effectiveTheme(calendar.get(Calendar.HOUR_OF_DAY))
    }

    companion object {
        const val SmallTile = 140
        const val MediumTile = 168
        const val LargeTile = 200
        const val DimStep = 20
        const val BlurStep = 8
        const val MaxBlur = 24

        val TileSizes = listOf(SmallTile, MediumTile, LargeTile)
        val BlurLevels = listOf(0, 8, 16, 24)
        val AmbientTimeouts = listOf(0, 2, 5, 10)

        val Default = Appearance()

        private fun currentLocalHour(): Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    }
}

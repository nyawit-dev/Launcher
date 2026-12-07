package dev.nyawit.domain.appearance

/** Category of [ThemeStyle] in Settings: Dark or Light only. */
enum class ThemeStyleCategory {
    DARK,
    LIGHT,
}

/** Complete visual style preset for the launcher (surfaces, built-in accent, shapes, borders, motion, backdrop). */
enum class ThemeStyle(val defaultAccent: AccentColor) {
    // Dark styles
    DEFAULT_DARK(AccentColor.BLUE),
    AMOLED_BLACK(AccentColor.CYAN),
    NORDIC_FROST(AccentColor.MINT),
    GLASS_DARK(AccentColor.CYAN),
    CINEMA_NOIR(AccentColor.GOLD),
    COMIC_DARK(AccentColor.ORANGE),
    CYBER_NEON(AccentColor.CYAN),
    RETRO_ARCADE(AccentColor.LIME),
    ANTARIKSA(AccentColor.INDIGO),
    SAWIT_ESTATE(AccentColor.SAWIT),
    SUNSET_LOUNGE(AccentColor.AMBER),
    AQUA_LIQUID(AccentColor.MINT),

    // Light styles
    DEFAULT_LIGHT(AccentColor.BLUE),
    NORDIC_SNOW(AccentColor.TEAL),
    GLASS_LIGHT(AccentColor.INDIGO),
    CRYSTAL_PRISM(AccentColor.INDIGO),
    COMIC_LIGHT(AccentColor.PINK),
    WARM_PARCHMENT(AccentColor.ORANGE),
    MINT_BREEZE(AccentColor.GREEN),
    SUNSET_DAY(AccentColor.AMBER),
}

val ThemeStyle.isDark: Boolean
    get() = when (this) {
        ThemeStyle.DEFAULT_LIGHT,
        ThemeStyle.NORDIC_SNOW,
        ThemeStyle.GLASS_LIGHT,
        ThemeStyle.CRYSTAL_PRISM,
        ThemeStyle.COMIC_LIGHT,
        ThemeStyle.WARM_PARCHMENT,
        ThemeStyle.MINT_BREEZE,
        ThemeStyle.SUNSET_DAY -> false

        ThemeStyle.DEFAULT_DARK,
        ThemeStyle.AMOLED_BLACK,
        ThemeStyle.NORDIC_FROST,
        ThemeStyle.GLASS_DARK,
        ThemeStyle.CINEMA_NOIR,
        ThemeStyle.COMIC_DARK,
        ThemeStyle.CYBER_NEON,
        ThemeStyle.RETRO_ARCADE,
        ThemeStyle.ANTARIKSA,
        ThemeStyle.SAWIT_ESTATE,
        ThemeStyle.SUNSET_LOUNGE,
        ThemeStyle.AQUA_LIQUID -> true
    }

val ThemeStyle.category: ThemeStyleCategory
    get() = if (isDark) ThemeStyleCategory.DARK else ThemeStyleCategory.LIGHT

/**
 * User's theme configuration driven entirely by [style] (which carries its curated accent).
 */
data class ThemeAppearance(
    val style: ThemeStyle = ThemeStyle.DEFAULT_DARK,
    val accent: AccentColor = style.defaultAccent,
) {
    val isDark: Boolean get() = style.isDark

    companion object {
        val Default = ThemeAppearance()
    }
}

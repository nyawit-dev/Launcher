package dev.nyawit.domain.appearance

/**
 * The colors of the menus and the settings, by what each is for, in a theme ([colorRoles]); and
 * the home screen's accent & ambient backdrop. Each `on…` color is for text and icons on the
 * color it names, and reads on it. ARGB, as Android takes them.
 */
data class ColorRoles(
    /** Behind a screen of its own. */
    val screen: Int,
    /** A panel or a dialog. */
    val surface: Int,
    /** On a panel: a field, a list's container, a tonal button. */
    val surfaceHigh: Int,
    /** A chip, a thumbnail not drawn yet, a track. */
    val surfaceHighest: Int,
    val onSurface: Int,
    /** Secondary text and icons: a supporting line, a hint, a label. */
    val onSurfaceVariant: Int,
    /** An outlined field's edge. */
    val outline: Int,
    val outlineVariant: Int,
    /** The accent, in the menus and settings: a filled button, what's chosen, a check. */
    val primary: Int,
    val onPrimary: Int,
    /** A badge, a tonal mark of the accent. */
    val primaryContainer: Int,
    val onPrimaryContainer: Int,
    /** Deleting, and what went wrong. */
    val error: Int,
    val onError: Int,
    val errorContainer: Int,
    val onErrorContainer: Int,
    /** The focused entry or button: light on a dark theme, dark on a light one. */
    val inverseSurface: Int,
    val inverseOnSurface: Int,
    /** The focused entry while OK is held on it. */
    val inverseSurfacePressed: Int,
    /** The accent on the home screen: a focused tile's frame. */
    val homeAccent: Int,
    /** Ambient backdrop gradient stops used when no custom wallpaper is set (and in previews). */
    val backdropStart: Int,
    val backdropMid: Int,
    val backdropEnd: Int,
    /** Border on unfocused cards/tiles (e.g. comic ink, glass hairline, OLED edge). */
    val cardBorder: Int,
    /** Focus glow / comic hard shadow color. */
    val focusEffectColor: Int,
)

/**
 * The surfaces one [ThemeStyle] draws its screens on. The accent's colors are worked out apart
 * ([colorRoles]), so a style only says how its screens look, dark or light.
 */
private data class StyleSurface(
    val dark: Boolean,
    val screen: Int,
    val surface: Int,
    val surfaceHigh: Int,
    val surfaceHighest: Int,
    val onSurface: Int,
    val onSurfaceVariant: Int,
    val outline: Int,
    val outlineVariant: Int,
    val inverseSurface: Int,
    val inverseOnSurface: Int,
    val inverseSurfacePressed: Int,
    val backdropStart: Int,
    val backdropMid: Int,
    val backdropEnd: Int,
    val cardBorder: Int,
)

private val DefaultDark = StyleSurface(
    dark = true,
    screen = 0xFF101418.argb,
    surface = 0xFF1C232B.argb,
    surfaceHigh = 0xFF262D36.argb,
    surfaceHighest = 0xFF313944.argb,
    onSurface = 0xFFEEF1F5.argb,
    onSurfaceVariant = 0xFFA9B3BF.argb,
    outline = 0xFF6B7682.argb,
    outlineVariant = 0xFF343C46.argb,
    inverseSurface = 0xFFEEF1F5.argb,
    inverseOnSurface = 0xFF1C232B.argb,
    inverseSurfacePressed = 0xFFC4CAD2.argb,
    backdropStart = 0xFF0D1117.argb,
    backdropMid = 0xFF151C24.argb,
    backdropEnd = 0xFF1D2632.argb,
    cardBorder = 0x33FFFFFF.argb,
)

private val DefaultLight = StyleSurface(
    dark = false,
    screen = 0xFFF3F5F8.argb,
    surface = 0xFFFFFFFF.argb,
    surfaceHigh = 0xFFE8ECF1.argb,
    surfaceHighest = 0xFFDCE2E9.argb,
    onSurface = 0xFF161B22.argb,
    onSurfaceVariant = 0xFF4F5A66.argb,
    outline = 0xFF7D8894.argb,
    outlineVariant = 0xFFCDD4DC.argb,
    inverseSurface = 0xFF1F252D.argb,
    inverseOnSurface = 0xFFEEF1F5.argb,
    inverseSurfacePressed = 0xFF4A535E.argb,
    backdropStart = 0xFFE8EEF5.argb,
    backdropMid = 0xFFF2F5F9.argb,
    backdropEnd = 0xFFDCE4EE.argb,
    cardBorder = 0x22000000.argb,
)

private val AmoledBlack = StyleSurface(
    dark = true,
    screen = 0xFF000000.argb,
    surface = 0xFF0A0B0E.argb,
    surfaceHigh = 0xFF14161B.argb,
    surfaceHighest = 0xFF1E222A.argb,
    onSurface = 0xFFF7F8FA.argb,
    onSurfaceVariant = 0xFF9BA3B0.argb,
    outline = 0xFF565E6B.argb,
    outlineVariant = 0xFF262A33.argb,
    inverseSurface = 0xFFF7F8FA.argb,
    inverseOnSurface = 0xFF000000.argb,
    inverseSurfacePressed = 0xFFD0D4DC.argb,
    backdropStart = 0xFF000000.argb,
    backdropMid = 0xFF050608.argb,
    backdropEnd = 0xFF0C0E14.argb,
    cardBorder = 0x2EFFFFFF.argb,
)

private val NordicFrost = StyleSurface(
    dark = true,
    screen = 0xFF111820.argb,
    surface = 0xFF192430.argb,
    surfaceHigh = 0xFF22303F.argb,
    surfaceHighest = 0xFF2C3D4F.argb,
    onSurface = 0xFFEAF1F8.argb,
    onSurfaceVariant = 0xFF9EB3C8.argb,
    outline = 0xFF637A91.argb,
    outlineVariant = 0xFF2F4052.argb,
    inverseSurface = 0xFFEAF1F8.argb,
    inverseOnSurface = 0xFF131D27.argb,
    inverseSurfacePressed = 0xFFC0D0E0.argb,
    backdropStart = 0xFF0F1720.argb,
    backdropMid = 0xFF182635.argb,
    backdropEnd = 0xFF23384C.argb,
    cardBorder = 0x30A9C7E4.argb,
)

private val GlassDark = StyleSurface(
    dark = true,
    screen = 0xFF0B101B.argb,
    surface = 0xB3192233.argb,
    surfaceHigh = 0xCC243046.argb,
    surfaceHighest = 0xE031405C.argb,
    onSurface = 0xFFF1F5FC.argb,
    onSurfaceVariant = 0xFFB0BED6.argb,
    outline = 0xFF7083A3.argb,
    outlineVariant = 0x44FFFFFF.argb,
    inverseSurface = 0xFFF2F6FF.argb,
    inverseOnSurface = 0xFF101726.argb,
    inverseSurfacePressed = 0xFFCBD6EB.argb,
    backdropStart = 0xFF090E1A.argb,
    backdropMid = 0xFF14213B.argb,
    backdropEnd = 0xFF1D1B38.argb,
    cardBorder = 0x47FFFFFF.argb,
)

private val GlassLight = StyleSurface(
    dark = false,
    screen = 0xFFE4ECF7.argb,
    surface = 0xCCFFFFFF.argb,
    surfaceHigh = 0xD9EEF3FA.argb,
    surfaceHighest = 0xE6DFE8F4.argb,
    onSurface = 0xFF141C28.argb,
    onSurfaceVariant = 0xFF475569.argb,
    outline = 0xFF7A8BA3.argb,
    outlineVariant = 0x66FFFFFF.argb,
    inverseSurface = 0xFF182232.argb,
    inverseOnSurface = 0xFFF5F8FC.argb,
    inverseSurfacePressed = 0xFF3A4961.argb,
    backdropStart = 0xFFD9E6F7.argb,
    backdropMid = 0xFFECEFF9.argb,
    backdropEnd = 0xFFD7E3F2.argb,
    cardBorder = 0x80FFFFFF.argb,
)

private val CinemaNoir = StyleSurface(
    dark = true,
    screen = 0xFF09080C.argb,
    surface = 0xFF14121A.argb,
    surfaceHigh = 0xFF1F1C27.argb,
    surfaceHighest = 0xFF2B2735.argb,
    onSurface = 0xFFF7F3EB.argb,
    onSurfaceVariant = 0xFFB8B0A4.argb,
    outline = 0xFF756C60.argb,
    outlineVariant = 0xFF332E3C.argb,
    inverseSurface = 0xFFF7F3EB.argb,
    inverseOnSurface = 0xFF14121A.argb,
    inverseSurfacePressed = 0xFFD4CCC0.argb,
    backdropStart = 0xFF070609.argb,
    backdropMid = 0xFF14101B.argb,
    backdropEnd = 0xFF1F151D.argb,
    cardBorder = 0x2BF7E7CE.argb,
)

/** Comic: warm ink and paper, heavier contrast, as a printed page. */
private val ComicDark = StyleSurface(
    dark = true,
    screen = 0xFF171016.argb,
    surface = 0xFF241A24.argb,
    surfaceHigh = 0xFF322432.argb,
    surfaceHighest = 0xFF423042.argb,
    onSurface = 0xFFFFF0E6.argb,
    onSurfaceVariant = 0xFFC9B6C6.argb,
    outline = 0xFF877383.argb,
    outlineVariant = 0xFF463648.argb,
    inverseSurface = 0xFFFFF0E6.argb,
    inverseOnSurface = 0xFF241A24.argb,
    inverseSurfacePressed = 0xFFD9C3D3.argb,
    backdropStart = 0xFF140D13.argb,
    backdropMid = 0xFF221622.argb,
    backdropEnd = 0xFF2D1D2C.argb,
    cardBorder = 0xFFFFE6D6.argb,
)

private val ComicLight = StyleSurface(
    dark = false,
    screen = 0xFFF7EFE2.argb,
    surface = 0xFFFFFBF4.argb,
    surfaceHigh = 0xFFF0E4D2.argb,
    surfaceHighest = 0xFFE6D6C0.argb,
    onSurface = 0xFF201A16.argb,
    onSurfaceVariant = 0xFF5C4F44.argb,
    outline = 0xFF8A7766.argb,
    outlineVariant = 0xFFD8C8B4.argb,
    inverseSurface = 0xFF2A211B.argb,
    inverseOnSurface = 0xFFFFF4E8.argb,
    inverseSurfacePressed = 0xFF56463A.argb,
    backdropStart = 0xFFF5E9D6.argb,
    backdropMid = 0xFFFBF3E4.argb,
    backdropEnd = 0xFFEDE0C9.argb,
    cardBorder = 0xFF201A16.argb,
)

private val CyberNeon = StyleSurface(
    dark = true,
    screen = 0xFF080514.argb,
    surface = 0xFF120C28.argb,
    surfaceHigh = 0xFF1C143C.argb,
    surfaceHighest = 0xFF281E52.argb,
    onSurface = 0xFFF1ECFF.argb,
    onSurfaceVariant = 0xFFB0A3DB.argb,
    outline = 0xFF6B5BA8.argb,
    outlineVariant = 0xFF322563.argb,
    inverseSurface = 0xFFF1ECFF.argb,
    inverseOnSurface = 0xFF120C28.argb,
    inverseSurfacePressed = 0xFFC7BCEB.argb,
    backdropStart = 0xFF070412.argb,
    backdropMid = 0xFF150B2E.argb,
    backdropEnd = 0xFF260D3D.argb,
    cardBorder = 0x669E86FF.argb,
)

private val RetroArcade = StyleSurface(
    dark = true,
    screen = 0xFF07110B.argb,
    surface = 0xFF0E1D14.argb,
    surfaceHigh = 0xFF152B1E.argb,
    surfaceHighest = 0xFF1E3B29.argb,
    onSurface = 0xFFE3FFE9.argb,
    onSurfaceVariant = 0xFF8BC49A.argb,
    outline = 0xFF4B825B.argb,
    outlineVariant = 0xFF254D32.argb,
    inverseSurface = 0xFFE3FFE9.argb,
    inverseOnSurface = 0xFF09160E.argb,
    inverseSurfacePressed = 0xFFAEE0B9.argb,
    backdropStart = 0xFF050D08.argb,
    backdropMid = 0xFF0B1C12.argb,
    backdropEnd = 0xFF132C1D.argb,
    cardBorder = 0x6668D88A.argb,
)

/** Antariksa: deep space, always dark, whatever the device's mode. */
private val Space = StyleSurface(
    dark = true,
    screen = 0xFF05070F.argb,
    surface = 0xFF0D1220.argb,
    surfaceHigh = 0xFF161D2E.argb,
    surfaceHighest = 0xFF212A3E.argb,
    onSurface = 0xFFE7ECF7.argb,
    onSurfaceVariant = 0xFF9AA7C2.argb,
    outline = 0xFF5D6B88.argb,
    outlineVariant = 0xFF2A3450.argb,
    inverseSurface = 0xFFE7ECF7.argb,
    inverseOnSurface = 0xFF0D1220.argb,
    inverseSurfacePressed = 0xFFB9C6DE.argb,
    backdropStart = 0xFF04060E.argb,
    backdropMid = 0xFF0B1228.argb,
    backdropEnd = 0xFF17183B.argb,
    cardBorder = 0x3D9AB8FF.argb,
)

private val SawitEstate = StyleSurface(
    dark = true,
    screen = 0xFF0B1209.argb,
    surface = 0xFF152111.argb,
    surfaceHigh = 0xFF1F301A.argb,
    surfaceHighest = 0xFF2A4123.argb,
    onSurface = 0xFFF2F6EE.argb,
    onSurfaceVariant = 0xFFA9BD9F.argb,
    outline = 0xFF637D59.argb,
    outlineVariant = 0xFF304429.argb,
    inverseSurface = 0xFFF2F6EE.argb,
    inverseOnSurface = 0xFF142010.argb,
    inverseSurfacePressed = 0xFFC5D4BE.argb,
    backdropStart = 0xFF0E160B.argb,
    backdropMid = 0xFF1B2A12.argb,
    backdropEnd = 0xFF2A3F1B.argb,
    cardBorder = 0x389DC986.argb,
)

private val SunsetLounge = StyleSurface(
    dark = true,
    screen = 0xFF140D13.argb,
    surface = 0xFF21161F.argb,
    surfaceHigh = 0xFF2E1F2A.argb,
    surfaceHighest = 0xFF3E2936.argb,
    onSurface = 0xFFFFF1EB.argb,
    onSurfaceVariant = 0xFFD0AEB5.argb,
    outline = 0xFF8A6872.argb,
    outlineVariant = 0xFF47303C.argb,
    inverseSurface = 0xFFFFF1EB.argb,
    inverseOnSurface = 0xFF21161F.argb,
    inverseSurfacePressed = 0xFFDCC3BE.argb,
    backdropStart = 0xFF130B17.argb,
    backdropMid = 0xFF2A1624.argb,
    backdropEnd = 0xFF421F23.argb,
    cardBorder = 0x38FFAF9E.argb,
)

private val NordicSnow = StyleSurface(
    dark = false,
    screen = 0xFFEDF3F8.argb,
    surface = 0xFFF9FCFF.argb,
    surfaceHigh = 0xFFE3ECF5.argb,
    surfaceHighest = 0xFFD4E1EE.argb,
    onSurface = 0xFF10202E.argb,
    onSurfaceVariant = 0xFF476075.argb,
    outline = 0xFF6F889E.argb,
    outlineVariant = 0xFFC1D2E2.argb,
    inverseSurface = 0xFF16293A.argb,
    inverseOnSurface = 0xFFF4F9FD.argb,
    inverseSurfacePressed = 0xFF39536A.argb,
    backdropStart = 0xFFE6EFF7.argb,
    backdropMid = 0xFFF2F7FB.argb,
    backdropEnd = 0xFFD9E6F2.argb,
    cardBorder = 0x28183A5A.argb,
)

private val WarmParchment = StyleSurface(
    dark = false,
    screen = 0xFFF5EFE3.argb,
    surface = 0xFFFFFAF0.argb,
    surfaceHigh = 0xFFEDE3D1.argb,
    surfaceHighest = 0xFFE2D4BC.argb,
    onSurface = 0xFF281F15.argb,
    onSurfaceVariant = 0xFF665643.argb,
    outline = 0xFF917D66.argb,
    outlineVariant = 0xFFD8C9B2.argb,
    inverseSurface = 0xFF312418.argb,
    inverseOnSurface = 0xFFFFF8EC.argb,
    inverseSurfacePressed = 0xFF594534.argb,
    backdropStart = 0xFFF2E8D5.argb,
    backdropMid = 0xFFF9F3E6.argb,
    backdropEnd = 0xFFEADBC3.argb,
    cardBorder = 0x264A3722.argb,
)

private val MintBreeze = StyleSurface(
    dark = false,
    screen = 0xFFEAF6F0.argb,
    surface = 0xFFF7FCF9.argb,
    surfaceHigh = 0xFFDDEEE4.argb,
    surfaceHighest = 0xFFCDE3D7.argb,
    onSurface = 0xFF10241A.argb,
    onSurfaceVariant = 0xFF3F614E.argb,
    outline = 0xFF668E77.argb,
    outlineVariant = 0xFFBBD7C6.argb,
    inverseSurface = 0xFF142E21.argb,
    inverseOnSurface = 0xFFF2FBF6.argb,
    inverseSurfacePressed = 0xFF345946.argb,
    backdropStart = 0xFFE1F2E8.argb,
    backdropMid = 0xFFF0FAF4.argb,
    backdropEnd = 0xFFD4EBDD.argb,
    cardBorder = 0x281B5E3A.argb,
)

private val SunsetDay = StyleSurface(
    dark = false,
    screen = 0xFFFCF0EB.argb,
    surface = 0xFFFFF8F5.argb,
    surfaceHigh = 0xFFF5E1D8.argb,
    surfaceHighest = 0xFFECD1C5.argb,
    onSurface = 0xFF2D1916.argb,
    onSurfaceVariant = 0xFF6E4C46.argb,
    outline = 0xFF99716A.argb,
    outlineVariant = 0xFFE0C2B9.argb,
    inverseSurface = 0xFF361D19.argb,
    inverseOnSurface = 0xFFFFF5F1.argb,
    inverseSurfacePressed = 0xFF5E3932.argb,
    backdropStart = 0xFFFBE7DF.argb,
    backdropMid = 0xFFFFF3EE.argb,
    backdropEnd = 0xFFF4D6CA.argb,
    cardBorder = 0x287A3528.argb,
)

private val AquaLiquid = StyleSurface(
    dark = true,
    screen = 0xFF06131C.argb,
    surface = 0xA80F2634.argb,
    surfaceHigh = 0xC4163445.argb,
    surfaceHighest = 0xDE1E455B.argb,
    onSurface = 0xFFEEFBFA.argb,
    onSurfaceVariant = 0xFFA5CED4.argb,
    outline = 0xFF5D9BA6.argb,
    outlineVariant = 0x4D7BF4E0.argb,
    inverseSurface = 0xFFEBFBFA.argb,
    inverseOnSurface = 0xFF081B26.argb,
    inverseSurfacePressed = 0xFFBBE7E5.argb,
    backdropStart = 0xFF05111A.argb,
    backdropMid = 0xFF092333.argb,
    backdropEnd = 0xFF0D2F3A.argb,
    cardBorder = 0x599CFCEB.argb,
)

private val CrystalPrism = StyleSurface(
    dark = false,
    screen = 0xFFEAF1FD.argb,
    surface = 0xC7FFFFFF.argb,
    surfaceHigh = 0xD9F0F5FF.argb,
    surfaceHighest = 0xE6E4ECFC.argb,
    onSurface = 0xFF141B2D.argb,
    onSurfaceVariant = 0xFF475470.argb,
    outline = 0xFF7989AC.argb,
    outlineVariant = 0x73FFFFFF.argb,
    inverseSurface = 0xFF17213B.argb,
    inverseOnSurface = 0xFFF4F7FF.argb,
    inverseSurfacePressed = 0xFF39486E.argb,
    backdropStart = 0xFFE2ECFC.argb,
    backdropMid = 0xFFF4F6FF.argb,
    backdropEnd = 0xFFE7E2FA.argb,
    cardBorder = 0x99FFFFFF.argb,
)

private fun surfaceOf(style: ThemeStyle): StyleSurface = when (style) {
    ThemeStyle.DEFAULT_DARK -> DefaultDark
    ThemeStyle.DEFAULT_LIGHT -> DefaultLight
    ThemeStyle.AMOLED_BLACK -> AmoledBlack
    ThemeStyle.NORDIC_FROST -> NordicFrost
    ThemeStyle.NORDIC_SNOW -> NordicSnow
    ThemeStyle.GLASS_DARK -> GlassDark
    ThemeStyle.GLASS_LIGHT -> GlassLight
    ThemeStyle.CINEMA_NOIR -> CinemaNoir
    ThemeStyle.COMIC_DARK -> ComicDark
    ThemeStyle.COMIC_LIGHT -> ComicLight
    ThemeStyle.CYBER_NEON -> CyberNeon
    ThemeStyle.RETRO_ARCADE -> RetroArcade
    ThemeStyle.ANTARIKSA -> Space
    ThemeStyle.SAWIT_ESTATE -> SawitEstate
    ThemeStyle.SUNSET_LOUNGE -> SunsetLounge
    ThemeStyle.WARM_PARCHMENT -> WarmParchment
    ThemeStyle.MINT_BREEZE -> MintBreeze
    ThemeStyle.SUNSET_DAY -> SunsetDay
    ThemeStyle.AQUA_LIQUID -> AquaLiquid
    ThemeStyle.CRYSTAL_PRISM -> CrystalPrism
}

/** The colors [theme] makes: its style's surfaces, and the accent's tones for its mode. */
fun colorRoles(theme: ThemeAppearance): ColorRoles {
    val surface = surfaceOf(theme.style)
    val accent = theme.accent
    val dark = surface.dark
    val primary = if (dark) accent.tone80 else accent.tone40
    val focusEffect = when (theme.style) {
        ThemeStyle.COMIC_DARK -> 0xFF0B070B.argb
        ThemeStyle.COMIC_LIGHT -> 0xFF201A16.argb
        else -> accent.vivid
    }

    return ColorRoles(
        screen = surface.screen,
        surface = surface.surface,
        surfaceHigh = surface.surfaceHigh,
        surfaceHighest = surface.surfaceHighest,
        onSurface = surface.onSurface,
        onSurfaceVariant = surface.onSurfaceVariant,
        outline = surface.outline,
        outlineVariant = surface.outlineVariant,
        primary = primary,
        onPrimary = if (dark) accent.tone20 else 0xFFFFFFFF.argb,
        primaryContainer = if (dark) accent.tone30 else accent.tone90,
        onPrimaryContainer = if (dark) accent.tone90 else accent.tone10,
        error = if (dark) 0xFFFF897D.argb else 0xFFBA1A1A.argb,
        onError = if (dark) 0xFF690005.argb else 0xFFFFFFFF.argb,
        errorContainer = if (dark) 0xFF93000A.argb else 0xFFFFDAD6.argb,
        onErrorContainer = if (dark) 0xFFFFDAD6.argb else 0xFF410002.argb,
        inverseSurface = surface.inverseSurface,
        inverseOnSurface = surface.inverseOnSurface,
        inverseSurfacePressed = surface.inverseSurfacePressed,
        homeAccent = accent.vivid,
        backdropStart = surface.backdropStart,
        backdropMid = surface.backdropMid,
        backdropEnd = surface.backdropEnd,
        cardBorder = surface.cardBorder,
        focusEffectColor = focusEffect,
    )
}

private val Long.argb: Int get() = toInt()
private val Int.argb: Int get() = this

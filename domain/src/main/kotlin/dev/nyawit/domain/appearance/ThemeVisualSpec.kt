package dev.nyawit.domain.appearance

/** Procedural ambient background pattern paired with a [ThemeStyle]. */
enum class BackdropPattern {
    NONE,
    AURORA,
    STARFIELD,
    HALFTONE,
    CYBER_GRID,
}

/** Typographic personality paired with a [ThemeStyle]. */
enum class TypographyTone {
    MODERN,
    BOLD_COMIC,
    MONO_ARCADE,
    EDITORIAL_SERIF,
}

/** Surface finish / border treatment paired with a [ThemeStyle]. */
enum class SurfaceFinish {
    SOLID,
    GLASS_SHEEN,
    HARD_INK,
    NEON_EDGE,
}

/**
 * Tactile visual tokens defining a [ThemeStyle]'s geometry, borders, focus feedback, typography,
 * surface finish, and ambient pattern. Pure Kotlin so `:domain` stays free of Android deps.
 */
data class ThemeVisualSpec(
    val cornerDp: Int,
    val chipCornerDp: Int,
    val borderWidthDp: Int,
    val unfocusedBorderWidthDp: Int,
    val focusScale: Float,
    val hardShadowOffsetDp: Int,
    val glowAlpha: Float,
    val surfaceAlpha: Float,
    val backdropPattern: BackdropPattern,
    val typographyTone: TypographyTone = TypographyTone.MODERN,
    val surfaceFinish: SurfaceFinish = SurfaceFinish.SOLID,
    val prefersMonospaceClock: Boolean = false,
)

fun visualSpecOf(style: ThemeStyle): ThemeVisualSpec = when (style) {
    ThemeStyle.DEFAULT_DARK,
    ThemeStyle.DEFAULT_LIGHT -> ThemeVisualSpec(
        cornerDp = 20,
        chipCornerDp = 24,
        borderWidthDp = 2,
        unfocusedBorderWidthDp = 0,
        focusScale = 1.05f,
        hardShadowOffsetDp = 0,
        glowAlpha = 0f,
        surfaceAlpha = 1f,
        backdropPattern = BackdropPattern.NONE,
        typographyTone = TypographyTone.MODERN,
        surfaceFinish = SurfaceFinish.SOLID,
    )

    ThemeStyle.AMOLED_BLACK -> ThemeVisualSpec(
        cornerDp = 18,
        chipCornerDp = 24,
        borderWidthDp = 2,
        unfocusedBorderWidthDp = 1,
        focusScale = 1.05f,
        hardShadowOffsetDp = 0,
        glowAlpha = 0.28f,
        surfaceAlpha = 1f,
        backdropPattern = BackdropPattern.NONE,
        typographyTone = TypographyTone.MODERN,
        surfaceFinish = SurfaceFinish.NEON_EDGE,
    )

    ThemeStyle.NORDIC_FROST,
    ThemeStyle.NORDIC_SNOW -> ThemeVisualSpec(
        cornerDp = 22,
        chipCornerDp = 24,
        borderWidthDp = 2,
        unfocusedBorderWidthDp = 1,
        focusScale = 1.04f,
        hardShadowOffsetDp = 0,
        glowAlpha = 0.14f,
        surfaceAlpha = 1f,
        backdropPattern = BackdropPattern.AURORA,
        typographyTone = TypographyTone.EDITORIAL_SERIF,
        surfaceFinish = SurfaceFinish.SOLID,
    )

    ThemeStyle.GLASS_DARK,
    ThemeStyle.GLASS_LIGHT -> ThemeVisualSpec(
        cornerDp = 24,
        chipCornerDp = 24,
        borderWidthDp = 2,
        unfocusedBorderWidthDp = 1,
        focusScale = 1.06f,
        hardShadowOffsetDp = 0,
        glowAlpha = 0.30f,
        surfaceAlpha = 0.68f,
        backdropPattern = BackdropPattern.AURORA,
        typographyTone = TypographyTone.MODERN,
        surfaceFinish = SurfaceFinish.GLASS_SHEEN,
    )

    ThemeStyle.AQUA_LIQUID,
    ThemeStyle.CRYSTAL_PRISM -> ThemeVisualSpec(
        cornerDp = 28,
        chipCornerDp = 28,
        borderWidthDp = 2,
        unfocusedBorderWidthDp = 1,
        focusScale = 1.06f,
        hardShadowOffsetDp = 0,
        glowAlpha = 0.34f,
        surfaceAlpha = 0.62f,
        backdropPattern = BackdropPattern.AURORA,
        typographyTone = TypographyTone.MODERN,
        surfaceFinish = SurfaceFinish.GLASS_SHEEN,
    )

    ThemeStyle.CINEMA_NOIR -> ThemeVisualSpec(
        cornerDp = 16,
        chipCornerDp = 20,
        borderWidthDp = 2,
        unfocusedBorderWidthDp = 1,
        focusScale = 1.07f,
        hardShadowOffsetDp = 0,
        glowAlpha = 0.36f,
        surfaceAlpha = 0.94f,
        backdropPattern = BackdropPattern.AURORA,
        typographyTone = TypographyTone.EDITORIAL_SERIF,
        surfaceFinish = SurfaceFinish.NEON_EDGE,
    )

    ThemeStyle.COMIC_DARK,
    ThemeStyle.COMIC_LIGHT -> ThemeVisualSpec(
        cornerDp = 10,
        chipCornerDp = 10,
        borderWidthDp = 3,
        unfocusedBorderWidthDp = 2,
        focusScale = 1.04f,
        hardShadowOffsetDp = 5,
        glowAlpha = 0f,
        surfaceAlpha = 1f,
        backdropPattern = BackdropPattern.HALFTONE,
        typographyTone = TypographyTone.BOLD_COMIC,
        surfaceFinish = SurfaceFinish.HARD_INK,
    )

    ThemeStyle.CYBER_NEON -> ThemeVisualSpec(
        cornerDp = 8,
        chipCornerDp = 8,
        borderWidthDp = 2,
        unfocusedBorderWidthDp = 1,
        focusScale = 1.06f,
        hardShadowOffsetDp = 0,
        glowAlpha = 0.52f,
        surfaceAlpha = 0.90f,
        backdropPattern = BackdropPattern.CYBER_GRID,
        typographyTone = TypographyTone.MONO_ARCADE,
        surfaceFinish = SurfaceFinish.NEON_EDGE,
        prefersMonospaceClock = true,
    )

    ThemeStyle.RETRO_ARCADE -> ThemeVisualSpec(
        cornerDp = 4,
        chipCornerDp = 4,
        borderWidthDp = 2,
        unfocusedBorderWidthDp = 1,
        focusScale = 1.04f,
        hardShadowOffsetDp = 4,
        glowAlpha = 0.25f,
        surfaceAlpha = 1f,
        backdropPattern = BackdropPattern.CYBER_GRID,
        typographyTone = TypographyTone.MONO_ARCADE,
        surfaceFinish = SurfaceFinish.HARD_INK,
        prefersMonospaceClock = true,
    )

    ThemeStyle.ANTARIKSA -> ThemeVisualSpec(
        cornerDp = 20,
        chipCornerDp = 24,
        borderWidthDp = 2,
        unfocusedBorderWidthDp = 1,
        focusScale = 1.06f,
        hardShadowOffsetDp = 0,
        glowAlpha = 0.44f,
        surfaceAlpha = 0.92f,
        backdropPattern = BackdropPattern.STARFIELD,
        typographyTone = TypographyTone.MODERN,
        surfaceFinish = SurfaceFinish.NEON_EDGE,
    )

    ThemeStyle.WARM_PARCHMENT -> ThemeVisualSpec(
        cornerDp = 18,
        chipCornerDp = 20,
        borderWidthDp = 2,
        unfocusedBorderWidthDp = 1,
        focusScale = 1.04f,
        hardShadowOffsetDp = 0,
        glowAlpha = 0.16f,
        surfaceAlpha = 0.96f,
        backdropPattern = BackdropPattern.AURORA,
        typographyTone = TypographyTone.EDITORIAL_SERIF,
        surfaceFinish = SurfaceFinish.SOLID,
    )

    ThemeStyle.SAWIT_ESTATE,
    ThemeStyle.SUNSET_LOUNGE,
    ThemeStyle.MINT_BREEZE,
    ThemeStyle.SUNSET_DAY -> ThemeVisualSpec(
        cornerDp = 20,
        chipCornerDp = 24,
        borderWidthDp = 2,
        unfocusedBorderWidthDp = 1,
        focusScale = 1.05f,
        hardShadowOffsetDp = 0,
        glowAlpha = 0.22f,
        surfaceAlpha = 0.94f,
        backdropPattern = BackdropPattern.AURORA,
        typographyTone = TypographyTone.MODERN,
        surfaceFinish = SurfaceFinish.SOLID,
    )
}

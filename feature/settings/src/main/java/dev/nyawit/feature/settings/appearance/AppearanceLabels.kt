package dev.nyawit.feature.settings.appearance

import dev.nyawit.domain.appearance.HomeLayout
import dev.nyawit.domain.appearance.SurfaceFinish
import dev.nyawit.domain.appearance.ThemeStyle
import dev.nyawit.domain.appearance.ThemeStyleCategory
import dev.nyawit.domain.appearance.TypographyTone
import dev.nyawit.feature.settings.R

fun ThemeStyle.labelResource(): Int = when (this) {
    ThemeStyle.DEFAULT_DARK -> R.string.style_default_dark
    ThemeStyle.DEFAULT_LIGHT -> R.string.style_default_light
    ThemeStyle.AMOLED_BLACK -> R.string.style_amole_black
    ThemeStyle.NORDIC_FROST -> R.string.style_nordic_frost
    ThemeStyle.NORDIC_SNOW -> R.string.style_nordic_snow
    ThemeStyle.GLASS_DARK -> R.string.style_glass_dark
    ThemeStyle.GLASS_LIGHT -> R.string.style_glass_light
    ThemeStyle.AQUA_LIQUID -> R.string.style_aqua_liquid
    ThemeStyle.CRYSTAL_PRISM -> R.string.style_crystal_prism
    ThemeStyle.CINEMA_NOIR -> R.string.style_cinema_noir
    ThemeStyle.COMIC_DARK -> R.string.style_comic_dark
    ThemeStyle.COMIC_LIGHT -> R.string.style_comic_light
    ThemeStyle.CYBER_NEON -> R.string.style_cyber_neon
    ThemeStyle.RETRO_ARCADE -> R.string.style_retro_arcade
    ThemeStyle.ANTARIKSA -> R.string.style_antariksa
    ThemeStyle.SAWIT_ESTATE -> R.string.style_sawit_estate
    ThemeStyle.SUNSET_LOUNGE -> R.string.style_sunset_lounge
    ThemeStyle.WARM_PARCHMENT -> R.string.style_warm_parchment
    ThemeStyle.MINT_BREEZE -> R.string.style_mint_breeze
    ThemeStyle.SUNSET_DAY -> R.string.style_sunset_day
}

fun ThemeStyleCategory.labelResource(): Int = when (this) {
    ThemeStyleCategory.DARK -> R.string.style_cat_dark
    ThemeStyleCategory.LIGHT -> R.string.style_cat_light
}

fun SurfaceFinish.labelResource(): Int = when (this) {
    SurfaceFinish.SOLID -> R.string.trait_finish_solid
    SurfaceFinish.GLASS_SHEEN -> R.string.trait_finish_glass
    SurfaceFinish.HARD_INK -> R.string.trait_finish_ink
    SurfaceFinish.NEON_EDGE -> R.string.trait_finish_neon
}

fun TypographyTone.labelResource(): Int = when (this) {
    TypographyTone.MODERN -> R.string.trait_type_modern
    TypographyTone.BOLD_COMIC -> R.string.trait_type_comic
    TypographyTone.MONO_ARCADE -> R.string.trait_type_mono
    TypographyTone.EDITORIAL_SERIF -> R.string.trait_type_serif
}

fun HomeLayout.labelResource(): Int = when (this) {
    HomeLayout.CAROUSEL -> R.string.appearance_layout_carousel
    HomeLayout.GRID -> R.string.appearance_layout_grid
    HomeLayout.SPOTLIGHT_GRID -> R.string.appearance_layout_spotlight_grid
}

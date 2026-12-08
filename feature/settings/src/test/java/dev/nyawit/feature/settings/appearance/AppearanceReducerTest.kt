package dev.nyawit.feature.settings.appearance

import dev.nyawit.domain.appearance.AppSortOrder
import dev.nyawit.domain.appearance.Appearance
import dev.nyawit.domain.appearance.ClockStyle
import dev.nyawit.domain.appearance.HomeLayout
import dev.nyawit.domain.appearance.ThemeStyle
import dev.nyawit.domain.appearance.TileStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppearanceReducerTest {

    @Test
    fun `a style is applied along with its built-in accent`() {
        val result = reduceAppearance(AppearanceState(), AppearanceIntent.StyleSelected(ThemeStyle.CYBER_NEON))

        assertEquals(ThemeStyle.CYBER_NEON, result.state.appearance.theme.style)
        assertEquals(ThemeStyle.CYBER_NEON.defaultAccent, result.state.appearance.theme.accent)
    }

    @Test
    fun `when auto theme is enabled picking light or dark updates schedule presets`() {
        val autoOn = reduceAppearance(AppearanceState(), AppearanceIntent.AutoThemeToggled).state
        assertTrue(autoOn.appearance.autoTheme.enabled)

        val withDay = reduceAppearance(autoOn, AppearanceIntent.StyleSelected(ThemeStyle.MINT_BREEZE)).state
        val withNight = reduceAppearance(withDay, AppearanceIntent.StyleSelected(ThemeStyle.CYBER_NEON)).state

        assertEquals(ThemeStyle.MINT_BREEZE, withNight.appearance.autoTheme.dayStyle)
        assertEquals(ThemeStyle.CYBER_NEON, withNight.appearance.autoTheme.nightStyle)
    }

    @Test
    fun `app names toggle`() {
        val shown = AppearanceState(Appearance.Default)
        assertTrue(shown.appearance.showAppNames)

        val result = reduceAppearance(shown, AppearanceIntent.AppNamesToggled)

        assertFalse(result.state.appearance.showAppNames)
    }

    @Test
    fun `a tile size is applied`() {
        val result = reduceAppearance(
            AppearanceState(),
            AppearanceIntent.TileSizeSelected(Appearance.LargeTile),
        )

        assertEquals(Appearance.LargeTile, result.state.appearance.tileSizeDp)
    }

    @Test
    fun `tile style, clock style, sort order, and home layout are applied`() {
        val withTile = reduceAppearance(AppearanceState(), AppearanceIntent.TileStyleSelected(TileStyle.MONOGRAM)).state
        val withClock = reduceAppearance(withTile, AppearanceIntent.ClockStyleSelected(ClockStyle.EDITORIAL)).state
        val withSort = reduceAppearance(withClock, AppearanceIntent.SortOrderSelected(AppSortOrder.RECENT)).state
        val withLayout = reduceAppearance(withSort, AppearanceIntent.HomeLayoutSelected(HomeLayout.SPOTLIGHT_GRID)).state

        assertEquals(TileStyle.MONOGRAM, withLayout.appearance.tileStyle)
        assertEquals(ClockStyle.EDITORIAL, withLayout.appearance.clockStyle)
        assertEquals(AppSortOrder.RECENT, withLayout.appearance.sortOrder)
        assertEquals(HomeLayout.SPOTLIGHT_GRID, withLayout.appearance.homeLayout)
    }

    @Test
    fun `icon pack selection updates and clears iconPackPackage`() {
        val selected = reduceAppearance(
            AppearanceState(),
            AppearanceIntent.IconPackSelected("com.example.iconpack"),
        ).state
        assertEquals("com.example.iconpack", selected.appearance.iconPackPackage)

        val cleared = reduceAppearance(
            selected,
            AppearanceIntent.IconPackSelected(null),
        ).state
        assertEquals(null, cleared.appearance.iconPackPackage)
    }
}

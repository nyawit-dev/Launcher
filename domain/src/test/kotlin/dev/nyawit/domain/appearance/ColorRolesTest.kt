package dev.nyawit.domain.appearance

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorRolesTest {

    @Test
    fun `every style draws its own palette`() {
        val palettes = ThemeStyle.entries.map { colorRoles(ThemeAppearance(style = it)) }

        assertEquals(ThemeStyle.entries.size, palettes.distinct().size)
    }

    @Test
    fun `every style belongs only to DARK or LIGHT category`() {
        val lightStyles = setOf(
            ThemeStyle.DEFAULT_LIGHT,
            ThemeStyle.NORDIC_SNOW,
            ThemeStyle.GLASS_LIGHT,
            ThemeStyle.CRYSTAL_PRISM,
            ThemeStyle.COMIC_LIGHT,
            ThemeStyle.WARM_PARCHMENT,
            ThemeStyle.MINT_BREEZE,
            ThemeStyle.SUNSET_DAY,
        )
        ThemeStyle.entries.forEach { style ->
            val appearance = ThemeAppearance(style = style)
            if (style in lightStyles) {
                assertFalse("Expected $style to be light", appearance.isDark)
                assertEquals(ThemeStyleCategory.LIGHT, style.category)
            } else {
                assertTrue("Expected $style to be dark", appearance.isDark)
                assertEquals(ThemeStyleCategory.DARK, style.category)
            }
        }
    }

    @Test
    fun `the style carries its own curated accent into primary role`() {
        val sawit = colorRoles(ThemeAppearance(style = ThemeStyle.SAWIT_ESTATE))
        val cyber = colorRoles(ThemeAppearance(style = ThemeStyle.CYBER_NEON))

        assertEquals(AccentColor.SAWIT.tone80, sawit.primary)
        assertEquals(AccentColor.CYAN.tone80, cyber.primary)
        assertEquals(AccentColor.SAWIT.vivid, sawit.homeAccent)
    }

    @Test
    fun `every style provides valid visual tokens`() {
        ThemeStyle.entries.forEach { style ->
            val spec = visualSpecOf(style)
            assertTrue(spec.cornerDp >= 4)
            assertTrue(spec.focusScale >= 1f)
            assertTrue(spec.surfaceAlpha in 0.5f..1f)
        }
    }
}

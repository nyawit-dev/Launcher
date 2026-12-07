package dev.nyawit.domain.appearance

import org.junit.Assert.assertEquals
import org.junit.Test

class AppearanceTest {

    @Test
    fun `auto theme switches between day and night styles by hour`() {
        val appearance = Appearance(
            theme = ThemeAppearance(ThemeStyle.ANTARIKSA),
            autoTheme = AutoThemeSchedule(
                enabled = true,
                dayStyle = ThemeStyle.DEFAULT_LIGHT,
                nightStyle = ThemeStyle.DEFAULT_DARK,
                dayStartHour = 6,
                nightStartHour = 18,
            ),
        )

        assertEquals(ThemeStyle.DEFAULT_LIGHT, appearance.effectiveTheme(hourOfDay = 6).style)
        assertEquals(ThemeStyle.DEFAULT_LIGHT, appearance.effectiveTheme(hourOfDay = 14).style)
        assertEquals(ThemeStyle.DEFAULT_DARK, appearance.effectiveTheme(hourOfDay = 18).style)
        assertEquals(ThemeStyle.DEFAULT_DARK, appearance.effectiveTheme(hourOfDay = 2).style)
    }

    @Test
    fun `when auto theme is disabled effectiveTheme returns the manual theme`() {
        val appearance = Appearance(
            theme = ThemeAppearance(ThemeStyle.CYBER_NEON),
            autoTheme = AutoThemeSchedule(enabled = false),
        )

        assertEquals(ThemeStyle.CYBER_NEON, appearance.effectiveTheme(hourOfDay = 12).style)
        assertEquals(ThemeStyle.CYBER_NEON, appearance.effectiveTheme(hourOfDay = 23).style)
    }
}

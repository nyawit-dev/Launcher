package dev.nyawit.core.ui

import dev.nyawit.core.ui.designsystem.styleBackdropResource
import dev.nyawit.core.ui.designsystem.styleComponentOf
import dev.nyawit.domain.appearance.ThemeStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeStyleComponentTest {

    @Test
    fun `every theme style uses its own distinct component implementation`() {
        val components = ThemeStyle.entries.map { styleComponentOf(it) }

        assertEquals(ThemeStyle.entries.size, components.distinct().size)
    }

    @Test
    fun `every theme style has a unique default background drawable resource`() {
        val drawables = ThemeStyle.entries.map { styleBackdropResource(it) }

        assertTrue(drawables.all { it != 0 })
        assertEquals(ThemeStyle.entries.size, drawables.distinct().size)
    }
}

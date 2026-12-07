package dev.nyawit.core.ui

import dev.nyawit.core.ui.designsystem.barSlot
import dev.nyawit.core.ui.designsystem.needsSlide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The FocusSlide rules: when the list slides, and where the focus bar stays while it does. */
class FocusSlideTest {

    @Test
    fun `moving to the last shown row slides when there is a row after it`() {
        assertTrue(needsSlide(selection = 3, firstIndex = 0, shown = 4, lastIndex = 10, delta = 1))
    }

    @Test
    fun `moving inside the window does not slide`() {
        assertFalse(needsSlide(selection = 2, firstIndex = 0, shown = 4, lastIndex = 10, delta = 1))
    }

    @Test
    fun `moving to the last row does not slide`() {
        assertFalse(needsSlide(selection = 10, firstIndex = 0, shown = 4, lastIndex = 10, delta = 1))
    }

    @Test
    fun `moving up from the first shown row slides when there is a row before it`() {
        assertTrue(needsSlide(selection = 4, firstIndex = 5, shown = 4, lastIndex = 10, delta = -1))
    }

    @Test
    fun `moving up inside the window does not slide`() {
        assertFalse(needsSlide(selection = 6, firstIndex = 5, shown = 4, lastIndex = 10, delta = -1))
    }

    @Test
    fun `sliding down keeps the bar on the window's last slot`() {
        // The selected row moved to 4, and the window slides from 0 to 1: it lands on slot 3.
        assertEquals(3, barSlot(selection = 4, firstIndex = 0, slideDirection = 1, shown = 4, maxFirst = 6))
    }

    @Test
    fun `sliding up keeps the bar on the window's first slot`() {
        assertEquals(0, barSlot(selection = 4, firstIndex = 5, slideDirection = -1, shown = 4, maxFirst = 6))
    }

    @Test
    fun `at rest the bar is on the selected row's slot`() {
        assertEquals(2, barSlot(selection = 4, firstIndex = 2, slideDirection = 0, shown = 4, maxFirst = 6))
    }
}

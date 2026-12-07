package dev.nyawit.core.ui.designsystem

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RowFitTest {

    @Test
    fun `nothing to fit while every row fits`() {
        assertNull(fitRows(room = 400, content = 300, row = 60, gap = 10))
    }

    @Test
    fun `the rows stretch to fill the room whole`() {
        val fit = fitRows(room = 300, content = 1000, row = 60, gap = 10)!!

        assertEquals(4, fit.shown)
        assertEquals(7, fit.extra)
        assertEquals(298, fit.window)
    }

    @Test
    fun `the rows keep their height when they fill it exactly`() {
        val fit = fitRows(room = 200, content = 1000, row = 60, gap = 10)!!

        assertEquals(3, fit.shown)
        assertEquals(0, fit.extra)
        assertEquals(200, fit.window)
    }

    @Test
    fun `one more row is squeezed in when that changes them less`() {
        val fit = fitRows(room = 190, content = 1000, row = 60, gap = 10)!!

        assertEquals(3, fit.shown)
        assertEquals(-4, fit.extra)
        // The room left over by whole pixels stays below the window.
        assertEquals(188, fit.window)
    }

    @Test
    fun `two rows show even when there is no room for them`() {
        val fit = fitRows(room = 50, content = 1000, row = 60, gap = 10)!!

        assertEquals(TWO_ROWS, fit.shown)
        assertEquals(50, fit.window)
    }
}

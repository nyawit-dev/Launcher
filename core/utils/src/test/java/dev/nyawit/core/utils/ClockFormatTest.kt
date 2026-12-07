package dev.nyawit.core.utils

import dev.nyawit.domain.clock.ClockReading
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class ClockFormatTest {

    private val epoch = ClockReading(epochMillis = 0L, timeZone = "UTC", uses24Hour = true)

    @Test
    fun `24-hour time and the date`() {
        assertEquals(
            ClockText("00:00", "Thursday, 1 January"),
            epoch.text(Locale.ENGLISH),
        )
    }

    @Test
    fun `12-hour time`() {
        assertEquals("12:00", epoch.copy(uses24Hour = false).text(Locale.ENGLISH).time)
    }
}

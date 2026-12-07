package dev.nyawit.core.utils

import dev.nyawit.domain.clock.ClockReading
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** The clock's reading ready to show: the time, then the date. */
data class ClockText(
    val time: String,
    val date: String,
)

/**
 * Formats [ClockReading] the user's way: their 12- or 24-hour choice, their time zone, and the
 * month and day names of [locale].
 */
fun ClockReading.text(locale: Locale = Locale.getDefault()): ClockText {
    val zone = TimeZone.getTimeZone(timeZone)
    val moment = Date(epochMillis)

    fun format(pattern: String): String =
        SimpleDateFormat(pattern, locale).apply { timeZone = zone }.format(moment)

    return ClockText(
        time = format(if (uses24Hour) "HH:mm" else "h:mm"),
        date = format("EEEE, d MMMM"),
    )
}

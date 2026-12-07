package dev.nyawit.domain.clock

import kotlinx.coroutines.flow.Flow

/**
 * Port: the device's clock, implemented on Android's system time, hour format setting and time
 * broadcasts.
 *
 * [observe] emits the reading now and again whenever it shows something else: a new minute, or
 * the user set the time, the time zone or the hour format. Collect it only while the reading is
 * shown: the adapter watches the device only while it has a collector.
 */
interface Clock {

    fun read(): ClockReading

    fun observe(): Flow<ClockReading>
}

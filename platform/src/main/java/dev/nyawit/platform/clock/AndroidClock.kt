package dev.nyawit.platform.clock

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.text.format.DateFormat
import androidx.core.content.ContextCompat
import dev.nyawit.domain.clock.Clock
import dev.nyawit.domain.clock.ClockReading
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import java.util.TimeZone

/**
 * [Clock] on Android's system time, the hour format setting and the time broadcasts. The
 * receiver is registered only while the reading is observed, so a hidden home screen costs
 * nothing.
 */
class AndroidClock(context: Context) : Clock {

    private val appContext = context.applicationContext

    // Android updates the default time zone of every process before it sends TIMEZONE_CHANGED.
    override fun read(): ClockReading = ClockReading(
        epochMillis = System.currentTimeMillis(),
        timeZone = TimeZone.getDefault().id,
        uses24Hour = DateFormat.is24HourFormat(appContext),
    )

    override fun observe(): Flow<ClockReading> = callbackFlow {
        trySend(read())

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                trySend(read())
            }
        }

        // TIME_TICK comes at every new minute, and only to receivers registered in code.
        // TIME_SET also comes when the user switches between 12- and 24-hour time.
        val changes = IntentFilter(Intent.ACTION_TIME_TICK).apply {
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_DATE_CHANGED)
        }
        ContextCompat.registerReceiver(appContext, receiver, changes, ContextCompat.RECEIVER_NOT_EXPORTED)

        awaitClose { appContext.unregisterReceiver(receiver) }
    }.conflate()
}

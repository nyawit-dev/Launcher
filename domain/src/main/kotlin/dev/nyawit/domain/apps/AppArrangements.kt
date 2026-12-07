package dev.nyawit.domain.apps

import kotlinx.coroutines.flow.Flow

/**
 * Port: the user's order for the home screen's apps, by [InstalledApp.key], kept on the device.
 * An app the order doesn't name shows after the ones it does.
 */
interface AppArrangements {

    fun observe(): Flow<List<String>>

    fun write(order: List<String>)
}

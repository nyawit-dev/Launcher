package dev.nyawit.domain.apps

import kotlinx.coroutines.flow.Flow

/**
 * Port: the apps installed on the device.
 *
 * [observe] emits the apps now and again after any app was installed, updated, removed, enabled
 * or disabled: collect it only while a screen shows them, so a hidden screen costs nothing.
 */
interface InstalledApps {

    fun observe(): Flow<List<InstalledApp>>
}

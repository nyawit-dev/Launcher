package dev.nyawit.domain.appearance

import kotlinx.coroutines.flow.Flow

/**
 * Port: the user's appearance settings, stored on the device.
 *
 * [observe] emits the stored appearance now and again whenever it changes, also when another
 * screen changed it, so every screen showing it updates at once.
 */
interface AppearanceSettings {

    fun observe(): Flow<Appearance>

    fun write(appearance: Appearance)
}

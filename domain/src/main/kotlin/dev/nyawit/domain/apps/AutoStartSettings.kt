package dev.nyawit.domain.apps

import kotlinx.coroutines.flow.Flow

/**
 * Port: the app to open once after the device boots, if the user chose one, by its package name.
 */
interface AutoStartSettings {

    fun observe(): Flow<String?>

    fun write(packageName: String?)
}

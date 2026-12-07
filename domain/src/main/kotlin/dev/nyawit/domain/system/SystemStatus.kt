package dev.nyawit.domain.system

import kotlinx.coroutines.flow.Flow

/** High-level network connection kind shown in the TV launcher status bar. */
enum class NetworkType {
    NONE,
    WIFI,
    ETHERNET,
    OTHER,
}

/** Device connectivity & TV input status displayed on the home screen. */
data class SystemStatus(
    val networkType: NetworkType = NetworkType.NONE,
    val bluetoothEnabled: Boolean = false,
    val hasTvInputs: Boolean = false,
)

/** Port: observes connectivity, Bluetooth power state, and TV input availability. */
interface SystemStatusMonitor {

    fun observe(): Flow<SystemStatus>

    fun refresh()
}

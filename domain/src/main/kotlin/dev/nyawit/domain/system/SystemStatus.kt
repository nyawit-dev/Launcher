package dev.nyawit.domain.system

import kotlinx.coroutines.flow.Flow

/** High-level network connection kind shown in the TV launcher status bar. */
enum class NetworkType {
    NONE,
    WIFI,
    ETHERNET,
    OTHER,
}

/** Device connectivity, TV input, and storage/memory status displayed on the home screen. */
data class SystemStatus(
    val networkType: NetworkType = NetworkType.NONE,
    val bluetoothEnabled: Boolean = false,
    val hasTvInputs: Boolean = false,
    val storageFreeBytes: Long = 0L,
    val storageTotalBytes: Long = 0L,
    val ramAvailableBytes: Long = 0L,
    val ramTotalBytes: Long = 0L,
)

/** Port: observes connectivity, Bluetooth power state, and TV input availability. */
interface SystemStatusMonitor {

    fun observe(): Flow<SystemStatus>

    fun refresh()
}

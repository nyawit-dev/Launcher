package dev.nyawit.platform.system

import android.app.ActivityManager
import android.bluetooth.BluetoothAdapter
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.tv.TvInputManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import androidx.core.content.ContextCompat
import dev.nyawit.domain.system.NetworkType
import dev.nyawit.domain.system.SystemStatus
import dev.nyawit.domain.system.SystemStatusMonitor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/**
 * Observes active network transport (`Wi-Fi`, `Ethernet`, or offline), system Bluetooth state
 * (via [Settings.Global.BLUETOOTH_ON] + [BluetoothAdapter.ACTION_STATE_CHANGED], requiring zero
 * runtime permissions), and whether hardware TV inputs exist.
 */
class AndroidSystemStatusMonitor(context: Context) : SystemStatusMonitor {

    private val appContext = context.applicationContext
    private val connectivity = appContext.getSystemService(ConnectivityManager::class.java)
    private val refreshTrigger = MutableStateFlow(0L)

    override fun observe(): Flow<SystemStatus> = callbackFlow {
        fun emitSnapshot() {
            // Connectivity/TV-input reads are binder calls; callbacks arrive on main/binder
            // threads, so snapshot on IO instead of blocking the frame that triggered them.
            launch(Dispatchers.IO) { trySend(readSnapshot()) }
        }

        val networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) = emitSnapshot()
            override fun onLost(network: Network) = emitSnapshot()
            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) = emitSnapshot()
        }

        val registeredNetwork = runCatching {
            connectivity?.registerDefaultNetworkCallback(networkCallback)
            true
        }.getOrDefault(false)

        val btReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                emitSnapshot()
            }
        }
        val btFilter = IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED)
        val registeredBt = runCatching {
            ContextCompat.registerReceiver(appContext, btReceiver, btFilter, ContextCompat.RECEIVER_NOT_EXPORTED)
            true
        }.getOrDefault(false)

        val refreshJob = launch {
            refreshTrigger.collect { emitSnapshot() }
        }

        emitSnapshot()

        awaitClose {
            refreshJob.cancel()
            if (registeredNetwork) runCatching { connectivity?.unregisterNetworkCallback(networkCallback) }
            if (registeredBt) runCatching { appContext.unregisterReceiver(btReceiver) }
        }
    }.conflate().distinctUntilChanged()

    override fun refresh() {
        refreshTrigger.value = refreshTrigger.value + 1L
    }

    private fun readSnapshot(): SystemStatus {
        val networkType = readNetworkType()
        val bluetoothEnabled = runCatching {
            Settings.Global.getInt(appContext.contentResolver, Settings.Global.BLUETOOTH_ON, 0) != 0
        }.getOrDefault(false)
        val hasTvInputs = runCatching {
            appContext.getSystemService(TvInputManager::class.java)?.tvInputList?.isNotEmpty() == true
        }.getOrDefault(false)
        val (storageFreeBytes, storageTotalBytes) = runCatching {
            val stat = StatFs(Environment.getDataDirectory().path)
            stat.availableBytes to stat.totalBytes
        }.getOrDefault(0L to 0L)
        val (ramAvailableBytes, ramTotalBytes) = runCatching {
            val activityManager = appContext.getSystemService(ActivityManager::class.java)
            if (activityManager != null) {
                val memoryInfo = ActivityManager.MemoryInfo()
                activityManager.getMemoryInfo(memoryInfo)
                memoryInfo.availMem to memoryInfo.totalMem
            } else {
                0L to 0L
            }
        }.getOrDefault(0L to 0L)

        return SystemStatus(
            networkType = networkType,
            bluetoothEnabled = bluetoothEnabled,
            hasTvInputs = hasTvInputs,
            storageFreeBytes = storageFreeBytes,
            storageTotalBytes = storageTotalBytes,
            ramAvailableBytes = ramAvailableBytes,
            ramTotalBytes = ramTotalBytes,
        )
    }

    private fun readNetworkType(): NetworkType = runCatching {
        val cm = connectivity ?: return@runCatching NetworkType.NONE
        val active = cm.activeNetwork ?: return@runCatching NetworkType.NONE
        val caps = cm.getNetworkCapabilities(active) ?: return@runCatching NetworkType.NONE
        if (!caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
            return@runCatching NetworkType.NONE
        }
        when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> NetworkType.ETHERNET
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkType.WIFI
            else -> NetworkType.OTHER
        }
    }.getOrDefault(NetworkType.NONE)
}

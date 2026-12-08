package dev.nyawit.domain.companion

import kotlinx.coroutines.flow.Flow

/** Runtime state of the local Wi-Fi Web Companion HTTP server. */
data class WebCompanionStatus(
    val running: Boolean = false,
    val url: String? = null,
    val port: Int = 8080,
    val error: String? = null,
)

/** Port: controls the local HTTP server for managing the TV launcher from a browser. */
interface WebCompanionServer {
    fun observe(): Flow<WebCompanionStatus>
    fun start()
    fun stop()
}

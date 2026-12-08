package dev.nyawit.domain.media

import kotlinx.coroutines.flow.Flow

/** Active media playback metadata shown on the Home Now Playing card. */
data class NowPlayingInfo(
    val title: String,
    val artist: String,
    val packageName: String,
    val isPlaying: Boolean,
)

/** Port: observes active MediaSession playback and sends transport controls. */
interface NowPlayingMonitor {
    fun observe(): Flow<NowPlayingInfo?>
    fun isAccessGranted(): Boolean
    fun openAccessSettings()
    fun playPause()
    fun next()
    fun previous()
}

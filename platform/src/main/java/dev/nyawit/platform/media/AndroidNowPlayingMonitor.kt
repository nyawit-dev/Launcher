package dev.nyawit.platform.media

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.database.ContentObserver
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import dev.nyawit.domain.media.NowPlayingInfo
import dev.nyawit.domain.media.NowPlayingMonitor
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * [NowPlayingMonitor] backed by Android's [MediaSessionManager] and [LauncherNotificationListener].
 */
class AndroidNowPlayingMonitor(context: Context) : NowPlayingMonitor {

    private val appContext = context.applicationContext
    private val mediaSessionManager = appContext.getSystemService(MediaSessionManager::class.java)
    private val listenerComponent = ComponentName(appContext, LauncherNotificationListener::class.java)
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun observe(): Flow<NowPlayingInfo?> = callbackFlow {
        val lock = Any()
        var sessionsListener: MediaSessionManager.OnActiveSessionsChangedListener? = null
        val controllerCallbacks = mutableListOf<Pair<MediaController, MediaController.Callback>>()

        fun unregisterControllersLocked() {
            controllerCallbacks.forEach { (controller, callback) ->
                runCatching { controller.unregisterCallback(callback) }
            }
            controllerCallbacks.clear()
        }

        fun updateControllers(controllers: List<MediaController>?) {
            synchronized(lock) {
                unregisterControllersLocked()
                val current = controllers.orEmpty()
                current.forEach { controller ->
                    val callback = object : MediaController.Callback() {
                        override fun onMetadataChanged(metadata: MediaMetadata?) {
                            trySend(extractNowPlaying(current))
                        }

                        override fun onPlaybackStateChanged(state: PlaybackState?) {
                            trySend(extractNowPlaying(current))
                        }

                        override fun onSessionDestroyed() {
                            val refreshed = runCatching {
                                mediaSessionManager?.getActiveSessions(listenerComponent)
                            }.getOrNull()
                            updateControllers(refreshed)
                        }
                    }
                    runCatching {
                        controller.registerCallback(callback, mainHandler)
                        controllerCallbacks += controller to callback
                    }
                }
                trySend(extractNowPlaying(current))
            }
        }

        fun detachSessionsListener() {
            synchronized(lock) {
                unregisterControllersLocked()
                sessionsListener?.let { listener ->
                    runCatching { mediaSessionManager?.removeOnActiveSessionsChangedListener(listener) }
                }
                sessionsListener = null
            }
        }

        fun syncListenerRegistration() {
            val manager = mediaSessionManager
            if (manager == null || !isAccessGranted()) {
                detachSessionsListener()
                trySend(null)
                return
            }

            synchronized(lock) {
                if (sessionsListener == null) {
                    val listener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
                        updateControllers(controllers)
                    }
                    val attached = runCatching {
                        manager.addOnActiveSessionsChangedListener(listener, listenerComponent, mainHandler)
                        true
                    }.getOrDefault(false)
                    if (!attached) {
                        trySend(null)
                        return
                    }
                    sessionsListener = listener
                }
            }

            val active = runCatching { manager.getActiveSessions(listenerComponent) }.getOrNull()
            updateControllers(active)
        }

        val settingsObserver = object : ContentObserver(mainHandler) {
            override fun onChange(selfChange: Boolean) {
                syncListenerRegistration()
            }
        }
        val observerRegistered = runCatching {
            val uri = Settings.Secure.getUriFor(ENABLED_NOTIFICATION_LISTENERS)
            if (uri != null) {
                appContext.contentResolver.registerContentObserver(uri, false, settingsObserver)
                true
            } else {
                false
            }
        }.getOrDefault(false)

        syncListenerRegistration()

        awaitClose {
            if (observerRegistered) {
                runCatching { appContext.contentResolver.unregisterContentObserver(settingsObserver) }
            }
            detachSessionsListener()
        }
    }.distinctUntilChanged()

    override fun isAccessGranted(): Boolean = runCatching {
        val enabled = Settings.Secure.getString(
            appContext.contentResolver,
            ENABLED_NOTIFICATION_LISTENERS,
        ) ?: return@runCatching false
        val flat = listenerComponent.flattenToString()
        val shortFlat = listenerComponent.flattenToShortString()
        enabled.contains(flat) ||
            enabled.contains(shortFlat) ||
            enabled.split(':').any { entry ->
                ComponentName.unflattenFromString(entry)?.packageName == appContext.packageName
            }
    }.getOrDefault(false)

    override fun openAccessSettings() {
        runCatching {
            val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            appContext.startActivity(intent)
        }
    }

    override fun playPause() {
        withTopController { controller ->
            if (controller.playbackState?.state == PlaybackState.STATE_PLAYING) {
                controller.transportControls.pause()
            } else {
                controller.transportControls.play()
            }
        }
    }

    override fun next() {
        withTopController { it.transportControls.skipToNext() }
    }

    override fun previous() {
        withTopController { it.transportControls.skipToPrevious() }
    }

    private inline fun withTopController(action: (MediaController) -> Unit) {
        if (!isAccessGranted()) return
        runCatching {
            val controllers = mediaSessionManager?.getActiveSessions(listenerComponent).orEmpty()
            selectController(controllers)?.let(action)
        }
    }

    private fun extractNowPlaying(controllers: List<MediaController>): NowPlayingInfo? {
        val controller = selectController(controllers) ?: return null
        val metadata = controller.metadata ?: return null
        val title = metadata.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?.takeIf { it.isNotBlank() }
            ?: metadata.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
                ?.takeIf { it.isNotBlank() }
            ?: return null
        val artist = metadata.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?.takeIf { it.isNotBlank() }
            ?: metadata.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
                ?.takeIf { it.isNotBlank() }
            ?: metadata.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE)
                ?.takeIf { it.isNotBlank() }
            ?: ""
        val isPlaying = controller.playbackState?.state == PlaybackState.STATE_PLAYING
        return NowPlayingInfo(
            title = title,
            artist = artist,
            packageName = controller.packageName.orEmpty(),
            isPlaying = isPlaying,
        )
    }

    private fun selectController(controllers: List<MediaController>): MediaController? {
        if (controllers.isEmpty()) return null
        return controllers.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING && hasTitle(it)
        } ?: controllers.firstOrNull { hasTitle(it) } ?: controllers.firstOrNull()
    }

    private fun hasTitle(controller: MediaController): Boolean {
        val metadata = controller.metadata ?: return false
        return !metadata.getString(MediaMetadata.METADATA_KEY_TITLE).isNullOrBlank() ||
            !metadata.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE).isNullOrBlank()
    }

    private companion object {
        const val ENABLED_NOTIFICATION_LISTENERS = "enabled_notification_listeners"
    }
}

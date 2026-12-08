package dev.nyawit.platform.media

import android.service.notification.NotificationListenerService

/**
 * Empty [NotificationListenerService] declared in the manifest so Android allows
 * [android.media.session.MediaSessionManager] to inspect active media playback sessions.
 */
class LauncherNotificationListener : NotificationListenerService()

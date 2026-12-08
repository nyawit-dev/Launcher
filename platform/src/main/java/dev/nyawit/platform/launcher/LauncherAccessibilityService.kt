package dev.nyawit.platform.launcher

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import dev.nyawit.domain.launcher.isStockTvLauncherPackage

/**
 * Accessibility service that detects when the stock TV launcher opens so the Home button can
 * redirect back to Nyawit Launcher without ADB.
 */
class LauncherAccessibilityService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var lastRedirectElapsedMs: Long = 0L
    private var currentForegroundPackage: String? = null
    private var pendingRetryRunnable: Runnable? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        AndroidDefaultLauncherController.notifyServiceStateChanged()
    }

    override fun onDestroy() {
        cancelPendingRetry()
        AndroidDefaultLauncherController.notifyServiceStateChanged()
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val eventPackage = event.packageName?.toString()?.takeIf { it.isNotBlank() } ?: return
        currentForegroundPackage = eventPackage

        if (eventPackage == packageName) {
            cancelPendingRetry()
            return
        }

        val prefs = getSharedPreferences(AndroidDefaultLauncherController.PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(AndroidDefaultLauncherController.KEY_OVERRIDE_HOME_ENABLED, true)) {
            cancelPendingRetry()
            return
        }

        val homePackage = resolveCurrentHomePackage(this)
        if (!shouldRedirectPackage(
                eventPackage = eventPackage,
                ownPackage = packageName,
                systemHomePackage = homePackage,
                className = event.className,
            )
        ) {
            cancelPendingRetry()
            return
        }

        val now = SystemClock.elapsedRealtime()
        if (now - lastRedirectElapsedMs < REDIRECT_DEBOUNCE_MS) return
        lastRedirectElapsedMs = now

        launchHomeActivity()
        schedulePostCooldownRetry(targetStockPackage = eventPackage)
    }

    private fun launchHomeActivity() {
        val launchIntent = packageManager.getLeanbackLaunchIntentForPackage(packageName)
            ?: packageManager.getLaunchIntentForPackage(packageName)
            ?: return
        launchIntent.addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED or
                Intent.FLAG_ACTIVITY_SINGLE_TOP,
        )
        runCatching { startActivity(launchIntent) }
    }

    /**
     * Android's ActivityTaskManager enforces a 5-second app-switch cooldown after pressing the
     * system Home key (`STOP_APP_SWITCHES`). Retry once that window expires, only if the user is
     * still sitting on the stock launcher.
     */
    private fun schedulePostCooldownRetry(targetStockPackage: String) {
        cancelPendingRetry()
        val runnable = Runnable {
            if (currentForegroundPackage != targetStockPackage) return@Runnable
            val prefs = getSharedPreferences(AndroidDefaultLauncherController.PREFS_NAME, Context.MODE_PRIVATE)
            if (!prefs.getBoolean(AndroidDefaultLauncherController.KEY_OVERRIDE_HOME_ENABLED, true)) return@Runnable
            launchHomeActivity()
        }
        pendingRetryRunnable = runnable
        handler.postDelayed(runnable, APP_SWITCH_COOLDOWN_RETRY_MS)
    }

    private fun cancelPendingRetry() {
        pendingRetryRunnable?.let { handler.removeCallbacks(it) }
        pendingRetryRunnable = null
    }

    override fun onInterrupt() = Unit

    private companion object {
        const val REDIRECT_DEBOUNCE_MS = 400L
        const val APP_SWITCH_COOLDOWN_RETRY_MS = 5_200L
    }
}

private val IGNORED_PACKAGES = setOf(
    "com.android.tv.settings",
    "com.android.settings",
)

internal fun shouldRedirectPackage(
    eventPackage: String?,
    ownPackage: String,
    systemHomePackage: String?,
    className: CharSequence?,
): Boolean {
    if (eventPackage.isNullOrBlank()) return false
    if (eventPackage == ownPackage || eventPackage in IGNORED_PACKAGES) return false
    if (isSystemDialogClassName(className)) return false
    return isStockTvLauncherPackage(eventPackage) || eventPackage == systemHomePackage
}

internal fun isSystemDialogClassName(className: CharSequence?): Boolean {
    val name = className?.toString()?.lowercase() ?: return false
    return "chooser" in name ||
        "resolver" in name ||
        "permission" in name
}

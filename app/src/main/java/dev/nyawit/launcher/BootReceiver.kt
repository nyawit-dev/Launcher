package dev.nyawit.launcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dev.nyawit.platform.apps.PreferencesAutoStart

/**
 * Opens the app chosen in the auto start settings once the device finishes booting, if any.
 * A TV that starts straight into what the user watches doesn't need to be navigated first.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != QUICKBOOT_POWERON) return

        val packageName = context.getSharedPreferences(PreferencesAutoStart.FILE, Context.MODE_PRIVATE)
            .getString(PreferencesAutoStart.KEY_PACKAGE, null) ?: return

        val launch = context.packageManager.getLeanbackLaunchIntentForPackage(packageName)
            ?: context.packageManager.getLaunchIntentForPackage(packageName)
            ?: return

        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(launch) }
    }

    private companion object {
        const val QUICKBOOT_POWERON = "android.intent.action.QUICKBOOT_POWERON"
    }
}

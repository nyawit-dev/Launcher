package dev.nyawit.platform.update

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Receives the PackageInstaller session result for an in-app update. The system installer
 * has already shown its confirmation (or failure) UI by the time this fires, and a
 * successful install replaces this process — so there is nothing left to do here.
 */
class UpdateInstallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) = Unit
}

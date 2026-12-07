package dev.nyawit.platform.update

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.util.Log
import java.io.File

/**
 * Receives the PackageInstaller session result for an in-app update and records it (logcat
 * plus a line in cache/update-install-result.txt) so a refused/aborted install is diagnosable
 * instead of silent. The system installer has already shown its confirmation (or failure)
 * UI by the time this fires, and a successful install replaces this process.
 */
class UpdateInstallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        val status = intent?.getIntExtra(
            PackageInstaller.EXTRA_STATUS,
            PackageInstaller.STATUS_FAILURE_ABORTED,
        ) ?: PackageInstaller.STATUS_FAILURE_ABORTED
        val message = intent?.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE).orEmpty()
        val line = "status=$status message=$message at=${System.currentTimeMillis()}"
        Log.i(TAG, line)
        runCatching {
            val cache = context?.cacheDir ?: return@runCatching
            File(cache, "update-install-result.txt").appendText("$line\n")
        }
        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            // The session needs the user to confirm in the system installer UI, which
            // arrives inside this broadcast — launch it, or the install silently stalls.
            val confirmation = intent?.getParcelableExtra(
                // PackageInstaller.EXTRA_INTENT (not in this project's compile SDK stubs).
                "android.content.pm.extra.INTENT",
                Intent::class.java,
            )
            confirmIntent(confirmation, context)
        }
    }

    private fun confirmIntent(confirmation: Intent?, context: Context?) {
        if (confirmation == null || context == null) return
        runCatching {
            confirmation.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(confirmation)
        }
    }

    private companion object {
        const val TAG = "UpdateInstall"
    }
}

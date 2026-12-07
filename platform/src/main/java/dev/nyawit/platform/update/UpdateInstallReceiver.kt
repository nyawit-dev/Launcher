package dev.nyawit.platform.update

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentSender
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
        val extrasDesc = intent?.extras?.let { bundle ->
            bundle.keySet().joinToString(",") { key ->
                "$key=${bundle.get(key)?.javaClass?.simpleName}"
            }
        }.orEmpty()
        val line = "status=$status message=$message extras=[$extrasDesc] at=${System.currentTimeMillis()}"
        Log.i(TAG, line)
        runCatching {
            val cache = context?.cacheDir ?: return@runCatching
            File(cache, "update-install-result.txt").appendText("$line\n")
        }
        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            // The session needs the user to confirm in the system installer UI, which
            // arrives inside this broadcast — launch it, or the install silently stalls.
            // ROMs differ on whether the extra is an Intent or an IntentSender.
            val extras = intent?.extras
            when (val confirmation = extras?.get(EXTRA_INTENT_KEY)) {
                is Intent -> confirmIntent(confirmation, context)
                is IntentSender -> confirmSender(confirmation, context)
                else -> Log.i(
                    TAG,
                    "pending action without launchable confirmation extra: " +
                        "${confirmation?.javaClass?.name}",
                )
            }
        }
    }

    private fun confirmIntent(confirmation: Intent, context: Context?) {
        if (context == null) return
        runCatching {
            confirmation.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            Log.i(TAG, "launching confirmation ${confirmation.component}")
            context.startActivity(confirmation)
        }.onFailure { Log.e(TAG, "confirmation launch failed", it) }
    }

    private fun confirmSender(sender: IntentSender, context: Context?) {
        if (context == null) return
        runCatching {
            Log.i(TAG, "sending confirmation intent sender")
            sender.sendIntent(context, 0, null, null, null)
        }.onFailure { Log.e(TAG, "confirmation sender failed", it) }
    }

    private companion object {
        const val TAG = "UpdateInstall"

        // The confirmation intent extra key as delivered by PackageInstallerService
        // (verified from the result broadcast extras on the target box).
        const val EXTRA_INTENT_KEY = "android.intent.extra.INTENT"
    }
}

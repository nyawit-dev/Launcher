package dev.nyawit.launcher

import android.content.Intent
import android.media.tv.TvContract
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.nyawit.core.ui.designsystem.NyawitTheme
import dev.nyawit.domain.appearance.Appearance
import dev.nyawit.domain.apps.InstalledApp
import dev.nyawit.domain.shortcuts.ShortcutKind
import dev.nyawit.domain.shortcuts.ShortcutTile

/**
 * The device's home screen, and the one activity of the launcher: it hosts Compose, keeps the
 * process's graph, and handles platform actions (apps, uninstall, network/BT/system settings, TV input).
 */
class MainActivity : ComponentActivity() {

    private val graph by lazy { (application as LauncherApplication).graph }

    private val versionName: String by lazy {
        runCatching { packageManager.getPackageInfo(packageName, 0).versionName }.getOrNull().orEmpty()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // A home screen must not close on Back: there is nothing under it. Screens above it
        // handle Back themselves.
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() = Unit
            },
        )

        setContent {
            val appearance by graph.appearanceSettings.observe()
                .collectAsStateWithLifecycle(initialValue = Appearance.Default)
            val clock by graph.clock.observe()
                .collectAsStateWithLifecycle(initialValue = graph.clock.read())
            val activeTheme = appearance.effectiveThemeAt(clock.epochMillis, clock.timeZone)

            NyawitTheme(appearance = activeTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    LauncherNav(
                        graph = graph,
                        versionName = versionName,
                        onOpenApp = ::openApp,
                        onOpenAppInfo = ::openAppInfo,
                        onUninstallApp = ::uninstallApp,
                        onOpenNetworkSettings = ::openNetworkSettings,
                        onOpenBluetoothSettings = ::openBluetoothSettings,
                        onOpenSystemSettings = ::openSystemSettings,
                        onOpenTvInputs = ::openTvInputs,
                    )
                }
            }
        }
    }

    private fun openApp(app: InstalledApp) {
        runCatching {
            graph.appCustomizations.recordLaunch(app.key, graph.clock.read().epochMillis)
        }
        val shortcut = app.shortcut
        if (shortcut != null) {
            openShortcut(shortcut)
            return
        }
        val intent = Intent()
            .setClassName(app.packageName, app.activityName)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { startActivity(intent) }
    }

    private fun openShortcut(shortcut: ShortcutTile) {
        val target = shortcut.target.trim()
        when (shortcut.kind) {
            ShortcutKind.URL -> {
                val url = if ("://" in target) target else "https://$target"
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching { startActivity(intent) }
            }

            ShortcutKind.DEEP_LINK -> {
                val intent = runCatching {
                    Intent.parseUri(target, Intent.URI_INTENT_SCHEME)
                }.getOrElse {
                    Intent(Intent.ACTION_VIEW, Uri.parse(target))
                }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching { startActivity(intent) }
            }

            ShortcutKind.TV_INPUT -> {
                val candidates = buildList {
                    if (target.isNotBlank()) {
                        runCatching {
                            TvContract.buildChannelUriForPassthroughInput(target)
                        }.getOrNull()?.let { uri ->
                            add(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        }
                        add(
                            Intent(Intent.ACTION_VIEW, Uri.parse(target))
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                        )
                    }
                    add(
                        Intent(Intent.ACTION_VIEW, TvContract.Channels.CONTENT_URI)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                }
                launchFirstAvailable(*candidates.toTypedArray())
            }
        }
    }

    private fun openAppInfo(packageName: String) {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", packageName, null),
        )
        runCatching { startActivity(intent) }
    }

    private fun uninstallApp(packageName: String) {
        val intent = Intent(
            Intent.ACTION_DELETE,
            Uri.fromParts("package", packageName, null),
        )
        runCatching { startActivity(intent) }.onFailure { openAppInfo(packageName) }
    }

    private fun openNetworkSettings() {
        launchFirstAvailable(
            Intent(Settings.ACTION_WIFI_SETTINGS),
            Intent(Settings.ACTION_WIRELESS_SETTINGS),
            Intent(Settings.ACTION_SETTINGS),
        )
    }

    private fun openBluetoothSettings() {
        launchFirstAvailable(
            Intent(Settings.ACTION_BLUETOOTH_SETTINGS),
            Intent(Settings.ACTION_SETTINGS),
        )
    }

    private fun openSystemSettings() {
        launchFirstAvailable(Intent(Settings.ACTION_SETTINGS))
    }

    private fun openTvInputs() {
        launchFirstAvailable(
            Intent(Intent.ACTION_VIEW, TvContract.Channels.CONTENT_URI),
            Intent(Settings.ACTION_SETTINGS),
        )
    }

    private fun launchFirstAvailable(vararg candidates: Intent) {
        for (candidate in candidates) {
            if (runCatching { startActivity(candidate) }.isSuccess) return
        }
    }
}

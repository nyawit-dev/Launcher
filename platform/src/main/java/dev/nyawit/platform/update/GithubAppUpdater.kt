package dev.nyawit.platform.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import dev.nyawit.domain.update.AppUpdateInfo
import dev.nyawit.domain.update.AppUpdater
import dev.nyawit.domain.update.InstallOutcome
import dev.nyawit.domain.update.compareVersions
import dev.nyawit.domain.update.parseLatestRelease
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * [AppUpdater] against the project's GitHub Releases: the latest release is checked over the
 * GitHub API, its APK asset is downloaded to the cache, and handed to the system installer
 * through a [FileProvider] (the app's own cache file must not be exposed by path).
 */
class GithubAppUpdater(context: Context) : AppUpdater {

    private val appContext: Context = context.applicationContext

    override suspend fun checkForUpdate(): AppUpdateInfo? = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            connection = openConnection(LATEST_RELEASE_URL)
            val body = readBody(connection)
            val release = parseLatestRelease(body) ?: throw IOException("Unexpected GitHub response")
            if (compareVersions(release.versionName, currentVersionName()) <= 0) {
                null
            } else {
                if (release.downloadUrl.isBlank()) throw IOException("Latest release has no APK asset")
                AppUpdateInfo(
                    latestVersionName = release.versionName,
                    downloadUrl = release.downloadUrl,
                    releaseName = release.releaseName,
                    notes = release.notes,
                    publishedAt = release.publishedAt,
                )
            }
        } catch (e: CancellationException) {
            throw e
        } finally {
            connection?.disconnect()
        }
    }

    override suspend fun download(update: AppUpdateInfo, onProgress: (Int) -> Unit): File =
        withContext(Dispatchers.IO) {
            val dir = File(appContext.cacheDir, "updates").apply { mkdirs() }
            val file = File(dir, "nyawit-launcher-${update.latestVersionName}.apk")
            if (file.exists()) file.delete()

            var connection: HttpURLConnection? = null
            try {
                connection = openConnection(update.downloadUrl)
                if (connection.responseCode !in 200..299) {
                    throw IOException("Download failed with HTTP ${connection.responseCode}")
                }
                val total = connection.contentLengthLong
                connection.inputStream.use { input ->
                    FileOutputStream(file).use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        var downloaded = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            if (total > 0) {
                                onProgress(((downloaded * 100) / total).toInt().coerceIn(0, 100))
                            }
                        }
                        output.flush()
                    }
                }
            } catch (e: CancellationException) {
                file.delete()
                throw e
            } catch (e: Exception) {
                file.delete()
                throw e
            } finally {
                connection?.disconnect()
            }
            if (file.length() == 0L) {
                file.delete()
                throw IOException("Downloaded APK is empty")
            }
            onProgress(100)
            file
        }

    override suspend fun install(apk: File): InstallOutcome {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !appContext.packageManager.canRequestPackageInstalls()
        ) {
            return InstallOutcome.NeedsUnknownSourcesPermission
        }
        return try {
            val uri = FileProvider.getUriForFile(
                appContext,
                "${appContext.packageName}.fileprovider",
                apk,
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                // Explicit system installer: a plain VIEW intent is intercepted by AirScreen
                // (a default VIEW handler on this box) and never reaches the installer.
                // Android 14's installer entry activity is InstallStart.
                setClassName(
                    "com.android.packageinstaller",
                    "com.android.packageinstaller.InstallStart",
                )
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            appContext.startActivity(intent)
            InstallOutcome.Launched
        } catch (e: Exception) {
            InstallOutcome.Failed
        }
    }

    override fun openUnknownSourcesSettings() {
        try {
            val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${appContext.packageName}"),
                )
            } else {
                Intent(Settings.ACTION_SECURITY_SETTINGS)
            }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            appContext.startActivity(intent)
        } catch (e: Exception) {
            // No settings screen to open on this device; the update UI keeps its message.
        }
    }

    private fun currentVersionName(): String = try {
        appContext.packageManager.getPackageInfo(appContext.packageName, 0).versionName.orEmpty()
            .ifBlank { "0.0.0" }
    } catch (e: PackageManager.NameNotFoundException) {
        "0.0.0"
    }

    private fun openConnection(url: String): HttpURLConnection =
        (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            instanceFollowRedirects = true
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("User-Agent", USER_AGENT)
            setRequestProperty("Accept", "application/vnd.github+json")
        }

    private fun readBody(connection: HttpURLConnection): String {
        if (connection.responseCode !in 200..299) {
            throw IOException("GitHub request failed with HTTP ${connection.responseCode}")
        }
        return connection.inputStream.bufferedReader().use { it.readText() }
    }

    private companion object {
        const val LATEST_RELEASE_URL =
            "https://api.github.com/repos/nyawit-dev/launcher-tv/releases/latest"
        const val USER_AGENT = "NyawitLauncher (Android TV; GitHub releases update check)"
        const val CONNECT_TIMEOUT_MS = 15_000
        const val READ_TIMEOUT_MS = 60_000
    }
}

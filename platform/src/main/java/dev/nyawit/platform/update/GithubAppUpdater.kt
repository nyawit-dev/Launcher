package dev.nyawit.platform.update

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import dev.nyawit.domain.update.AppUpdateInfo
import dev.nyawit.domain.update.AppUpdater
import dev.nyawit.domain.update.InstallOutcome
import dev.nyawit.domain.update.compareVersions
import dev.nyawit.domain.update.parseLatestRelease
import dev.nyawit.domain.update.parseSha256ForAsset
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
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
                    sha256Url = release.sha256Url,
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
            if (update.sha256Url.isNotBlank()) {
                try {
                    verifyDownloadedApk(file, update)
                } catch (e: CancellationException) {
                    file.delete()
                    throw e
                } catch (e: Exception) {
                    file.delete()
                    throw e
                }
            }
            onProgress(100)
            file
        }

    override fun canRequestInstalls(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            appContext.packageManager.canRequestPackageInstalls()

    override suspend fun install(apk: File): InstallOutcome {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !appContext.packageManager.canRequestPackageInstalls()
        ) {
            return InstallOutcome.NeedsUnknownSourcesPermission
        }
        // Session API, not a VIEW intent: on this box a VIEW for an APK is intercepted by
        // AirScreen (a default VIEW handler), so the confirmation must come from a session
        // the system installer presents itself.
        val installer = appContext.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
            .apply { setAppPackageName(appContext.packageName) }
        var sessionId = -1
        return try {
            sessionId = installer.createSession(params)
            installer.openSession(sessionId).use { session ->
                apk.inputStream().use { input ->
                    session.openWrite("update.apk", 0, -1).use { out ->
                        input.copyTo(out)
                        session.fsync(out)
                    }
                }
                val resultIntent = Intent(ACTION_INSTALL_RESULT)
                    .setPackage(appContext.packageName)
                val pendingResult = PendingIntent.getBroadcast(
                    appContext,
                    0,
                    resultIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE,
                )
                session.commit(pendingResult.intentSender)
            }
            InstallOutcome.Launched
        } catch (e: Exception) {
            if (sessionId >= 0) {
                try {
                    installer.abandonSession(sessionId)
                } catch (_: Exception) {
                    // Session already gone (committed or abandoned); nothing to clean up.
                }
            }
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

    private fun verifyDownloadedApk(file: File, update: AppUpdateInfo) {
        val sumsText = fetchText(update.sha256Url)
        val expected = parseSha256ForAsset(sumsText, update.downloadUrl)
            ?: parseSha256ForAsset(sumsText, update.downloadUrl.substringAfterLast('/'))
            ?: parseSha256ForAsset(sumsText, file.name)
            ?: return
        val actual = sha256Hex(file)
        if (!actual.equals(expected, ignoreCase = true)) {
            file.delete()
            throw IOException("Downloaded APK checksum mismatch")
        }
    }

    private fun fetchText(url: String): String {
        var connection: HttpURLConnection? = null
        return try {
            connection = openConnection(url)
            readBody(connection)
        } finally {
            connection?.disconnect()
        }
    }

    private fun sha256Hex(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        file.inputStream().use { input ->
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
            }
        }
        return buildString(digest.digestLength * 2) {
            for (byte in digest.digest()) {
                val value = byte.toInt() and 0xFF
                append(HEX_CHARS[value ushr 4])
                append(HEX_CHARS[value and 0x0F])
            }
        }
    }

    private fun readBody(connection: HttpURLConnection): String {
        if (connection.responseCode !in 200..299) {
            throw IOException("GitHub request failed with HTTP ${connection.responseCode}")
        }
        return connection.inputStream.bufferedReader().use { it.readText() }
    }

    private companion object {
        const val ACTION_INSTALL_RESULT = "dev.nyawit.launchertv.UPDATE_INSTALL_RESULT"
        const val LATEST_RELEASE_URL =
            "https://api.github.com/repos/nyawit-dev/launcher-tv/releases/latest"
        const val USER_AGENT = "NyawitLauncher (Android TV; GitHub releases update check)"
        const val CONNECT_TIMEOUT_MS = 15_000
        const val READ_TIMEOUT_MS = 60_000
        const val HEX_CHARS = "0123456789abcdef"
    }
}

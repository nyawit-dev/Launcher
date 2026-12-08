package dev.nyawit.domain.update

import java.io.File

/** A newer release of the app itself, as published on GitHub Releases. */
data class AppUpdateInfo(
    val latestVersionName: String,
    val downloadUrl: String,
    val releaseName: String,
    val notes: String,
    val publishedAt: String,
    val sha256Url: String = "",
)

/** What opening the system installer for a downloaded APK resulted in. */
sealed interface InstallOutcome {
    /** The system installer was shown; the user confirms the install there. */
    data object Launched : InstallOutcome

    /** The app may not install packages yet; the user must allow it in system settings first. */
    data object NeedsUnknownSourcesPermission : InstallOutcome

    /** The installer could not be opened. */
    data object Failed : InstallOutcome
}

/**
 * Checks GitHub Releases for a newer build of this app, downloads its APK, and hands it to the
 * system installer. Implementations live in `:platform`; the installed version is whatever the
 * running build reports, so [checkForUpdate] compares against it.
 */
interface AppUpdater {

    /**
     * The newest release, or null when the installed build is already the latest (or newer).
     * Throws when the check itself fails (network, malformed response).
     */
    suspend fun checkForUpdate(): AppUpdateInfo?

    /** Downloads [update]'s APK to a local file, reporting progress in percent (0..100). */
    suspend fun download(update: AppUpdateInfo, onProgress: (Int) -> Unit): File

    /** Opens the system installer for a downloaded [apk]. */
    suspend fun install(apk: File): InstallOutcome

    /** Whether Android currently allows this app to request package installs. */
    fun canRequestInstalls(): Boolean

    /** Opens the system settings screen that allows installs from this app. */
    fun openUnknownSourcesSettings()
}

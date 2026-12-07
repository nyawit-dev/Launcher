package dev.nyawit.feature.settings.update

import androidx.compose.runtime.Immutable
import dev.nyawit.core.ui.mvi.UiEffect
import dev.nyawit.core.ui.mvi.UiIntent
import dev.nyawit.core.ui.mvi.UiState

/** Where the in-app update flow currently is. */
enum class UpdateStatus {
    Idle,
    Checking,
    UpToDate,
    Available,
    Downloading,
    Downloaded,
    NeedsInstallPermission,
    Error,
}

/** Why the flow failed, so the screen can say it in the user's language. */
enum class UpdateError {
    Check,
    Download,
    Install,
}

@Immutable
data class UpdateState(
    val status: UpdateStatus = UpdateStatus.Idle,
    val latestVersionName: String? = null,
    val notes: String = "",
    val progressPercent: Int = 0,
    val downloadedPath: String? = null,
    val error: UpdateError? = null,
) : UiState

sealed interface UpdateIntent : UiIntent {
    /** The update section was shown: check once, quietly. */
    data object Started : UpdateIntent

    /** The user asked to check again. */
    data object CheckClicked : UpdateIntent

    /** The user asked to download the available update. */
    data object DownloadClicked : UpdateIntent

    /** The user asked to install the downloaded APK. */
    data object InstallClicked : UpdateIntent

    /** The user agreed to allow installs from this app in system settings. */
    data object AllowInstallsClicked : UpdateIntent
}

sealed interface UpdateEffect : UiEffect

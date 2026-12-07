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
    Installing,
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

    /**
     * The one primary button was pressed. What it means depends on the status: check again,
     * start (or resume) the download, open the installer, or open install settings.
     */
    data object PrimaryClicked : UpdateIntent
}

sealed interface UpdateEffect : UiEffect

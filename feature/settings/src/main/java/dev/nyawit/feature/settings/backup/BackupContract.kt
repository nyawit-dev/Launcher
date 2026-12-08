package dev.nyawit.feature.settings.backup

import androidx.compose.runtime.Immutable
import dev.nyawit.core.ui.mvi.UiEffect
import dev.nyawit.core.ui.mvi.UiIntent
import dev.nyawit.core.ui.mvi.UiState

/** Outcome shown after an export or import attempt. */
sealed interface BackupStatus {
    data object Idle : BackupStatus
    data object Exported : BackupStatus
    data class Imported(val restoredSections: Int, val skippedItems: Int) : BackupStatus
    data class Error(val error: BackupError) : BackupStatus
}

/** Why a backup operation failed, so the screen can explain it clearly. */
enum class BackupError {
    Export,
    Import,
    NoFilePicker,
}

@Immutable
data class BackupState(
    val busy: Boolean = false,
    val status: BackupStatus = BackupStatus.Idle,
) : UiState

sealed interface BackupIntent : UiIntent {
    data object ExportClicked : BackupIntent
    data class ExportCompleted(val success: Boolean) : BackupIntent
    data object ExportCancelled : BackupIntent
    data object ImportClicked : BackupIntent
    data class ImportJson(val json: String) : BackupIntent
    data object ImportReadFailed : BackupIntent
    data object ImportCancelled : BackupIntent
    data object FilePickerUnavailable : BackupIntent
    data object ClearMessage : BackupIntent
}

sealed interface BackupEffect : UiEffect {
    data class PromptCreateDocument(val json: String) : BackupEffect
    data object PromptOpenDocument : BackupEffect
}

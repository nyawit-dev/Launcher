package dev.nyawit.feature.settings.backup

import dev.nyawit.core.ui.mvi.Transition

/** Pure state transitions for the backup & restore flow. */
fun reduceBackup(
    state: BackupState,
    intent: BackupIntent,
): Transition<BackupState, BackupEffect> = when (intent) {
    BackupIntent.ExportClicked ->
        if (state.busy) {
            Transition(state)
        } else {
            Transition(state.copy(busy = true, status = BackupStatus.Idle))
        }

    is BackupIntent.ExportCompleted -> Transition(
        state.copy(
            busy = false,
            status = if (intent.success) {
                BackupStatus.Exported
            } else {
                BackupStatus.Error(BackupError.Export)
            },
        ),
    )

    BackupIntent.ExportCancelled -> Transition(state.copy(busy = false))

    BackupIntent.ImportClicked ->
        if (state.busy) {
            Transition(state)
        } else {
            Transition(
                state = state.copy(busy = true, status = BackupStatus.Idle),
                effect = BackupEffect.PromptOpenDocument,
            )
        }

    is BackupIntent.ImportJson -> Transition(
        state.copy(busy = true, status = BackupStatus.Idle),
    )

    BackupIntent.ImportReadFailed -> Transition(
        state.copy(busy = false, status = BackupStatus.Error(BackupError.Import)),
    )

    BackupIntent.ImportCancelled -> Transition(state.copy(busy = false))

    BackupIntent.FilePickerUnavailable -> Transition(
        state.copy(busy = false, status = BackupStatus.Error(BackupError.NoFilePicker)),
    )

    BackupIntent.ClearMessage -> Transition(state.copy(status = BackupStatus.Idle))
}

package dev.nyawit.feature.settings.backup

import androidx.lifecycle.viewModelScope
import dev.nyawit.core.ui.mvi.MviViewModel
import dev.nyawit.domain.backup.BackupManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Backup & restore MVI loop: serializes settings via [BackupManager], asks the UI to prompt
 * for a SAF document location via one-shot effects, and imports JSON provided by the UI.
 */
class BackupViewModel(
    private val backupManager: BackupManager,
) : MviViewModel<BackupState, BackupIntent, BackupEffect>(BackupState()) {

    private var working: Job? = null

    override fun dispatch(intent: BackupIntent) {
        when (intent) {
            BackupIntent.ExportClicked -> startExport()
            BackupIntent.ImportClicked -> startImport()
            is BackupIntent.ImportJson -> performImport(intent.json)
            is BackupIntent.ExportCompleted,
            BackupIntent.ExportCancelled,
            BackupIntent.ImportReadFailed,
            BackupIntent.ImportCancelled,
            BackupIntent.FilePickerUnavailable,
            BackupIntent.ClearMessage,
            -> {
                val transition = reduceBackup(currentState, intent)
                setState { transition.state }
                transition.effect?.let { effect -> viewModelScope.launch { emit(effect) } }
            }
        }
    }

    private fun startExport() {
        if (currentState.busy || working?.isActive == true) return
        setState { reduceBackup(it, BackupIntent.ExportClicked).state }
        working = viewModelScope.launch {
            try {
                val json = backupManager.exportJson()
                emit(BackupEffect.PromptCreateDocument(json))
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                setState { it.copy(busy = false, status = BackupStatus.Error(BackupError.Export)) }
            }
        }
    }

    private fun startImport() {
        if (currentState.busy || working?.isActive == true) return
        val transition = reduceBackup(currentState, BackupIntent.ImportClicked)
        setState { transition.state }
        transition.effect?.let { effect -> viewModelScope.launch { emit(effect) } }
    }

    private fun performImport(json: String) {
        if (working?.isActive == true) return
        setState { reduceBackup(it, BackupIntent.ImportJson(json)).state }
        working = viewModelScope.launch {
            try {
                val result = backupManager.importJson(json)
                setState {
                    it.copy(
                        busy = false,
                        status = BackupStatus.Imported(
                            restoredSections = result.restoredSections,
                            skippedItems = result.skippedItems,
                        ),
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                setState { it.copy(busy = false, status = BackupStatus.Error(BackupError.Import)) }
            }
        }
    }

    override fun onCleared() {
        working?.cancel()
        working = null
    }
}

package dev.nyawit.feature.settings.update

import androidx.lifecycle.viewModelScope
import dev.nyawit.core.ui.mvi.MviViewModel
import dev.nyawit.domain.update.AppUpdateInfo
import dev.nyawit.domain.update.AppUpdater
import dev.nyawit.domain.update.InstallOutcome
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * The About screen's update loop: check GitHub Releases, download the newer APK, and hand it to
 * the system installer. One check/download at a time; leaving the screen cancels the work.
 */
class UpdateViewModel(
    private val updater: AppUpdater,
) : MviViewModel<UpdateState, UpdateIntent, UpdateEffect>(UpdateState()) {

    private var working: Job? = null
    private var pendingUpdate: AppUpdateInfo? = null

    override fun dispatch(intent: UpdateIntent) {
        when (intent) {
            UpdateIntent.Started -> {
                if (currentState.status == UpdateStatus.Idle) checkForUpdates()
            }
            UpdateIntent.CheckClicked -> {
                setState { reduceUpdate(it, intent).state }
                if (currentState.status == UpdateStatus.Checking) checkForUpdates()
            }
            UpdateIntent.DownloadClicked -> {
                setState { reduceUpdate(it, intent).state }
                downloadPending()
            }
            UpdateIntent.InstallClicked -> installDownloaded()
            UpdateIntent.AllowInstallsClicked -> {
                setState { reduceUpdate(it, intent).state }
                updater.openUnknownSourcesSettings()
            }
        }
    }

    private fun checkForUpdates() {
        if (working?.isActive == true) return
        working = viewModelScope.launch {
            setState { it.copy(status = UpdateStatus.Checking, error = null) }
            try {
                val info = updater.checkForUpdate()
                pendingUpdate = info
                if (info == null) {
                    setState {
                        it.copy(
                            status = UpdateStatus.UpToDate,
                            latestVersionName = null,
                            notes = "",
                            downloadedPath = null,
                            error = null,
                        )
                    }
                } else {
                    setState {
                        it.copy(
                            status = UpdateStatus.Available,
                            latestVersionName = info.latestVersionName,
                            notes = info.notes,
                            downloadedPath = null,
                            error = null,
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                setState { it.copy(status = UpdateStatus.Error, error = UpdateError.Check) }
            }
        }
    }

    private fun downloadPending() {
        val info = pendingUpdate ?: return
        if (working?.isActive == true) return
        working = viewModelScope.launch {
            try {
                val file = updater.download(info) { percent ->
                    setState { it.copy(status = UpdateStatus.Downloading, progressPercent = percent) }
                }
                setState {
                    it.copy(
                        status = UpdateStatus.Downloaded,
                        progressPercent = 100,
                        downloadedPath = file.absolutePath,
                        error = null,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                setState { it.copy(status = UpdateStatus.Error, error = UpdateError.Download) }
            }
        }
    }

    private fun installDownloaded() {
        val path = currentState.downloadedPath ?: return
        val file = File(path)
        if (!file.exists()) {
            setState { it.copy(status = UpdateStatus.Error, error = UpdateError.Install) }
            return
        }
        viewModelScope.launch {
            try {
                when (updater.install(file)) {
                    InstallOutcome.Launched -> Unit
                    InstallOutcome.NeedsUnknownSourcesPermission ->
                        setState { it.copy(status = UpdateStatus.NeedsInstallPermission, error = null) }
                    InstallOutcome.Failed ->
                        setState { it.copy(status = UpdateStatus.Error, error = UpdateError.Install) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                setState { it.copy(status = UpdateStatus.Error, error = UpdateError.Install) }
            }
        }
    }

    override fun onCleared() {
        working?.cancel()
        working = null
    }
}

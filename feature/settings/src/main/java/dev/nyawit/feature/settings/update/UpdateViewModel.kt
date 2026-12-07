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
 * The About screen's update loop, driven by the one primary button: check GitHub Releases,
 * then — on a single tap — download the newer APK and open the system installer. When Android
 * has not yet allowed installs from this app, the tap goes straight to the system settings
 * toggle and the flow resumes by itself on return. One check/download at a time; leaving the
 * screen cancels the work.
 */
class UpdateViewModel(
    private val updater: AppUpdater,
) : MviViewModel<UpdateState, UpdateIntent, UpdateEffect>(UpdateState()) {

    private var working: Job? = null
    private var pendingUpdate: AppUpdateInfo? = null

    override fun dispatch(intent: UpdateIntent) {
        when (intent) {
            UpdateIntent.Started -> onStarted()
            UpdateIntent.PrimaryClicked -> onPrimary()
        }
    }

    private fun onStarted() {
        when (currentState.status) {
            UpdateStatus.Idle -> checkForUpdates()
            // Back from the system installer without installing (or from its failure):
            // offer the install again instead of sitting in Installing forever.
            UpdateStatus.Installing -> setState { it.copy(status = UpdateStatus.Downloaded) }
            // Back from the install-settings toggle: continue automatically when allowed now.
            UpdateStatus.NeedsInstallPermission -> {
                if (updater.canRequestInstalls()) resumeAfterPermission()
            }
            else -> Unit
        }
    }

    private fun onPrimary() {
        val before = currentState
        setState { reduceUpdate(it, UpdateIntent.PrimaryClicked).state }
        when (before.status) {
            UpdateStatus.Idle, UpdateStatus.UpToDate -> checkForUpdates()
            UpdateStatus.Available -> startUpdate()
            UpdateStatus.Downloaded -> installDownloaded()
            UpdateStatus.NeedsInstallPermission -> updater.openUnknownSourcesSettings()
            UpdateStatus.Error -> when (before.error) {
                UpdateError.Download -> startUpdate()
                UpdateError.Install -> installDownloaded()
                else -> checkForUpdates()
            }
            UpdateStatus.Checking,
            UpdateStatus.Downloading,
            UpdateStatus.Installing,
            -> Unit
        }
    }

    private fun resumeAfterPermission() {
        if (currentState.downloadedPath != null) {
            installDownloaded()
        } else {
            startUpdate()
        }
    }

    /** Permission first: without it, go straight to the system toggle and resume on return. */
    private fun startUpdate() {
        if (!updater.canRequestInstalls()) {
            setState { it.copy(status = UpdateStatus.NeedsInstallPermission, error = null) }
            updater.openUnknownSourcesSettings()
            return
        }
        downloadPending()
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
            setState { it.copy(status = UpdateStatus.Downloading, progressPercent = 0, error = null) }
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
                // No second tap: hand straight over to the system installer.
                installDownloaded()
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
            setState { it.copy(status = UpdateStatus.Installing, error = null) }
            try {
                when (updater.install(file)) {
                    InstallOutcome.Launched -> Unit
                    InstallOutcome.NeedsUnknownSourcesPermission -> {
                        setState {
                            it.copy(status = UpdateStatus.NeedsInstallPermission, error = null)
                        }
                        updater.openUnknownSourcesSettings()
                    }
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

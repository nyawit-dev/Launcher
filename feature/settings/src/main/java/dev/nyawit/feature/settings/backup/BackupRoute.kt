package dev.nyawit.feature.settings.backup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import dev.nyawit.core.ui.mvi.MviHost
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val BackupFileName = "nyawit-launcher-backup.json"

/** Connects the backup & restore screen to its [BackupViewModel] and handles SAF file I/O. */
@Composable
fun BackupRoute(
    viewModel: BackupViewModel,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pendingExportJson by rememberSaveable { mutableStateOf<String?>(null) }

    val createDocument = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        val json = pendingExportJson
        pendingExportJson = null
        if (uri == null || json == null) {
            viewModel.dispatch(BackupIntent.ExportCancelled)
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            val success = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(json.toByteArray(Charsets.UTF_8))
                        stream.flush()
                    } != null
                }.getOrDefault(false)
            }
            viewModel.dispatch(BackupIntent.ExportCompleted(success))
        }
    }

    val openDocument = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) {
            viewModel.dispatch(BackupIntent.ImportCancelled)
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            val json = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        stream.bufferedReader(Charsets.UTF_8).readText()
                    }
                }.getOrNull()
            }
            if (json != null) {
                viewModel.dispatch(BackupIntent.ImportJson(json))
            } else {
                viewModel.dispatch(BackupIntent.ImportReadFailed)
            }
        }
    }

    MviHost(
        viewModel = viewModel,
        onEffect = { effect ->
            when (effect) {
                is BackupEffect.PromptCreateDocument -> {
                    pendingExportJson = effect.json
                    runCatching { createDocument.launch(BackupFileName) }.onFailure {
                        pendingExportJson = null
                        viewModel.dispatch(BackupIntent.FilePickerUnavailable)
                    }
                }
                BackupEffect.PromptOpenDocument -> {
                    runCatching {
                        openDocument.launch(arrayOf("application/json", "text/plain", "*/*"))
                    }.onFailure {
                        viewModel.dispatch(BackupIntent.FilePickerUnavailable)
                    }
                }
            }
        },
    ) { state, dispatch ->
        BackupScreen(
            state = state,
            onIntent = dispatch,
            modifier = modifier,
        )
    }
}

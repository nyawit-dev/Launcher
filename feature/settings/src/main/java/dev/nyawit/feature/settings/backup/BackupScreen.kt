package dev.nyawit.feature.settings.backup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.nyawit.core.ui.designsystem.AppIcons
import dev.nyawit.core.ui.designsystem.FocusableTile
import dev.nyawit.core.ui.designsystem.LocalThemeVisualSpec
import dev.nyawit.core.ui.designsystem.StyledPanel
import dev.nyawit.feature.settings.R

/** Exports or imports all launcher configuration as a portable JSON file. */
@Composable
fun BackupScreen(
    state: BackupState,
    onIntent: (BackupIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(R.string.backup_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )

        StyledPanel(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.backup_description),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                if (state.busy) {
                    Text(
                        text = stringResource(R.string.backup_working),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                } else {
                    BackupStatusMessage(status = state.status)
                }
            }
        }

        BackupActionTile(
            title = stringResource(R.string.backup_export),
            subtitle = stringResource(R.string.backup_export_summary),
            icon = AppIcons.Backup,
            enabled = !state.busy,
            onClick = { onIntent(BackupIntent.ExportClicked) },
        )

        BackupActionTile(
            title = stringResource(R.string.backup_import),
            subtitle = stringResource(R.string.backup_import_summary),
            icon = AppIcons.Open,
            enabled = !state.busy,
            onClick = { onIntent(BackupIntent.ImportClicked) },
        )
    }
}

@Composable
private fun BackupStatusMessage(status: BackupStatus) {
    when (status) {
        BackupStatus.Idle -> Unit
        BackupStatus.Exported -> StatusRow(
            text = stringResource(R.string.backup_exported),
            isError = false,
        )
        is BackupStatus.Imported -> {
            val text = if (status.skippedItems > 0) {
                stringResource(
                    R.string.backup_imported_with_skipped,
                    status.restoredSections,
                    status.skippedItems,
                )
            } else {
                stringResource(R.string.backup_imported, status.restoredSections)
            }
            StatusRow(text = text, isError = false)
        }
        is BackupStatus.Error -> StatusRow(
            text = stringResource(
                when (status.error) {
                    BackupError.Export -> R.string.backup_error_export
                    BackupError.Import -> R.string.backup_error_import
                    BackupError.NoFilePicker -> R.string.backup_error_no_picker
                },
            ),
            isError = true,
        )
    }
}

@Composable
private fun StatusRow(text: String, isError: Boolean) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!isError) {
            Icon(
                imageVector = AppIcons.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun BackupActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val spec = LocalThemeVisualSpec.current
    FocusableTile(
        onClick = { if (enabled) onClick() },
        selected = false,
        zooms = false,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(minOf(spec.cornerDp, 12).dp),
    ) { focused ->
        val titleColor = if (focused) {
            MaterialTheme.colorScheme.inverseOnSurface
        } else {
            MaterialTheme.colorScheme.onSurface
        }
        val subtitleColor = if (focused) {
            MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.8f)
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = titleColor,
                modifier = Modifier.size(18.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = subtitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

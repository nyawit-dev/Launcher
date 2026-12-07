package dev.nyawit.feature.settings.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.nyawit.core.ui.designsystem.AppIcons
import dev.nyawit.core.ui.designsystem.FocusableTile
import dev.nyawit.core.ui.designsystem.LocalThemeVisualSpec
import dev.nyawit.feature.settings.R

/**
 * The About screen's update section: what the check found (or still owes), and the one action
 * that fits that moment — check, download, install, or allow installs. D-pad focusable tiles,
 * like the rest of the settings hub.
 */
@Composable
fun UpdateSection(
    state: UpdateState,
    onIntent: (UpdateIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spec = LocalThemeVisualSpec.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.update_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )

        when (state.status) {
            UpdateStatus.Idle -> Text(
                text = stringResource(R.string.update_idle_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            UpdateStatus.Checking -> Text(
                text = stringResource(R.string.update_checking),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            UpdateStatus.UpToDate -> Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = AppIcons.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = stringResource(R.string.update_up_to_date),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            UpdateStatus.Available -> {
                Text(
                    text = stringResource(
                        R.string.update_available,
                        state.latestVersionName.orEmpty(),
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (state.notes.isNotBlank()) {
                    Text(
                        text = stringResource(R.string.update_whats_new),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = state.notes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 4,
                    )
                }
            }
            UpdateStatus.Downloading -> {
                Text(
                    text = stringResource(R.string.update_downloading, state.progressPercent),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                LinearProgressIndicator(
                    progress = { state.progressPercent / 100f },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            UpdateStatus.Downloaded -> Text(
                text = stringResource(R.string.update_downloaded),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            UpdateStatus.Installing -> Text(
                text = stringResource(R.string.update_opening_installer),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            UpdateStatus.NeedsInstallPermission -> Text(
                text = stringResource(R.string.update_allow_installs),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            UpdateStatus.Error -> Text(
                text = stringResource(
                    when (state.error) {
                        UpdateError.Download -> R.string.update_error_download
                        UpdateError.Install -> R.string.update_error_install
                        else -> R.string.update_error_check
                    },
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
            )
        }

        // One persistent tile across every status — same slot, so D-pad focus stays on it
        // through checking, downloading, and installing instead of falling back to the rail.
        // The ViewModel decides what a press means in the current status.
        val actionLabel = when (state.status) {
            UpdateStatus.Idle, UpdateStatus.UpToDate -> stringResource(R.string.update_check)
            UpdateStatus.Checking -> stringResource(R.string.update_checking)
            UpdateStatus.Available -> stringResource(R.string.update_now)
            UpdateStatus.Downloading ->
                stringResource(R.string.update_downloading, state.progressPercent)
            UpdateStatus.Downloaded -> stringResource(R.string.update_install)
            UpdateStatus.Installing -> stringResource(R.string.update_opening_installer)
            UpdateStatus.NeedsInstallPermission ->
                stringResource(R.string.update_open_install_settings)
            UpdateStatus.Error -> stringResource(R.string.update_retry)
        }
        UpdateActionTile(
            text = actionLabel,
            shape = RoundedCornerShape(minOf(spec.cornerDp, 12).dp),
            onClick = { onIntent(UpdateIntent.PrimaryClicked) },
        )
    }
}

@Composable
private fun UpdateActionTile(
    text: String,
    shape: RoundedCornerShape,
    onClick: () -> Unit,
) {
    FocusableTile(
        onClick = onClick,
        selected = false,
        zooms = false,
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp),
        shape = shape,
    ) { focused ->
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = if (focused) {
                MaterialTheme.colorScheme.inverseOnSurface
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            modifier = Modifier.padding(horizontal = 14.dp),
        )
    }
}

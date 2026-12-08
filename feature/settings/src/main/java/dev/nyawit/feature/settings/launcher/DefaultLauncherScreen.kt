package dev.nyawit.feature.settings.launcher

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.nyawit.core.ui.designsystem.AppIcons
import dev.nyawit.core.ui.designsystem.FocusableTile
import dev.nyawit.core.ui.designsystem.LocalThemeVisualSpec
import dev.nyawit.core.ui.designsystem.StyledPanel
import dev.nyawit.domain.launcher.DefaultLauncherStatus
import dev.nyawit.feature.settings.R

/**
 * TV-friendly Default Launcher setup screen offering both the system Home-app chooser and a
 * no-ADB Accessibility Home-button override fallback.
 */
@Composable
fun DefaultLauncherScreen(
    state: DefaultLauncherState,
    onIntent: (DefaultLauncherIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.default_launcher_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )

        StatusPanel(
            status = state.status,
            onRefresh = { onIntent(DefaultLauncherIntent.Refresh) },
        )

        SystemDefaultSection(
            message = state.message,
            onRequestSystemDefault = { onIntent(DefaultLauncherIntent.RequestSystemDefault) },
            onDismissMessage = { onIntent(DefaultLauncherIntent.DismissMessage) },
        )

        OverrideHomeSection(
            status = state.status,
            onOpenAccessibilitySettings = {
                onIntent(DefaultLauncherIntent.OpenAccessibilitySettings)
            },
            onToggleOverrideHome = {
                onIntent(DefaultLauncherIntent.ToggleOverrideHome)
            },
        )
    }
}

@Composable
private fun StatusPanel(
    status: DefaultLauncherStatus,
    onRefresh: () -> Unit,
) {
    val systemDefaultBadge = when {
        status.isSystemDefault -> stringResource(R.string.default_launcher_system_default)
        !status.currentSystemHomePackage.isNullOrBlank() -> stringResource(
            R.string.default_launcher_system_current,
            status.currentSystemHomePackage.orEmpty(),
        )
        else -> stringResource(R.string.default_launcher_system_not_default)
    }
    val overrideActive = status.isAccessibilityEnabled && status.overrideHomeEnabled

    StyledPanel(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.default_launcher_status_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                ActionButton(
                    label = stringResource(R.string.default_launcher_refresh),
                    onClick = onRefresh,
                )
            }

            StatusBadgeRow(
                label = stringResource(R.string.default_launcher_system_label),
                badgeText = systemDefaultBadge,
                active = status.isSystemDefault,
            )

            StatusBadgeRow(
                label = stringResource(R.string.default_launcher_override_label),
                badgeText = stringResource(
                    if (overrideActive) {
                        R.string.default_launcher_override_active
                    } else {
                        R.string.default_launcher_override_inactive
                    },
                ),
                active = overrideActive,
            )
        }
    }
}

@Composable
private fun StatusBadgeRow(
    label: String,
    badgeText: String,
    active: Boolean,
) {
    val spec = LocalThemeVisualSpec.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 12.dp),
        )

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(spec.chipCornerDp.dp))
                .background(
                    if (active) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                )
                .padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelLarge,
                color = if (active) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SystemDefaultSection(
    message: DefaultLauncherMessage?,
    onRequestSystemDefault: () -> Unit,
    onDismissMessage: () -> Unit,
) {
    StyledPanel(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SectionHeader(
                icon = AppIcons.Home,
                title = stringResource(R.string.default_launcher_system_section_title),
            )

            Text(
                text = stringResource(R.string.default_launcher_system_description),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text(
                text = stringResource(R.string.default_launcher_oem_note),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (message == DefaultLauncherMessage.NO_SYSTEM_DIALOG) {
                MessageBanner(
                    text = stringResource(R.string.default_launcher_no_system_dialog),
                    onDismiss = onDismissMessage,
                )
            }

            ActionButton(
                label = stringResource(R.string.default_launcher_set_system_button),
                onClick = onRequestSystemDefault,
            )
        }
    }
}

@Composable
private fun OverrideHomeSection(
    status: DefaultLauncherStatus,
    onOpenAccessibilitySettings: () -> Unit,
    onToggleOverrideHome: () -> Unit,
) {
    StyledPanel(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SectionHeader(
                icon = AppIcons.Sliders,
                title = stringResource(R.string.default_launcher_override_section_title),
            )

            Text(
                text = stringResource(R.string.default_launcher_override_description),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                InstructionStep(text = stringResource(R.string.default_launcher_step_1))
                InstructionStep(text = stringResource(R.string.default_launcher_step_2))
                InstructionStep(text = stringResource(R.string.default_launcher_step_3))
            }

            ActionButton(
                label = stringResource(R.string.default_launcher_open_accessibility),
                onClick = onOpenAccessibilitySettings,
            )

            ToggleRow(
                label = stringResource(R.string.default_launcher_intercept_home),
                checked = status.overrideHomeEnabled,
                onClick = onToggleOverrideHome,
            )
        }
    }
}

@Composable
private fun SectionHeader(
    icon: ImageVector,
    title: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun InstructionStep(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
private fun MessageBanner(
    text: String,
    onDismiss: () -> Unit,
) {
    val spec = LocalThemeVisualSpec.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(minOf(spec.cornerDp, 12).dp))
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.weight(1f),
        )
        ActionButton(
            label = stringResource(R.string.default_launcher_dismiss),
            onClick = onDismiss,
        )
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onClick: () -> Unit,
) {
    val spec = LocalThemeVisualSpec.current
    FocusableTile(
        onClick = onClick,
        selected = checked,
        zooms = false,
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp),
        shape = RoundedCornerShape(minOf(spec.cornerDp, 12).dp),
    ) { focused ->
        val labelColor = when {
            focused -> MaterialTheme.colorScheme.inverseOnSurface
            checked -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.onSurface
        }
        val stateColor = when {
            focused -> MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.85f)
            checked -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(
                    if (checked) {
                        R.string.default_launcher_toggle_on
                    } else {
                        R.string.default_launcher_toggle_off
                    },
                ),
                style = MaterialTheme.typography.labelLarge,
                color = stateColor,
            )
        }
    }
}

@Composable
private fun ActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spec = LocalThemeVisualSpec.current
    FocusableTile(
        onClick = onClick,
        selected = false,
        zooms = false,
        modifier = modifier.height(36.dp),
        shape = RoundedCornerShape(minOf(spec.cornerDp, 12).dp),
    ) { focused ->
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (focused) {
                MaterialTheme.colorScheme.inverseOnSurface
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 14.dp),
        )
    }
}

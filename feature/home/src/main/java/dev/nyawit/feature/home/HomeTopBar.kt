package dev.nyawit.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.nyawit.core.ui.designsystem.AppIcons
import dev.nyawit.core.ui.designsystem.FocusableTile
import dev.nyawit.core.ui.designsystem.LocalColorRoles
import dev.nyawit.core.ui.designsystem.LocalThemeVisualSpec
import dev.nyawit.domain.apps.Category
import dev.nyawit.domain.system.NetworkType
import dev.nyawit.domain.system.SystemStatus
import kotlin.math.roundToInt

/** Top home bar: search/settings/account on the left, system status in the middle, categories on the right. */
@Composable
internal fun TopBar(state: HomeState, onIntent: (HomeIntent) -> Unit) {
    val spec = LocalThemeVisualSpec.current
    val chipShape = RoundedCornerShape(spec.chipCornerDp.dp)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        // Top-Left: Search, Settings, Google Account
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TopActionButton(
                icon = AppIcons.Search,
                label = stringResource(R.string.home_search),
                shape = chipShape,
                onClick = { onIntent(HomeIntent.SearchClicked) },
            )
            TopActionButton(
                icon = AppIcons.Settings,
                label = stringResource(R.string.home_settings),
                shape = chipShape,
                onClick = { onIntent(HomeIntent.SettingsClicked) },
            )
            AccountButton(
                email = state.googleAccount?.email,
                shape = chipShape,
                onClick = { onIntent(HomeIntent.AccountClicked) },
            )
            if (state.security.kidMode || state.security.hasPin) {
                KidModeChip(
                    enabled = state.security.kidMode,
                    shape = chipShape,
                    onClick = { onIntent(HomeIntent.ToggleKidModeClicked) },
                )
            }
        }

        // Quick System Status & Shortcuts
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val networkIcon = when (state.systemStatus.networkType) {
                NetworkType.ETHERNET -> AppIcons.Ethernet
                NetworkType.WIFI, NetworkType.OTHER -> AppIcons.Wifi
                NetworkType.NONE -> AppIcons.WifiOff
            }
            TopIconStatusButton(
                icon = networkIcon,
                contentDescription = stringResource(R.string.home_status_network),
                active = state.systemStatus.networkType != NetworkType.NONE,
                warning = state.systemStatus.networkType == NetworkType.NONE,
                shape = chipShape,
                onClick = { onIntent(HomeIntent.NetworkClicked) },
            )
            TopIconStatusButton(
                icon = AppIcons.Bluetooth,
                contentDescription = stringResource(R.string.home_status_bluetooth),
                active = state.systemStatus.bluetoothEnabled,
                warning = false,
                shape = chipShape,
                onClick = { onIntent(HomeIntent.BluetoothClicked) },
            )
            if (state.systemStatus.hasTvInputs) {
                TopIconStatusButton(
                    icon = AppIcons.TvInput,
                    contentDescription = stringResource(R.string.home_status_tv_input),
                    active = false,
                    warning = false,
                    shape = chipShape,
                    onClick = { onIntent(HomeIntent.TvInputClicked) },
                )
            }
            TopIconStatusButton(
                icon = AppIcons.Sliders,
                contentDescription = stringResource(R.string.home_status_system_settings),
                active = false,
                warning = false,
                shape = chipShape,
                onClick = { onIntent(HomeIntent.SystemSettingsClicked) },
            )
            if (state.systemStatus.storageTotalBytes > 0L) {
                StorageRamPill(
                    status = state.systemStatus,
                    shape = chipShape,
                )
            }
        }

        // Top-Right: Category filters
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Category.entries.forEach { category ->
                CategoryTab(
                    label = stringResource(category.labelResource()),
                    selected = state.category == category,
                    onClick = { onIntent(HomeIntent.CategorySelected(category)) },
                )
            }
        }
    }
}

@Composable
private fun StorageRamPill(
    status: SystemStatus,
    shape: RoundedCornerShape,
) {
    val spec = LocalThemeVisualSpec.current
    val roles = LocalColorRoles.current
    val storageFreeText = formatStorageSize(status.storageFreeBytes)
    val summaryText = if (status.ramTotalBytes > 0L && status.ramAvailableBytes > 0L) {
        stringResource(
            R.string.home_status_storage_ram,
            storageFreeText,
            formatStorageSize(status.ramAvailableBytes),
        )
    } else {
        stringResource(R.string.home_status_storage_free, storageFreeText)
    }

    Row(
        modifier = Modifier
            .height(32.dp)
            .widthIn(max = 164.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .then(
                if (spec.unfocusedBorderWidthDp > 0) {
                    Modifier.border(
                        width = 1.dp,
                        color = roles?.cardBorder?.let(::Color) ?: MaterialTheme.colorScheme.outlineVariant,
                        shape = shape,
                    )
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            imageVector = AppIcons.Storage,
            contentDescription = stringResource(R.string.home_status_storage_desc),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(13.dp),
        )
        Text(
            text = summaryText,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TopIconStatusButton(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    warning: Boolean,
    shape: RoundedCornerShape,
    onClick: () -> Unit,
) {
    FocusableTile(
        onClick = onClick,
        modifier = Modifier.size(32.dp),
        shape = shape,
        cornerDp = LocalThemeVisualSpec.current.chipCornerDp.dp,
    ) { focused ->
        val tint = when {
            focused -> MaterialTheme.colorScheme.inverseOnSurface
            warning -> MaterialTheme.colorScheme.error
            active -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        }
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(15.dp),
        )
    }
}

@Composable
private fun TopActionButton(
    icon: ImageVector,
    label: String,
    shape: RoundedCornerShape,
    onClick: () -> Unit,
) {
    FocusableTile(
        onClick = onClick,
        modifier = Modifier.height(34.dp),
        shape = shape,
        cornerDp = LocalThemeVisualSpec.current.chipCornerDp.dp,
    ) { focused ->
        val tint = if (focused) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.onSurfaceVariant
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = tint,
            )
        }
    }
}

@Composable
private fun AccountButton(
    email: String?,
    shape: RoundedCornerShape,
    onClick: () -> Unit,
) {
    FocusableTile(
        onClick = onClick,
        modifier = Modifier
            .height(34.dp)
            .widthIn(max = 176.dp),
        shape = shape,
        cornerDp = LocalThemeVisualSpec.current.chipCornerDp.dp,
    ) { focused ->
        val textColor = if (focused) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.onSurface
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (email != null) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = email.first().uppercase(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            } else {
                Icon(
                    imageVector = AppIcons.Account,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(14.dp),
                )
            }
            Text(
                text = email ?: stringResource(R.string.home_account_sign_in),
                style = MaterialTheme.typography.labelLarge,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun KidModeChip(
    enabled: Boolean,
    shape: RoundedCornerShape,
    onClick: () -> Unit,
) {
    FocusableTile(
        onClick = onClick,
        selected = enabled,
        modifier = Modifier.height(34.dp),
        shape = shape,
        cornerDp = LocalThemeVisualSpec.current.chipCornerDp.dp,
    ) { focused ->
        val tint = when {
            focused -> MaterialTheme.colorScheme.inverseOnSurface
            enabled -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        }
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = AppIcons.Lock,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = stringResource(
                    if (enabled) R.string.home_kid_mode_on else R.string.home_kid_mode_off,
                ),
                style = MaterialTheme.typography.labelLarge,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CategoryTab(label: String, selected: Boolean, onClick: () -> Unit) {
    val spec = LocalThemeVisualSpec.current
    FocusableTile(
        onClick = onClick,
        selected = selected,
        modifier = Modifier.height(32.dp),
        shape = RoundedCornerShape(spec.chipCornerDp.dp),
        cornerDp = spec.chipCornerDp.dp,
    ) { focused ->
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = when {
                focused -> MaterialTheme.colorScheme.inverseOnSurface
                selected -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.padding(horizontal = 11.dp),
        )
    }
}

internal fun Category.labelResource(): Int = when (this) {
    Category.ALL -> R.string.home_all
    Category.TV -> R.string.home_tv
    Category.GAMES -> R.string.home_games
    Category.MEDIA -> R.string.home_media
    Category.OTHER -> R.string.home_other
}

/** Formats a byte count into a compact MB/GB label for the top status pill. */
internal fun formatStorageSize(bytes: Long): String {
    if (bytes <= 0L) return "0 MB"
    val mb = bytes / (1024.0 * 1024.0)
    if (mb < 1024.0) {
        return "${mb.roundToInt().coerceAtLeast(1)} MB"
    }
    val gb = bytes / (1024.0 * 1024.0 * 1024.0)
    val tenths = (gb * 10.0).roundToInt()
    return if (tenths % 10 == 0) {
        "${tenths / 10} GB"
    } else {
        "${tenths / 10}.${tenths % 10} GB"
    }
}

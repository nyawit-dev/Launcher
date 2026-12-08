package dev.nyawit.feature.settings.parental

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import dev.nyawit.core.ui.designsystem.AppIconBadge
import dev.nyawit.core.ui.designsystem.AppIcons
import dev.nyawit.core.ui.designsystem.FocusableTile
import dev.nyawit.core.ui.designsystem.LocalThemeVisualSpec
import dev.nyawit.core.ui.designsystem.StyledPanel
import dev.nyawit.core.ui.designsystem.TvList
import dev.nyawit.core.ui.designsystem.rememberAppIcon
import dev.nyawit.feature.settings.R

/**
 * Parental controls: 4-digit PIN management via D-pad keypad, Kid Mode & Settings Lock toggles,
 * and per-app lock list.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParentalScreen(
    state: ParentalState,
    onIntent: (ParentalIntent) -> Unit,
    loadAppIcon: suspend (String, String) -> Bitmap? = { _, _ -> null },
    modifier: Modifier = Modifier,
) {
    val spec = LocalThemeVisualSpec.current
    val hasPin = state.config.hasPin

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(R.string.parental_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )

        StyledPanel(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = AppIcons.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(
                            if (hasPin) R.string.parental_pin_active else R.string.parental_pin_not_set,
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (!hasPin) {
                        ControlChip(
                            label = stringResource(R.string.parental_set_pin),
                            selected = false,
                            onClick = { onIntent(ParentalIntent.SetPinClicked) },
                        )
                    } else {
                        ControlChip(
                            label = stringResource(R.string.parental_change_pin),
                            selected = false,
                            onClick = { onIntent(ParentalIntent.ChangePinClicked) },
                        )
                        ControlChip(
                            label = stringResource(R.string.parental_remove_pin),
                            selected = false,
                            onClick = { onIntent(ParentalIntent.RemovePinClicked) },
                        )
                    }
                }
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ControlChip(
                label = stringResource(
                    if (state.config.kidMode) R.string.parental_kid_mode_on else R.string.parental_kid_mode_off,
                ),
                selected = state.config.kidMode,
                enabled = hasPin,
                onClick = { onIntent(ParentalIntent.KidModeToggled) },
            )
            ControlChip(
                label = stringResource(
                    if (state.config.lockSettings) R.string.parental_lock_settings_on else R.string.parental_lock_settings_off,
                ),
                selected = state.config.lockSettings,
                enabled = hasPin,
                onClick = { onIntent(ParentalIntent.LockSettingsToggled) },
            )
        }

        if (!hasPin) {
            Text(
                text = stringResource(R.string.parental_pin_required_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Text(
            text = stringResource(R.string.parental_app_locks, state.config.lockedAppKeys.size),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        TvList(
            items = state.apps,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            rowHeight = 42.dp,
            requestFocusOnStart = false,
            onClick = { app -> onIntent(ParentalIntent.AppLockToggled(app.key)) },
        ) { app, focused ->
            val locked = app.key in state.config.lockedAppKeys
            val icon = rememberAppIcon(app.packageName, app.activityName, loadAppIcon)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AppIconBadge(
                    label = app.label,
                    iconBitmap = icon,
                    focused = focused,
                    size = 26.dp,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (focused) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = app.packageName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (focused) {
                            MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.75f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(spec.chipCornerDp.dp))
                        .background(
                            when {
                                focused -> MaterialTheme.colorScheme.primary
                                locked -> MaterialTheme.colorScheme.errorContainer
                                else -> MaterialTheme.colorScheme.primaryContainer
                            },
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = stringResource(if (locked) R.string.parental_app_locked else R.string.parental_app_unlocked),
                        style = MaterialTheme.typography.labelLarge,
                        color = when {
                            focused -> MaterialTheme.colorScheme.onPrimary
                            locked -> MaterialTheme.colorScheme.onErrorContainer
                            else -> MaterialTheme.colorScheme.onPrimaryContainer
                        },
                    )
                }
            }
        }
    }

    val dialogMode = state.pinDialogMode
    if (dialogMode != null) {
        PinKeypadDialog(
            mode = dialogMode,
            enteredCount = state.pinInput.length,
            error = state.pinError,
            onDigit = { digit -> onIntent(ParentalIntent.PinDigitEntered(digit)) },
            onBackspace = { onIntent(ParentalIntent.PinBackspaceClicked) },
            onDismiss = { onIntent(ParentalIntent.PinDialogDismissed) },
        )
    }
}

@Composable
private fun ControlChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    val spec = LocalThemeVisualSpec.current
    FocusableTile(
        onClick = { if (enabled) onClick() },
        selected = selected,
        modifier = Modifier.height(30.dp),
        shape = RoundedCornerShape(spec.chipCornerDp.dp),
        cornerDp = spec.chipCornerDp.dp,
    ) { focused ->
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = when {
                !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                focused -> MaterialTheme.colorScheme.inverseOnSurface
                selected -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp),
        )
    }
}

@Composable
private fun PinKeypadDialog(
    mode: PinDialogMode,
    enteredCount: Int,
    error: PinDialogError?,
    onDigit: (Int) -> Unit,
    onBackspace: () -> Unit,
    onDismiss: () -> Unit,
) {
    val firstKeyFocus = remember { FocusRequester() }
    LaunchedEffect(mode) {
        runCatching { firstKeyFocus.requestFocus() }
    }

    Dialog(onDismissRequest = onDismiss) {
        StyledPanel(modifier = Modifier.width(280.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(mode.titleResource()),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(4) { index ->
                        val filled = index < enteredCount
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(
                                    if (filled) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                )
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.outline,
                                    shape = CircleShape,
                                ),
                        )
                    }
                }

                if (error != null) {
                    Text(
                        text = stringResource(error.messageResource()),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                val rows = listOf(
                    listOf(1, 2, 3),
                    listOf(4, 5, 6),
                    listOf(7, 8, 9),
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEachIndexed { rowIndex, digits ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            digits.forEachIndexed { colIndex, digit ->
                                val keyModifier = if (rowIndex == 0 && colIndex == 0) {
                                    Modifier.focusRequester(firstKeyFocus)
                                } else {
                                    Modifier
                                }
                                KeypadButton(
                                    label = digit.toString(),
                                    onClick = { onDigit(digit) },
                                    modifier = keyModifier,
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KeypadButton(
                            label = "⌫",
                            onClick = onBackspace,
                        )
                        KeypadButton(
                            label = "0",
                            onClick = { onDigit(0) },
                        )
                        KeypadButton(
                            label = "✕",
                            onClick = onDismiss,
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
            }
        }
    }
}

@Composable
private fun KeypadButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spec = LocalThemeVisualSpec.current
    FocusableTile(
        onClick = onClick,
        zooms = false,
        modifier = modifier
            .width(72.dp)
            .height(42.dp),
        shape = RoundedCornerShape(minOf(spec.cornerDp, 10).dp),
    ) { focused ->
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = if (focused) {
                MaterialTheme.colorScheme.inverseOnSurface
            } else {
                MaterialTheme.colorScheme.onSurface
            },
        )
    }
}

private fun PinDialogMode.titleResource(): Int = when (this) {
    PinDialogMode.SET_NEW -> R.string.parental_pin_dialog_set
    PinDialogMode.CONFIRM_NEW -> R.string.parental_pin_dialog_confirm
    PinDialogMode.VERIFY_FOR_CHANGE -> R.string.parental_pin_dialog_verify_change
    PinDialogMode.VERIFY_FOR_REMOVE -> R.string.parental_pin_dialog_verify_remove
}

private fun PinDialogError.messageResource(): Int = when (this) {
    PinDialogError.INCORRECT_PIN -> R.string.parental_pin_error_incorrect
    PinDialogError.PIN_MISMATCH -> R.string.parental_pin_error_mismatch
}

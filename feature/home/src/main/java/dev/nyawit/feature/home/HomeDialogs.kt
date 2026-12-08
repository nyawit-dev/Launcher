package dev.nyawit.feature.home

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.nyawit.core.ui.designsystem.AppIconBadge
import dev.nyawit.core.ui.designsystem.AppIcons
import dev.nyawit.core.ui.designsystem.FocusableTile
import dev.nyawit.core.ui.designsystem.LocalThemeVisualSpec
import dev.nyawit.core.ui.designsystem.StyledPanel
import dev.nyawit.domain.apps.AppCustomization
import dev.nyawit.domain.apps.Category
import dev.nyawit.domain.apps.HomeApp
import dev.nyawit.domain.security.ParentalControlConfig

@Composable
internal fun TileMenuDialog(
    menu: TileMenuState,
    app: HomeApp?,
    customization: AppCustomization?,
    security: ParentalControlConfig,
    iconPackPackage: String?,
    loadAppIcon: suspend (String, String) -> Bitmap?,
    loadAppArtwork: (suspend (String, String, String?, String?, String?) -> Pair<Bitmap?, Bitmap?>)? = null,
    onAction: (TileAction) -> Unit,
    onDismiss: () -> Unit,
) {
    val spec = LocalThemeVisualSpec.current
    val icon by produceState<Bitmap?>(
        initialValue = null,
        menu.appKey,
        customization?.customIconPath,
        customization?.customBannerPath,
        iconPackPackage,
        loadAppArtwork,
    ) {
        value = app?.let { target ->
            if (loadAppArtwork != null) {
                loadAppArtwork(
                    target.app.packageName,
                    target.app.activityName,
                    customization?.customIconPath,
                    customization?.customBannerPath,
                    iconPackPackage,
                ).first
            } else {
                loadAppIcon(target.app.packageName, target.app.activityName)
            }
        }
    }

    val isShortcut = app?.app?.shortcut != null
    val hasCustomArtwork = customization?.customIconPath != null || customization?.customBannerPath != null
    val isLocked = app?.key in security.lockedAppKeys
    val actions = remember(isShortcut, hasCustomArtwork, security.hasPin) {
        TileAction.entries.filter { action ->
            when (action) {
                TileAction.APP_INFO -> !isShortcut
                TileAction.CLEAR_CUSTOM_ARTWORK -> hasCustomArtwork
                TileAction.TOGGLE_LOCK -> security.hasPin
                else -> true
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        val first = remember { FocusRequester() }
        LaunchedEffect(menu) { runCatching { first.requestFocus() } }

        StyledPanel(modifier = Modifier.width(300.dp)) {
            Column(
                modifier = Modifier
                    .padding(14.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(bottom = 4.dp),
                ) {
                    AppIconBadge(
                        label = menu.appName,
                        iconBitmap = icon,
                        focused = true,
                        size = 30.dp,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = menu.appName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (app != null) {
                            Text(
                                text = app.app.shortcut?.target ?: app.app.packageName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                actions.forEachIndexed { index, action ->
                    val labelRes = when {
                        action == TileAction.PIN && app?.pinned == true -> R.string.tile_menu_unpin
                        action == TileAction.TOGGLE_LOCK && isLocked -> R.string.tile_menu_unlock
                        action == TileAction.TOGGLE_LOCK -> R.string.tile_menu_lock
                        action == TileAction.UNINSTALL && isShortcut -> R.string.tile_menu_remove_shortcut
                        else -> action.label()
                    }
                    FocusableTile(
                        onClick = { onAction(action) },
                        modifier = if (index == 0) {
                            Modifier.fillMaxWidth().height(34.dp).focusRequester(first)
                        } else {
                            Modifier.fillMaxWidth().height(34.dp)
                        },
                        shape = RoundedCornerShape(minOf(spec.cornerDp, 10).dp),
                    ) { focused ->
                        val tint = when {
                            focused -> MaterialTheme.colorScheme.inverseOnSurface
                            action == TileAction.UNINSTALL -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = action.icon(),
                                contentDescription = null,
                                tint = tint,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = stringResource(labelRes),
                                style = MaterialTheme.typography.bodyLarge,
                                color = tint,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun RenameDialog(
    rename: RenameState,
    onSubmit: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val spec = LocalThemeVisualSpec.current

    Dialog(onDismissRequest = onDismiss) {
        var name by remember(rename) { mutableStateOf(rename.name) }
        val field = remember { FocusRequester() }
        LaunchedEffect(rename) { runCatching { field.requestFocus() } }

        StyledPanel(modifier = Modifier.width(380.dp)) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.rename_title, rename.name),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().focusRequester(field),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                ) {
                    FocusableTile(
                        onClick = onDismiss,
                        modifier = Modifier.height(36.dp),
                        shape = RoundedCornerShape(spec.chipCornerDp.dp),
                    ) { focused ->
                        Text(
                            text = stringResource(R.string.action_cancel),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (focused) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp),
                        )
                    }
                    FocusableTile(
                        onClick = { onSubmit(name) },
                        selected = true,
                        modifier = Modifier.height(36.dp),
                        shape = RoundedCornerShape(spec.chipCornerDp.dp),
                    ) { focused ->
                        Text(
                            text = stringResource(R.string.action_save),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (focused) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 14.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun CategoryPickerDialog(
    picker: CategoryPickerState,
    onSelect: (Category?) -> Unit,
    onDismiss: () -> Unit,
) {
    val spec = LocalThemeVisualSpec.current
    val options: List<Pair<Category?, Int>> = listOf(
        null to R.string.category_auto,
        Category.TV to R.string.home_tv,
        Category.GAMES to R.string.home_games,
        Category.MEDIA to R.string.home_media,
        Category.OTHER to R.string.home_other,
    )

    Dialog(onDismissRequest = onDismiss) {
        val first = remember { FocusRequester() }
        LaunchedEffect(picker) { runCatching { first.requestFocus() } }

        StyledPanel(modifier = Modifier.width(300.dp)) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(R.string.category_picker_title, picker.appName),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                options.forEachIndexed { index, (cat, labelRes) ->
                    val selected = picker.current == cat
                    FocusableTile(
                        onClick = { onSelect(cat) },
                        selected = selected,
                        modifier = if (index == 0) {
                            Modifier.fillMaxWidth().height(36.dp).focusRequester(first)
                        } else {
                            Modifier.fillMaxWidth().height(36.dp)
                        },
                        shape = RoundedCornerShape(minOf(spec.cornerDp, 10).dp),
                    ) { focused ->
                        val tint = when {
                            focused -> MaterialTheme.colorScheme.inverseOnSurface
                            selected -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = stringResource(labelRes),
                                style = MaterialTheme.typography.bodyLarge,
                                color = tint,
                            )
                            if (selected) {
                                Icon(
                                    imageVector = AppIcons.Check,
                                    contentDescription = null,
                                    tint = tint,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun PinPromptDialog(
    prompt: PinPrompt,
    verifyPin: (String) -> Boolean,
    onVerified: () -> Unit,
    onDismiss: () -> Unit,
) {
    val spec = LocalThemeVisualSpec.current
    var pin by remember(prompt) { mutableStateOf("") }
    var wrongPin by remember(prompt) { mutableStateOf(false) }
    val firstKey = remember { FocusRequester() }
    LaunchedEffect(prompt) { runCatching { firstKey.requestFocus() } }

    fun appendDigit(digit: Char) {
        if (pin.length < 8) {
            pin += digit
            wrongPin = false
        }
    }

    fun backspace() {
        if (pin.isNotEmpty()) {
            pin = pin.dropLast(1)
            wrongPin = false
        }
    }

    fun submit() {
        if (pin.isEmpty()) return
        if (verifyPin(pin)) {
            onVerified()
        } else {
            wrongPin = true
            pin = ""
        }
    }

    val title = when (prompt) {
        is PinPrompt.OpenApp -> stringResource(R.string.pin_prompt_open_app, prompt.app.label)
        PinPrompt.OpenSettings -> stringResource(R.string.pin_prompt_settings)
        PinPrompt.ToggleKidMode -> stringResource(R.string.pin_prompt_kid_mode)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        StyledPanel(
            modifier = Modifier
                .width(320.dp)
                .onPreviewKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    val digit = keyToDigitChar(event.key)
                    when {
                        digit != null -> {
                            appendDigit(digit)
                            true
                        }
                        event.key == Key.Backspace -> {
                            backspace()
                            true
                        }
                        else -> false
                    }
                },
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = AppIcons.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                val slotCount = maxOf(4, pin.length)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(slotCount) { idx ->
                        val filled = idx < pin.length
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        wrongPin -> MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                                        filled -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    },
                                ),
                        )
                    }
                }

                if (wrongPin) {
                    Text(
                        text = stringResource(R.string.pin_wrong),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                val keyShape = RoundedCornerShape(minOf(spec.cornerDp, 10).dp)
                val rows = listOf(
                    listOf('1', '2', '3'),
                    listOf('4', '5', '6'),
                    listOf('7', '8', '9'),
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    rows.forEachIndexed { rowIdx, row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            row.forEachIndexed { colIdx, digit ->
                                val mod = Modifier.weight(1f).height(42.dp).let { base ->
                                    if (rowIdx == 0 && colIdx == 0) base.focusRequester(firstKey) else base
                                }
                                PinKeypadButton(
                                    label = digit.toString(),
                                    shape = keyShape,
                                    modifier = mod,
                                    onClick = { appendDigit(digit) },
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PinKeypadButton(
                            label = stringResource(R.string.pin_backspace),
                            shape = keyShape,
                            modifier = Modifier.weight(1f).height(42.dp),
                            onClick = ::backspace,
                        )
                        PinKeypadButton(
                            label = "0",
                            shape = keyShape,
                            modifier = Modifier.weight(1f).height(42.dp),
                            onClick = { appendDigit('0') },
                        )
                        FocusableTile(
                            onClick = ::submit,
                            selected = true,
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = keyShape,
                        ) { focused ->
                            Icon(
                                imageVector = AppIcons.Check,
                                contentDescription = stringResource(R.string.pin_confirm),
                                tint = if (focused) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FocusableTile(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(36.dp),
                        shape = RoundedCornerShape(spec.chipCornerDp.dp),
                    ) { focused ->
                        Text(
                            text = stringResource(R.string.action_cancel),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (focused) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    FocusableTile(
                        onClick = ::submit,
                        selected = pin.isNotEmpty(),
                        modifier = Modifier.weight(1f).height(36.dp),
                        shape = RoundedCornerShape(spec.chipCornerDp.dp),
                    ) { focused ->
                        Text(
                            text = stringResource(R.string.pin_confirm),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (focused) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PinKeypadButton(
    label: String,
    shape: RoundedCornerShape,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    FocusableTile(
        onClick = onClick,
        modifier = modifier,
        shape = shape,
    ) { focused ->
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = if (focused) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.onSurface,
        )
    }
}

private fun keyToDigitChar(key: Key): Char? = when (key) {
    Key.Zero, Key.NumPad0 -> '0'
    Key.One, Key.NumPad1 -> '1'
    Key.Two, Key.NumPad2 -> '2'
    Key.Three, Key.NumPad3 -> '3'
    Key.Four, Key.NumPad4 -> '4'
    Key.Five, Key.NumPad5 -> '5'
    Key.Six, Key.NumPad6 -> '6'
    Key.Seven, Key.NumPad7 -> '7'
    Key.Eight, Key.NumPad8 -> '8'
    Key.Nine, Key.NumPad9 -> '9'
    else -> null
}

private fun TileAction.label(): Int = when (this) {
    TileAction.OPEN -> R.string.tile_menu_open
    TileAction.PIN -> R.string.tile_menu_pin
    TileAction.MOVE -> R.string.tile_menu_move
    TileAction.CATEGORY -> R.string.tile_menu_category
    TileAction.RENAME -> R.string.tile_menu_rename
    TileAction.SET_CUSTOM_ICON -> R.string.tile_menu_set_custom_icon
    TileAction.SET_CUSTOM_BANNER -> R.string.tile_menu_set_custom_banner
    TileAction.CLEAR_CUSTOM_ARTWORK -> R.string.tile_menu_clear_custom_artwork
    TileAction.TOGGLE_LOCK -> R.string.tile_menu_lock
    TileAction.HIDE -> R.string.tile_menu_hide
    TileAction.APP_INFO -> R.string.tile_menu_app_info
    TileAction.UNINSTALL -> R.string.tile_menu_uninstall
}

private fun TileAction.icon() = when (this) {
    TileAction.OPEN -> AppIcons.Open
    TileAction.PIN -> AppIcons.Pin
    TileAction.MOVE -> AppIcons.Move
    TileAction.CATEGORY -> AppIcons.Tag
    TileAction.RENAME -> AppIcons.Edit
    TileAction.SET_CUSTOM_ICON -> AppIcons.Wallpaper
    TileAction.SET_CUSTOM_BANNER -> AppIcons.Wallpaper
    TileAction.CLEAR_CUSTOM_ARTWORK -> AppIcons.EyeOff
    TileAction.TOGGLE_LOCK -> AppIcons.Lock
    TileAction.HIDE -> AppIcons.EyeOff
    TileAction.APP_INFO -> AppIcons.Info
    TileAction.UNINSTALL -> AppIcons.Trash
}

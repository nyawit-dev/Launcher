package dev.nyawit.feature.settings.shortcuts

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import dev.nyawit.core.ui.designsystem.AppIcons
import dev.nyawit.core.ui.designsystem.FocusableTile
import dev.nyawit.core.ui.designsystem.LocalThemeVisualSpec
import dev.nyawit.core.ui.designsystem.StyledPanel
import dev.nyawit.domain.apps.Category
import dev.nyawit.domain.shortcuts.ShortcutKind
import dev.nyawit.domain.shortcuts.ShortcutTile
import dev.nyawit.feature.settings.R

private val ShortcutCategories = listOf(Category.TV, Category.GAMES, Category.MEDIA, Category.OTHER)

/** Lists custom shortcut tiles and provides a D-pad-friendly dialog to add or delete them. */
@Composable
fun ShortcutsScreen(
    state: ShortcutsState,
    onIntent: (ShortcutsIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spec = LocalThemeVisualSpec.current

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.shortcuts_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            FocusableTile(
                onClick = { onIntent(ShortcutsIntent.AddClicked) },
                zooms = false,
                modifier = Modifier.height(34.dp),
                shape = RoundedCornerShape(minOf(spec.cornerDp, 12).dp),
            ) { focused ->
                val contentColor = if (focused) {
                    MaterialTheme.colorScheme.inverseOnSurface
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = AppIcons.Plus,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = stringResource(R.string.shortcuts_add),
                        style = MaterialTheme.typography.labelLarge,
                        color = contentColor,
                    )
                }
            }
        }

        if (state.shortcuts.isEmpty() && !state.loading) {
            StyledPanel(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.shortcuts_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp),
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(state.shortcuts, key = { it.id }) { tile ->
                    ShortcutRow(
                        tile = tile,
                        onDelete = { onIntent(ShortcutsIntent.DeleteClicked(tile.id)) },
                    )
                }
            }
        }
    }

    if (state.showAddDialog) {
        AddShortcutDialog(
            state = state,
            onIntent = onIntent,
        )
    }
}

@Composable
private fun ShortcutRow(
    tile: ShortcutTile,
    onDelete: () -> Unit,
) {
    val spec = LocalThemeVisualSpec.current
    val rowShape = RoundedCornerShape(minOf(spec.cornerDp, 12).dp)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StyledPanel(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = tile.kind.icon(),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tile.label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = tile.target,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(spec.chipCornerDp.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = "${stringResource(tile.kind.labelResource())} · ${stringResource(tile.category.labelResource())}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                    )
                }
            }
        }

        FocusableTile(
            onClick = onDelete,
            zooms = false,
            modifier = Modifier.height(48.dp),
            shape = rowShape,
        ) { focused ->
            Icon(
                imageVector = AppIcons.Trash,
                contentDescription = stringResource(R.string.shortcuts_delete),
                tint = if (focused) {
                    MaterialTheme.colorScheme.inverseOnSurface
                } else {
                    MaterialTheme.colorScheme.error
                },
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .size(18.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddShortcutDialog(
    state: ShortcutsState,
    onIntent: (ShortcutsIntent) -> Unit,
) {
    val spec = LocalThemeVisualSpec.current
    val initialFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { initialFocus.requestFocus() }
    }

    Dialog(onDismissRequest = { onIntent(ShortcutsIntent.AddDismissed) }) {
        StyledPanel(
            modifier = Modifier
                .widthIn(min = 360.dp, max = 480.dp)
                .fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.shortcuts_dialog_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Text(
                    text = stringResource(R.string.shortcuts_kind),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ShortcutKind.entries.forEachIndexed { index, kind ->
                        ShortcutChip(
                            label = stringResource(kind.labelResource()),
                            selected = state.draftKind == kind,
                            onClick = { onIntent(ShortcutsIntent.DraftKindSelected(kind)) },
                            modifier = if (index == 0) Modifier.focusRequester(initialFocus) else Modifier,
                        )
                    }
                }

                OutlinedTextField(
                    value = state.draftLabel,
                    onValueChange = { onIntent(ShortcutsIntent.DraftLabelChanged(it)) },
                    singleLine = true,
                    label = { Text(stringResource(R.string.shortcuts_label)) },
                    placeholder = { Text(stringResource(R.string.shortcuts_label_hint)) },
                    shape = RoundedCornerShape(minOf(spec.cornerDp, 12).dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = state.draftTarget,
                    onValueChange = { onIntent(ShortcutsIntent.DraftTargetChanged(it)) },
                    singleLine = true,
                    label = { Text(stringResource(R.string.shortcuts_target)) },
                    placeholder = { Text(stringResource(state.draftKind.hintResource())) },
                    shape = RoundedCornerShape(minOf(spec.cornerDp, 12).dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                Text(
                    text = stringResource(R.string.shortcuts_category),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ShortcutCategories.forEach { category ->
                        ShortcutChip(
                            label = stringResource(category.labelResource()),
                            selected = state.draftCategory == category,
                            onClick = { onIntent(ShortcutsIntent.DraftCategorySelected(category)) },
                        )
                    }
                }

                Spacer(Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DialogButton(
                        label = stringResource(R.string.shortcuts_cancel),
                        onClick = { onIntent(ShortcutsIntent.AddDismissed) },
                        modifier = Modifier.weight(1f),
                    )
                    DialogButton(
                        label = stringResource(R.string.shortcuts_save),
                        enabled = state.canSave,
                        selected = state.canSave,
                        onClick = { onIntent(ShortcutsIntent.SaveClicked) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun ShortcutChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spec = LocalThemeVisualSpec.current
    FocusableTile(
        onClick = onClick,
        selected = selected,
        modifier = modifier.height(28.dp),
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
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp),
        )
    }
}

@Composable
private fun DialogButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
) {
    val spec = LocalThemeVisualSpec.current
    FocusableTile(
        onClick = { if (enabled) onClick() },
        selected = selected,
        zooms = false,
        modifier = modifier.height(36.dp),
        shape = RoundedCornerShape(minOf(spec.cornerDp, 12).dp),
    ) { focused ->
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = when {
                !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                focused -> MaterialTheme.colorScheme.inverseOnSurface
                selected -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurface
            },
        )
    }
}

private fun ShortcutKind.icon() = when (this) {
    ShortcutKind.URL, ShortcutKind.DEEP_LINK -> AppIcons.Link
    ShortcutKind.TV_INPUT -> AppIcons.TvInput
}

private fun ShortcutKind.labelResource(): Int = when (this) {
    ShortcutKind.URL -> R.string.shortcuts_kind_url
    ShortcutKind.DEEP_LINK -> R.string.shortcuts_kind_deep_link
    ShortcutKind.TV_INPUT -> R.string.shortcuts_kind_tv_input
}

private fun ShortcutKind.hintResource(): Int = when (this) {
    ShortcutKind.URL -> R.string.shortcuts_target_hint_url
    ShortcutKind.DEEP_LINK -> R.string.shortcuts_target_hint_deep_link
    ShortcutKind.TV_INPUT -> R.string.shortcuts_target_hint_tv_input
}

private fun Category.labelResource(): Int = when (this) {
    Category.ALL -> R.string.shortcuts_cat_other
    Category.TV -> R.string.shortcuts_cat_tv
    Category.GAMES -> R.string.shortcuts_cat_games
    Category.MEDIA -> R.string.shortcuts_cat_media
    Category.OTHER -> R.string.shortcuts_cat_other
}

package dev.nyawit.feature.settings.pictures

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.nyawit.core.ui.designsystem.AppIcons
import dev.nyawit.core.ui.designsystem.FocusableTile
import dev.nyawit.core.ui.designsystem.LocalThemeVisualSpec
import dev.nyawit.core.ui.designsystem.StyledPanel
import dev.nyawit.domain.appearance.Appearance
import dev.nyawit.domain.pictures.WallpaperPreset
import dev.nyawit.feature.settings.R
import kotlinx.coroutines.launch

private val SlideshowIntervals = listOf(0, 1, 5, 15, 30)

/** Wallpaper picker, slideshow, built-in presets, background dim & blur, and idle ambient clock timer. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WallpaperScreen(
    state: WallpaperState,
    onIntent: (WallpaperIntent) -> Unit,
    listFolderImages: suspend (String) -> List<String> = { emptyList() },
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    var pickerNotice by remember { mutableStateOf<Int?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            pickerNotice = null
            onIntent(WallpaperIntent.PictureChosen(it.toString()))
        }
    }
    val fallbackPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            pickerNotice = null
            onIntent(WallpaperIntent.PictureChosen(it.toString()))
        }
    }
    val multiPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) {
            pickerNotice = null
            onIntent(WallpaperIntent.SlideshowPhotosAdded(uris.map { it.toString() }))
        }
    }
    val fallbackMultiPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        if (uris.isNotEmpty()) {
            pickerNotice = null
            onIntent(WallpaperIntent.SlideshowPhotosAdded(uris.map { it.toString() }))
        }
    }
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { treeUri ->
        if (treeUri != null) {
            scope.launch {
                val images = runCatching { listFolderImages(treeUri.toString()) }.getOrDefault(emptyList())
                if (images.isNotEmpty()) {
                    pickerNotice = null
                    onIntent(WallpaperIntent.SlideshowPhotosAdded(images))
                }
            }
        }
    }

    fun launchSingleImagePicker() {
        pickerNotice = null
        val opened = runCatching { picker.launch(arrayOf("image/*")) }.isSuccess ||
            runCatching { fallbackPicker.launch("image/*") }.isSuccess
        if (!opened) {
            pickerNotice = R.string.wallpaper_no_picker
        }
    }

    fun launchMultiImagePicker() {
        pickerNotice = null
        val opened = runCatching { multiPicker.launch(arrayOf("image/*")) }.isSuccess ||
            runCatching { fallbackMultiPicker.launch("image/*") }.isSuccess
        if (!opened) {
            pickerNotice = R.string.wallpaper_no_picker
        }
    }

    fun launchFolderPicker() {
        pickerNotice = null
        if (runCatching { folderPicker.launch(null) }.isFailure) {
            pickerNotice = R.string.wallpaper_no_folder_picker
        }
    }
    val chooseFocus = remember { FocusRequester() }
    var hadUri by remember { mutableStateOf(state.uri != null) }
    LaunchedEffect(state.uri) {
        if (hadUri && state.uri == null) {
            runCatching { chooseFocus.requestFocus() }
        }
        hadUri = state.uri != null
    }

    val activePreset = WallpaperPreset.fromUri(state.uri)
    val statusText = when {
        activePreset != null -> stringResource(R.string.wallpaper_preset_active, stringResource(activePreset.labelResource()))
        state.uri != null -> stringResource(R.string.wallpaper_chosen)
        else -> stringResource(R.string.wallpaper_none)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(R.string.wallpaper_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )

        StyledPanel(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = AppIcons.Wallpaper,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ActionRow(
                label = stringResource(R.string.wallpaper_choose),
                onClick = ::launchSingleImagePicker,
                modifier = Modifier.weight(1f).focusRequester(chooseFocus),
            )
            if (state.uri != null) {
                ActionRow(
                    label = stringResource(R.string.wallpaper_clear),
                    onClick = {
                        pickerNotice = null
                        onIntent(WallpaperIntent.PictureCleared)
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        pickerNotice?.let { noticeRes ->
            StyledPanel(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(noticeRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = stringResource(R.string.wallpaper_presets),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                WallpaperPreset.entries.forEach { preset ->
                    CompactChip(
                        label = stringResource(preset.labelResource()),
                        selected = activePreset == preset,
                        onClick = { onIntent(WallpaperIntent.PictureChosen(preset.uri)) },
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = stringResource(R.string.wallpaper_dim, state.appearance.backgroundDim),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                val fraction = (state.appearance.backgroundDim.coerceIn(0, 100) / 100f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.primary),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ActionRow(
                    label = stringResource(R.string.wallpaper_less_dim),
                    onClick = { onIntent(WallpaperIntent.DimDown) },
                    modifier = Modifier.weight(1f),
                )
                ActionRow(
                    label = stringResource(R.string.wallpaper_more_dim),
                    onClick = { onIntent(WallpaperIntent.DimUp) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = stringResource(R.string.wallpaper_blur, state.appearance.wallpaperBlurDp),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Appearance.BlurLevels.forEach { blur ->
                    CompactChip(
                        label = if (blur == 0) {
                            stringResource(R.string.wallpaper_off)
                        } else {
                            stringResource(R.string.wallpaper_blur_dp, blur)
                        },
                        selected = state.appearance.wallpaperBlurDp == blur,
                        onClick = { onIntent(WallpaperIntent.BlurSelected(blur)) },
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = stringResource(R.string.wallpaper_ambient),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Appearance.AmbientTimeouts.forEach { mins ->
                    CompactChip(
                        label = if (mins == 0) {
                            stringResource(R.string.wallpaper_off)
                        } else {
                            stringResource(R.string.wallpaper_ambient_mins, mins)
                        },
                        selected = state.appearance.ambientAfterMinutes == mins,
                        onClick = { onIntent(WallpaperIntent.AmbientSelected(mins)) },
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = stringResource(R.string.wallpaper_slideshow),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SlideshowIntervals.forEach { mins ->
                    CompactChip(
                        label = if (mins == 0) {
                            stringResource(R.string.wallpaper_off)
                        } else {
                            stringResource(R.string.wallpaper_ambient_mins, mins)
                        },
                        selected = state.slideshowIntervalMinutes == mins,
                        onClick = { onIntent(WallpaperIntent.SlideshowIntervalSelected(mins)) },
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ActionRow(
                    label = stringResource(R.string.wallpaper_slideshow_add_photos),
                    onClick = ::launchMultiImagePicker,
                    modifier = Modifier.weight(1f),
                )
                ActionRow(
                    label = stringResource(R.string.wallpaper_slideshow_pick_folder),
                    onClick = ::launchFolderPicker,
                    modifier = Modifier.weight(1f),
                )
            }
            if (state.slideshowUris.isNotEmpty() || state.slideshowIntervalMinutes > 0) {
                ActionRow(
                    label = stringResource(R.string.wallpaper_slideshow_clear),
                    onClick = { onIntent(WallpaperIntent.SlideshowCleared) },
                )
            }
            Text(
                text = if (state.slideshowUris.isEmpty()) {
                    stringResource(R.string.wallpaper_slideshow_empty)
                } else {
                    stringResource(R.string.wallpaper_slideshow_count, state.slideshowUris.size)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            state.slideshowUris.forEach { uri ->
                key(uri) {
                    SlideshowUriRow(
                        uri = uri,
                        onRemove = { onIntent(WallpaperIntent.SlideshowPhotoRemoved(uri)) },
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))
    }
}

@Composable
private fun SlideshowUriRow(
    uri: String,
    onRemove: () -> Unit,
) {
    val spec = LocalThemeVisualSpec.current
    val displayName = remember(uri) {
        val decoded = Uri.decode(uri)
        decoded.substringAfterLast('/').substringAfterLast(':').ifBlank { uri }
    }
    FocusableTile(
        onClick = onRemove,
        zooms = false,
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp),
        shape = RoundedCornerShape(minOf(spec.cornerDp, 10).dp),
    ) { focused ->
        val contentColor = if (focused) {
            MaterialTheme.colorScheme.inverseOnSurface
        } else {
            MaterialTheme.colorScheme.onSurface
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = displayName,
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = AppIcons.Trash,
                contentDescription = stringResource(R.string.wallpaper_slideshow_remove),
                tint = contentColor,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

@Composable
private fun ActionRow(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spec = LocalThemeVisualSpec.current
    FocusableTile(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(36.dp),
        shape = RoundedCornerShape(minOf(spec.cornerDp, 12).dp),
    ) { focused ->
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (focused) {
                MaterialTheme.colorScheme.inverseOnSurface
            } else {
                MaterialTheme.colorScheme.onSurface
            },
        )
    }
}

@Composable
private fun CompactChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val spec = LocalThemeVisualSpec.current
    FocusableTile(
        onClick = onClick,
        selected = selected,
        modifier = Modifier.height(28.dp),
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

private fun WallpaperPreset.labelResource(): Int = when (this) {
    WallpaperPreset.AURORA -> R.string.wallpaper_preset_aurora
    WallpaperPreset.MIDNIGHT -> R.string.wallpaper_preset_midnight
    WallpaperPreset.HORIZON -> R.string.wallpaper_preset_horizon
    WallpaperPreset.GRID -> R.string.wallpaper_preset_grid
}

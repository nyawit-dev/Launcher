package dev.nyawit.feature.settings

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.nyawit.core.ui.designsystem.AppIcons
import dev.nyawit.core.ui.designsystem.FocusableTile
import dev.nyawit.core.ui.designsystem.LocalThemeVisualSpec
import dev.nyawit.core.ui.designsystem.StyledPanel
import dev.nyawit.core.ui.designsystem.ThemeBackdrop

/**
 * Two-pane TV Settings Hub:
 * - Left navigation rail wrapped in a [focusGroup] + [focusRestorer] so returning from the right
 *   pane always lands back on the active category without accidentally switching pages.
 * - Right detail pane wrapped in [StyledPanel] whose surface updates independently of its content,
 *   so changing [ThemeStyle] never unmounts controls or drops focus.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun SettingsScreen(
    initialEntry: SettingsEntry = SettingsEntry.APPEARANCE,
    detailContent: @Composable (SettingsEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selected by rememberSaveable { mutableStateOf(initialEntry) }
    var initialFocusRequested by remember { mutableStateOf(false) }
    var detailHasFocus by remember { mutableStateOf(false) }
    val spec = LocalThemeVisualSpec.current
    val focusManager = LocalFocusManager.current
    val railFocusRequesters = remember { SettingsEntry.entries.associateWith { FocusRequester() } }

    LaunchedEffect(Unit) {
        if (!initialFocusRequested) {
            initialFocusRequested = true
            runCatching { railFocusRequesters[selected]?.requestFocus() }
        }
    }

    BackHandler(enabled = detailHasFocus) {
        runCatching { railFocusRequesters[selected]?.requestFocus() }
    }

    Box(modifier = modifier.fillMaxSize()) {
        ThemeBackdrop()

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StyledPanel(
                modifier = Modifier
                    .width(196.dp)
                    .fillMaxHeight(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp)
                        .verticalScroll(rememberScrollState())
                        .focusRestorer(railFocusRequesters.getValue(selected))
                        .focusGroup(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.settings_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(2.dp))

                    SettingsEntry.entries.forEach { entry ->
                        val isSelected = selected == entry
                        key(entry) {
                            FocusableTile(
                                onClick = {
                                    selected = entry
                                    focusManager.moveFocus(FocusDirection.Right)
                                },
                                onFocused = { focused -> if (focused) selected = entry },
                                selected = isSelected,
                                zooms = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp)
                                    .focusRequester(railFocusRequesters.getValue(entry)),
                                shape = RoundedCornerShape(minOf(spec.cornerDp, 12).dp),
                            ) { focused ->
                                val titleColor = when {
                                    focused -> MaterialTheme.colorScheme.inverseOnSurface
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                                val subColor = when {
                                    focused -> MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.8f)
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = entry.icon(),
                                        contentDescription = null,
                                        tint = titleColor,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stringResource(entry.title),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = titleColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = stringResource(entry.summary),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = subColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            StyledPanel(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .onFocusChanged { detailHasFocus = it.hasFocus }
                    .focusProperties {
                        onExit = {
                            if (requestedFocusDirection == FocusDirection.Left) {
                                cancelFocusChange()
                                runCatching { railFocusRequesters[selected]?.requestFocus() }
                            }
                        }
                    },
            ) {
                Box(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                    AnimatedContent(
                        targetState = selected,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(120)) togetherWith
                                fadeOut(animationSpec = tween(120))
                        },
                        label = "settingsDetail",
                    ) { entry ->
                        detailContent(entry)
                    }
                }
            }
        }
    }
}

private val SettingsEntry.title: Int
    get() = when (this) {
        SettingsEntry.APPEARANCE -> R.string.settings_appearance
        SettingsEntry.DEFAULT_LAUNCHER -> R.string.settings_default_launcher
        SettingsEntry.HIDE_APPS -> R.string.settings_hide_apps
        SettingsEntry.WALLPAPER -> R.string.settings_wallpaper
        SettingsEntry.SHORTCUTS -> R.string.settings_shortcuts
        SettingsEntry.PARENTAL -> R.string.settings_parental
        SettingsEntry.WIDGETS -> R.string.settings_widgets
        SettingsEntry.COMPANION -> R.string.settings_companion
        SettingsEntry.SEARCH -> R.string.settings_search
        SettingsEntry.AUTO_START -> R.string.settings_auto_start
        SettingsEntry.BACKUP -> R.string.settings_backup
        SettingsEntry.ABOUT -> R.string.settings_about
    }

private val SettingsEntry.summary: Int
    get() = when (this) {
        SettingsEntry.APPEARANCE -> R.string.settings_appearance_summary
        SettingsEntry.DEFAULT_LAUNCHER -> R.string.settings_default_launcher_summary
        SettingsEntry.HIDE_APPS -> R.string.settings_hide_apps_summary
        SettingsEntry.WALLPAPER -> R.string.settings_wallpaper_summary
        SettingsEntry.SHORTCUTS -> R.string.settings_shortcuts_summary
        SettingsEntry.PARENTAL -> R.string.settings_parental_summary
        SettingsEntry.WIDGETS -> R.string.settings_widgets_summary
        SettingsEntry.COMPANION -> R.string.settings_companion_summary
        SettingsEntry.SEARCH -> R.string.settings_search_summary
        SettingsEntry.AUTO_START -> R.string.settings_auto_start_summary
        SettingsEntry.BACKUP -> R.string.settings_backup_summary
        SettingsEntry.ABOUT -> R.string.settings_about_summary
    }

private fun SettingsEntry.icon() = when (this) {
    SettingsEntry.APPEARANCE -> AppIcons.Palette
    SettingsEntry.DEFAULT_LAUNCHER -> AppIcons.Home
    SettingsEntry.HIDE_APPS -> AppIcons.EyeOff
    SettingsEntry.WALLPAPER -> AppIcons.Wallpaper
    SettingsEntry.SHORTCUTS -> AppIcons.Link
    SettingsEntry.PARENTAL -> AppIcons.Lock
    SettingsEntry.WIDGETS -> AppIcons.Cloud
    SettingsEntry.COMPANION -> AppIcons.Globe
    SettingsEntry.SEARCH -> AppIcons.Search
    SettingsEntry.AUTO_START -> AppIcons.Power
    SettingsEntry.BACKUP -> AppIcons.Backup
    SettingsEntry.ABOUT -> AppIcons.Info
}

package dev.nyawit.feature.settings

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import dev.nyawit.core.ui.designsystem.AppIconBadge
import dev.nyawit.core.ui.designsystem.AppIcons
import dev.nyawit.core.ui.designsystem.FocusableTile
import dev.nyawit.core.ui.designsystem.LocalThemeVisualSpec
import dev.nyawit.core.ui.designsystem.StyledPanel
import dev.nyawit.core.ui.designsystem.TvList
import dev.nyawit.core.ui.designsystem.rememberAppIcon
import dev.nyawit.domain.apps.InstalledApp

/** Chooses the app opened once after boot, or none, and checks overlay permission on Android 10+. */
@Composable
fun AutoStartScreen(
    state: AutoStartState,
    onIntent: (AutoStartIntent) -> Unit,
    loadAppIcon: suspend (String, String) -> Bitmap? = { _, _ -> null },
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var overlayGranted by remember { mutableStateOf(hasOverlayPermission(context)) }
    val overlayLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        overlayGranted = hasOverlayPermission(context)
    }

    LifecycleStartEffect(context) {
        overlayGranted = hasOverlayPermission(context)
        onStopOrDispose {}
    }

    val choices = remember(state.apps) { listOf<InstalledApp?>(null) + state.apps }
    val spec = LocalThemeVisualSpec.current

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(R.string.auto_start_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )

        StyledPanel(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.auto_start_overlay_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(spec.chipCornerDp.dp))
                            .background(
                                if (overlayGranted) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                            )
                            .padding(horizontal = 10.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = stringResource(
                                if (overlayGranted) {
                                    R.string.auto_start_overlay_granted
                                } else {
                                    R.string.auto_start_overlay_missing
                                },
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (overlayGranted) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }

                if (!overlayGranted) {
                    Text(
                        text = stringResource(R.string.auto_start_overlay_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FocusableTile(
                        onClick = {
                            for (intent in overlayPermissionIntents(context)) {
                                if (runCatching { overlayLauncher.launch(intent) }.isSuccess) break
                            }
                        },
                        zooms = false,
                        modifier = Modifier.height(34.dp),
                        shape = RoundedCornerShape(minOf(spec.cornerDp, 12).dp),
                    ) { focused ->
                        Text(
                            text = stringResource(R.string.auto_start_overlay_allow),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (focused) {
                                MaterialTheme.colorScheme.inverseOnSurface
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.padding(horizontal = 12.dp),
                        )
                    }
                }
            }
        }

        TvList(
            items = choices,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            rowHeight = 42.dp,
            requestFocusOnStart = false,
            onClick = { app -> onIntent(AutoStartIntent.AppSelected(app?.packageName)) },
        ) { app, focused ->
            val selected = state.chosen == app?.packageName
            val icon = if (app != null) rememberAppIcon(app.packageName, app.activityName, loadAppIcon) else null

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (app != null) {
                    AppIconBadge(
                        label = app.label,
                        iconBitmap = icon,
                        focused = focused,
                        size = 26.dp,
                    )
                } else {
                    Icon(
                        imageVector = AppIcons.Power,
                        contentDescription = null,
                        tint = if (focused) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app?.label ?: stringResource(R.string.auto_start_none),
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (focused) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (app != null) {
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
                }

                    if (selected) {
                    Icon(
                        imageVector = AppIcons.Check,
                        contentDescription = null,
                        tint = if (focused) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

private fun hasOverlayPermission(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.M ||
        runCatching { Settings.canDrawOverlays(context) }.getOrDefault(false)

private fun overlayPermissionIntents(context: Context): List<Intent> = buildList {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        add(
            Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context.packageName}"),
            ),
        )
        add(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION))
    }
    add(Intent(Settings.ACTION_SETTINGS))
}

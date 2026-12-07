package dev.nyawit.feature.settings.hideapps

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.nyawit.core.ui.designsystem.AppIconBadge
import dev.nyawit.core.ui.designsystem.LocalThemeVisualSpec
import dev.nyawit.core.ui.designsystem.TvList
import dev.nyawit.core.ui.designsystem.rememberAppIcon
import dev.nyawit.feature.settings.R

/** Every installed app, with whether the home screen hides it; OK toggles it. */
@Composable
fun HideAppsScreen(
    state: HideAppsState,
    onIntent: (HideAppsIntent) -> Unit,
    loadAppIcon: suspend (String, String) -> Bitmap? = { _, _ -> null },
    modifier: Modifier = Modifier,
) {
    val spec = LocalThemeVisualSpec.current

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(R.string.hide_apps_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )

        TvList(
            items = state.apps,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            rowHeight = 42.dp,
            requestFocusOnStart = false,
            onClick = { app -> onIntent(HideAppsIntent.Toggled(app.key)) },
        ) { app, focused ->
            val hidden = app.key in state.hidden
            val icon = rememberAppIcon(app.packageName, app.activityName, loadAppIcon)
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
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
                                hidden -> MaterialTheme.colorScheme.errorContainer
                                else -> MaterialTheme.colorScheme.primaryContainer
                            },
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = stringResource(if (hidden) R.string.hide_apps_hidden else R.string.hide_apps_shown),
                        style = MaterialTheme.typography.labelLarge,
                        color = when {
                            focused -> MaterialTheme.colorScheme.onPrimary
                            hidden -> MaterialTheme.colorScheme.onErrorContainer
                            else -> MaterialTheme.colorScheme.onPrimaryContainer
                        },
                    )
                }
            }
        }
    }
}

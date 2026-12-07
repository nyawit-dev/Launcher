package dev.nyawit.feature.settings

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.nyawit.core.ui.designsystem.AppIconBadge
import dev.nyawit.core.ui.designsystem.AppIcons
import dev.nyawit.core.ui.designsystem.TvList
import dev.nyawit.core.ui.designsystem.rememberAppIcon
import dev.nyawit.domain.apps.InstalledApp

/** Chooses the app opened once after boot, or none. */
@Composable
fun AutoStartScreen(
    state: AutoStartState,
    onIntent: (AutoStartIntent) -> Unit,
    loadAppIcon: suspend (String, String) -> Bitmap? = { _, _ -> null },
    modifier: Modifier = Modifier,
) {
    val choices = remember(state.apps) { listOf<InstalledApp?>(null) + state.apps }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(R.string.auto_start_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )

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

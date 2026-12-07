package dev.nyawit.feature.settings

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.nyawit.core.ui.designsystem.AppIconBadge
import dev.nyawit.core.ui.designsystem.FocusableTile
import dev.nyawit.core.ui.designsystem.LocalThemeVisualSpec
import dev.nyawit.core.ui.designsystem.ThemeBackdrop
import dev.nyawit.core.ui.designsystem.TvList
import dev.nyawit.core.ui.designsystem.rememberAppIcon

private enum class SearchFilter { ALL, TV_ONLY, OTHER_ONLY }

/** Searches the installed apps as the query is typed; OK on a result opens it. */
@Composable
fun SearchScreen(
    state: SearchState,
    onIntent: (SearchIntent) -> Unit,
    loadAppIcon: suspend (String, String) -> Bitmap? = { _, _ -> null },
    fullScreen: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val field = remember { FocusRequester() }
    LaunchedEffect(fullScreen) {
        if (fullScreen) runCatching { field.requestFocus() }
    }

    var filter by remember { mutableStateOf(SearchFilter.ALL) }
    val filtered = remember(state.results, filter) {
        when (filter) {
            SearchFilter.ALL -> state.results
            SearchFilter.TV_ONLY -> state.results.filter { it.tvApp }
            SearchFilter.OTHER_ONLY -> state.results.filter { !it.tvApp }
        }
    }
    val spec = LocalThemeVisualSpec.current

    Box(modifier = modifier.fillMaxSize()) {
        if (fullScreen) ThemeBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (fullScreen) Modifier.padding(horizontal = 24.dp, vertical = 16.dp) else Modifier,
                ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.search_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            OutlinedTextField(
                value = state.query,
                onValueChange = { onIntent(SearchIntent.QueryChanged(it)) },
                singleLine = true,
                placeholder = { Text(stringResource(R.string.search_hint)) },
                shape = RoundedCornerShape(minOf(spec.cornerDp, 16).dp),
                modifier = Modifier.fillMaxWidth().focusRequester(field),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(stringResource(R.string.search_filter_all), filter == SearchFilter.ALL) {
                    filter = SearchFilter.ALL
                }
                FilterChip(stringResource(R.string.search_filter_tv), filter == SearchFilter.TV_ONLY) {
                    filter = SearchFilter.TV_ONLY
                }
                FilterChip(stringResource(R.string.search_filter_other), filter == SearchFilter.OTHER_ONLY) {
                    filter = SearchFilter.OTHER_ONLY
                }
            }

            Spacer(Modifier.height(2.dp))

            if (filtered.isEmpty()) {
                Text(
                    text = stringResource(R.string.search_no_results),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            TvList(
                items = filtered,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                rowHeight = 42.dp,
                requestFocusOnStart = false,
                onClick = { app -> onIntent(SearchIntent.AppClicked(app.key)) },
            ) { app, focused ->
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
                            color = if (focused) {
                                MaterialTheme.colorScheme.inverseOnSurface
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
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
                }
            }
        }
    }
}

@Composable
private fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val spec = LocalThemeVisualSpec.current
    FocusableTile(
        onClick = onClick,
        selected = selected,
        modifier = Modifier.height(28.dp),
        shape = RoundedCornerShape(spec.chipCornerDp.dp),
    ) { focused ->
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = when {
                focused -> MaterialTheme.colorScheme.inverseOnSurface
                selected -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.padding(horizontal = 10.dp),
        )
    }
}

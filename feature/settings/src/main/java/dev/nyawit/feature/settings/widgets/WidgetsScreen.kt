package dev.nyawit.feature.settings.widgets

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.nyawit.core.ui.designsystem.AppIcons
import dev.nyawit.core.ui.designsystem.FocusableTile
import dev.nyawit.core.ui.designsystem.LocalThemeVisualSpec
import dev.nyawit.core.ui.designsystem.StyledPanel
import dev.nyawit.domain.media.NowPlayingInfo
import dev.nyawit.domain.weather.WeatherCondition
import dev.nyawit.domain.weather.WeatherInfo
import dev.nyawit.domain.weather.WeatherLocation
import dev.nyawit.feature.settings.R
import kotlin.math.roundToInt

/** Configures the home screen Weather widget and Now Playing media card. */
@Composable
fun WidgetsScreen(
    state: WidgetsState,
    onIntent: (WidgetsIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.widgets_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )

        WeatherSection(state = state, onIntent = onIntent)

        MediaSection(state = state, onIntent = onIntent)
    }
}

@Composable
private fun WeatherSection(
    state: WidgetsState,
    onIntent: (WidgetsIntent) -> Unit,
) {
    val spec = LocalThemeVisualSpec.current
    val hasLocation = state.weatherConfig.latitude != null && state.weatherConfig.longitude != null

    StyledPanel(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = AppIcons.Cloud,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.widgets_weather_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                ActionButton(
                    label = stringResource(
                        if (state.weatherConfig.enabled) {
                            R.string.widgets_weather_on
                        } else {
                            R.string.widgets_weather_off
                        },
                    ),
                    selected = state.weatherConfig.enabled,
                    onClick = { onIntent(WidgetsIntent.ToggleWeatherClicked) },
                )
            }

            CurrentWeatherRow(
                cityName = state.weatherConfig.cityName,
                weatherInfo = state.weatherInfo,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = state.cityQuery,
                    onValueChange = { onIntent(WidgetsIntent.CityQueryChanged(it)) },
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.widgets_weather_city_hint)) },
                    shape = RoundedCornerShape(minOf(spec.cornerDp, 12).dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = { onIntent(WidgetsIntent.SearchCityClicked) },
                    ),
                    modifier = Modifier.weight(1f),
                )

                ActionButton(
                    label = stringResource(
                        if (state.searchingCity) {
                            R.string.widgets_weather_searching
                        } else {
                            R.string.widgets_weather_search
                        },
                    ),
                    enabled = state.cityQuery.isNotBlank() && !state.searchingCity,
                    onClick = { onIntent(WidgetsIntent.SearchCityClicked) },
                )
            }

            if (state.searchingCity) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            } else if (state.searchError) {
                Text(
                    text = stringResource(R.string.widgets_weather_search_error),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            } else if (state.searchResults.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.searchResults.forEach { location ->
                        SearchResultTile(
                            location = location,
                            onClick = { onIntent(WidgetsIntent.LocationSelected(location)) },
                        )
                    }
                }
            } else if (state.hasSearched) {
                Text(
                    text = stringResource(R.string.widgets_weather_no_results),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                ActionButton(
                    label = stringResource(
                        if (state.refreshingWeather) {
                            R.string.widgets_weather_refreshing
                        } else {
                            R.string.widgets_weather_refresh
                        },
                    ),
                    enabled = hasLocation && !state.refreshingWeather,
                    onClick = { onIntent(WidgetsIntent.RefreshWeatherClicked) },
                )
            }
        }
    }
}

@Composable
private fun CurrentWeatherRow(
    cityName: String,
    weatherInfo: WeatherInfo?,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = if (cityName.isNotBlank()) {
                stringResource(R.string.widgets_weather_selected_city, cityName)
            } else {
                stringResource(R.string.widgets_weather_no_city)
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (weatherInfo != null) {
            val conditionLabel = stringResource(weatherInfo.condition.labelResource())
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = if (weatherInfo.condition == WeatherCondition.CLEAR) {
                        AppIcons.Sun
                    } else {
                        AppIcons.Cloud
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = stringResource(
                        R.string.widgets_weather_current,
                        weatherInfo.temperatureC.roundToInt(),
                        conditionLabel,
                        weatherInfo.locationName,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun SearchResultTile(
    location: WeatherLocation,
    onClick: () -> Unit,
) {
    val spec = LocalThemeVisualSpec.current
    val label = if (location.country.isNotBlank()) {
        "${location.name}, ${location.country}"
    } else {
        location.name
    }

    FocusableTile(
        onClick = onClick,
        zooms = false,
        modifier = Modifier
            .fillMaxWidth()
            .height(38.dp),
        shape = RoundedCornerShape(minOf(spec.cornerDp, 10).dp),
    ) { focused ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = if (focused) {
                    MaterialTheme.colorScheme.inverseOnSurface
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "%.2f, %.2f".format(location.latitude, location.longitude),
                style = MaterialTheme.typography.bodyMedium,
                color = if (focused) {
                    MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.75f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }
}

@Composable
private fun MediaSection(
    state: WidgetsState,
    onIntent: (WidgetsIntent) -> Unit,
) {
    val spec = LocalThemeVisualSpec.current
    val granted = state.notificationAccessGranted

    StyledPanel(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = AppIcons.Music,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.widgets_media_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(spec.chipCornerDp.dp))
                        .background(
                            if (granted) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.errorContainer
                            },
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = stringResource(
                            if (granted) {
                                R.string.widgets_media_access_granted
                            } else {
                                R.string.widgets_media_access_not_granted
                            },
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (granted) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onErrorContainer
                        },
                    )
                }
            }

            if (!granted) {
                Text(
                    text = stringResource(R.string.widgets_media_access_hint),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                NowPlayingPreview(info = state.nowPlaying)
            }

            ActionButton(
                label = stringResource(R.string.widgets_media_open_settings),
                onClick = { onIntent(WidgetsIntent.OpenNotificationAccessClicked) },
            )
        }
    }
}

@Composable
private fun NowPlayingPreview(info: NowPlayingInfo?) {
    if (info == null) {
        Text(
            text = stringResource(R.string.widgets_media_nothing_playing),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = info.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        val subtitle = buildString {
            if (info.artist.isNotBlank()) {
                append(info.artist)
                append(" · ")
            }
            append(
                stringResource(
                    if (info.isPlaying) R.string.widgets_media_playing else R.string.widgets_media_paused,
                ),
            )
        }
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
) {
    val spec = LocalThemeVisualSpec.current
    FocusableTile(
        onClick = { if (enabled) onClick() },
        selected = selected,
        zooms = false,
        modifier = modifier.height(34.dp),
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
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp),
        )
    }
}

private fun WeatherCondition.labelResource(): Int = when (this) {
    WeatherCondition.CLEAR -> R.string.widgets_weather_condition_clear
    WeatherCondition.CLOUDY -> R.string.widgets_weather_condition_cloudy
    WeatherCondition.FOG -> R.string.widgets_weather_condition_fog
    WeatherCondition.RAIN -> R.string.widgets_weather_condition_rain
    WeatherCondition.STORM -> R.string.widgets_weather_condition_storm
    WeatherCondition.SNOW -> R.string.widgets_weather_condition_snow
}

package dev.nyawit.feature.settings.widgets

import androidx.compose.runtime.Immutable
import dev.nyawit.core.ui.mvi.UiEffect
import dev.nyawit.core.ui.mvi.UiIntent
import dev.nyawit.core.ui.mvi.UiState
import dev.nyawit.domain.media.NowPlayingInfo
import dev.nyawit.domain.weather.WeatherInfo
import dev.nyawit.domain.weather.WeatherLocation
import dev.nyawit.domain.weather.WeatherSettingsConfig

@Immutable
data class WidgetsState(
    val weatherConfig: WeatherSettingsConfig = WeatherSettingsConfig(),
    val weatherInfo: WeatherInfo? = null,
    val cityQuery: String = "",
    val searchingCity: Boolean = false,
    val searchResults: List<WeatherLocation> = emptyList(),
    val hasSearched: Boolean = false,
    val searchError: Boolean = false,
    val refreshingWeather: Boolean = false,
    val notificationAccessGranted: Boolean = false,
    val nowPlaying: NowPlayingInfo? = null,
) : UiState

sealed interface WidgetsIntent : UiIntent {
    data object Started : WidgetsIntent
    data object Stopped : WidgetsIntent
    data class WeatherConfigLoaded(val config: WeatherSettingsConfig) : WidgetsIntent
    data class WeatherInfoLoaded(val info: WeatherInfo?) : WidgetsIntent
    data object ToggleWeatherClicked : WidgetsIntent
    data class CityQueryChanged(val query: String) : WidgetsIntent
    data object SearchCityClicked : WidgetsIntent
    data class CitySearchCompleted(val results: List<WeatherLocation>) : WidgetsIntent
    data object CitySearchFailed : WidgetsIntent
    data class LocationSelected(val location: WeatherLocation) : WidgetsIntent
    data object RefreshWeatherClicked : WidgetsIntent
    data object RefreshWeatherFinished : WidgetsIntent
    data class NotificationAccessUpdated(val granted: Boolean) : WidgetsIntent
    data class NowPlayingUpdated(val info: NowPlayingInfo?) : WidgetsIntent
    data object OpenNotificationAccessClicked : WidgetsIntent
}

sealed interface WidgetsEffect : UiEffect {
    data class SaveWeatherConfig(
        val config: WeatherSettingsConfig,
        val shouldRefresh: Boolean = false,
    ) : WidgetsEffect

    data class SearchCity(val query: String) : WidgetsEffect
    data object RefreshWeather : WidgetsEffect
    data object OpenNotificationAccessSettings : WidgetsEffect
}

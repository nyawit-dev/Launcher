package dev.nyawit.feature.settings.widgets

import dev.nyawit.core.ui.mvi.Transition

/** Pure state transitions for the Weather & Now Playing widget settings screen. */
fun reduceWidgets(
    state: WidgetsState,
    intent: WidgetsIntent,
): Transition<WidgetsState, WidgetsEffect> = when (intent) {
    WidgetsIntent.Started,
    WidgetsIntent.Stopped,
    -> Transition(state)

    is WidgetsIntent.WeatherConfigLoaded -> Transition(
        state.copy(weatherConfig = intent.config),
    )

    is WidgetsIntent.WeatherInfoLoaded -> Transition(
        state.copy(weatherInfo = intent.info),
    )

    WidgetsIntent.ToggleWeatherClicked -> {
        val updated = state.weatherConfig.copy(enabled = !state.weatherConfig.enabled)
        val shouldRefresh = updated.enabled &&
            updated.latitude != null &&
            updated.longitude != null
        Transition(
            state = state.copy(weatherConfig = updated),
            effect = WidgetsEffect.SaveWeatherConfig(updated, shouldRefresh = shouldRefresh),
        )
    }

    is WidgetsIntent.CityQueryChanged -> Transition(
        state.copy(cityQuery = intent.query, searchError = false),
    )

    WidgetsIntent.SearchCityClicked -> {
        val trimmed = state.cityQuery.trim()
        if (trimmed.isEmpty() || state.searchingCity) {
            Transition(state)
        } else {
            Transition(
                state = state.copy(searchingCity = true, searchError = false),
                effect = WidgetsEffect.SearchCity(trimmed),
            )
        }
    }

    is WidgetsIntent.CitySearchCompleted -> Transition(
        state.copy(
            searchingCity = false,
            searchResults = intent.results,
            hasSearched = true,
            searchError = false,
        ),
    )

    WidgetsIntent.CitySearchFailed -> Transition(
        state.copy(
            searchingCity = false,
            searchResults = emptyList(),
            hasSearched = true,
            searchError = true,
        ),
    )

    is WidgetsIntent.LocationSelected -> {
        val updated = state.weatherConfig.copy(
            enabled = true,
            cityName = intent.location.name,
            latitude = intent.location.latitude,
            longitude = intent.location.longitude,
        )
        Transition(
            state = state.copy(
                weatherConfig = updated,
                searchResults = emptyList(),
                hasSearched = false,
                searchError = false,
                refreshingWeather = true,
            ),
            effect = WidgetsEffect.SaveWeatherConfig(updated, shouldRefresh = true),
        )
    }

    WidgetsIntent.RefreshWeatherClicked -> {
        if (state.refreshingWeather ||
            state.weatherConfig.latitude == null ||
            state.weatherConfig.longitude == null
        ) {
            Transition(state)
        } else {
            Transition(
                state = state.copy(refreshingWeather = true),
                effect = WidgetsEffect.RefreshWeather,
            )
        }
    }

    WidgetsIntent.RefreshWeatherFinished -> Transition(
        state.copy(refreshingWeather = false),
    )

    is WidgetsIntent.NotificationAccessUpdated -> Transition(
        state.copy(notificationAccessGranted = intent.granted),
    )

    is WidgetsIntent.NowPlayingUpdated -> Transition(
        state.copy(nowPlaying = intent.info),
    )

    WidgetsIntent.OpenNotificationAccessClicked -> Transition(
        state = state,
        effect = WidgetsEffect.OpenNotificationAccessSettings,
    )
}

package dev.nyawit.feature.settings.widgets

import dev.nyawit.domain.media.NowPlayingInfo
import dev.nyawit.domain.weather.WeatherInfo
import dev.nyawit.domain.weather.WeatherLocation
import dev.nyawit.domain.weather.WeatherSettingsConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetsReducerTest {

    @Test
    fun `toggle weather flips enabled and requests save without refresh when coordinates missing`() {
        val initial = WidgetsState(
            weatherConfig = WeatherSettingsConfig(enabled = false),
        )

        val enabled = reduceWidgets(initial, WidgetsIntent.ToggleWeatherClicked)
        assertTrue(enabled.state.weatherConfig.enabled)
        assertEquals(
            WidgetsEffect.SaveWeatherConfig(
                config = WeatherSettingsConfig(enabled = true),
                shouldRefresh = false,
            ),
            enabled.effect,
        )

        val disabled = reduceWidgets(enabled.state, WidgetsIntent.ToggleWeatherClicked)
        assertFalse(disabled.state.weatherConfig.enabled)
        assertEquals(
            WidgetsEffect.SaveWeatherConfig(
                config = WeatherSettingsConfig(enabled = false),
                shouldRefresh = false,
            ),
            disabled.effect,
        )
    }

    @Test
    fun `toggle weather requests refresh when turning on with saved coordinates`() {
        val initial = WidgetsState(
            weatherConfig = WeatherSettingsConfig(
                enabled = false,
                cityName = "Jakarta",
                latitude = -6.2,
                longitude = 106.8,
            ),
        )

        val result = reduceWidgets(initial, WidgetsIntent.ToggleWeatherClicked)
        assertTrue(result.state.weatherConfig.enabled)
        assertEquals(
            WidgetsEffect.SaveWeatherConfig(
                config = initial.weatherConfig.copy(enabled = true),
                shouldRefresh = true,
            ),
            result.effect,
        )
    }

    @Test
    fun `search city ignores blank query and trims valid query`() {
        val blank = reduceWidgets(
            WidgetsState(cityQuery = "   "),
            WidgetsIntent.SearchCityClicked,
        )
        assertFalse(blank.state.searchingCity)
        assertNull(blank.effect)

        val valid = reduceWidgets(
            WidgetsState(cityQuery = "  Jakarta  "),
            WidgetsIntent.SearchCityClicked,
        )
        assertTrue(valid.state.searchingCity)
        assertEquals(WidgetsEffect.SearchCity("Jakarta"), valid.effect)

        val whileSearching = reduceWidgets(valid.state, WidgetsIntent.SearchCityClicked)
        assertEquals(valid.state, whileSearching.state)
        assertNull(whileSearching.effect)
    }

    @Test
    fun `city search completion and failure update results and error flags`() {
        val jakarta = WeatherLocation("Jakarta", "Indonesia", -6.2, 106.8)
        val searching = WidgetsState(cityQuery = "Jakarta", searchingCity = true)

        val completed = reduceWidgets(searching, WidgetsIntent.CitySearchCompleted(listOf(jakarta)))
        assertFalse(completed.state.searchingCity)
        assertTrue(completed.state.hasSearched)
        assertFalse(completed.state.searchError)
        assertEquals(listOf(jakarta), completed.state.searchResults)

        val failed = reduceWidgets(searching, WidgetsIntent.CitySearchFailed)
        assertFalse(failed.state.searchingCity)
        assertTrue(failed.state.hasSearched)
        assertTrue(failed.state.searchError)
        assertTrue(failed.state.searchResults.isEmpty())
    }

    @Test
    fun `selecting location updates config enables weather clears results and triggers save with refresh`() {
        val jakarta = WeatherLocation("Jakarta", "Indonesia", -6.2, 106.8)
        val initial = WidgetsState(
            searchResults = listOf(jakarta),
            hasSearched = true,
        )

        val result = reduceWidgets(initial, WidgetsIntent.LocationSelected(jakarta))

        assertEquals(
            WeatherSettingsConfig(
                enabled = true,
                cityName = "Jakarta",
                latitude = -6.2,
                longitude = 106.8,
            ),
            result.state.weatherConfig,
        )
        assertTrue(result.state.searchResults.isEmpty())
        assertFalse(result.state.hasSearched)
        assertTrue(result.state.refreshingWeather)
        assertEquals(
            WidgetsEffect.SaveWeatherConfig(
                config = result.state.weatherConfig,
                shouldRefresh = true,
            ),
            result.effect,
        )
    }

    @Test
    fun `refresh weather requires coordinates and clears refreshing on completion`() {
        val noCoords = reduceWidgets(WidgetsState(), WidgetsIntent.RefreshWeatherClicked)
        assertFalse(noCoords.state.refreshingWeather)
        assertNull(noCoords.effect)

        val withCoords = WidgetsState(
            weatherConfig = WeatherSettingsConfig(
                enabled = true,
                cityName = "Bandung",
                latitude = -6.9,
                longitude = 107.6,
            ),
        )
        val started = reduceWidgets(withCoords, WidgetsIntent.RefreshWeatherClicked)
        assertTrue(started.state.refreshingWeather)
        assertEquals(WidgetsEffect.RefreshWeather, started.effect)

        val finished = reduceWidgets(started.state, WidgetsIntent.RefreshWeatherFinished)
        assertFalse(finished.state.refreshingWeather)
    }

    @Test
    fun `media and weather info updates are reflected in state`() {
        val info = WeatherInfo(temperatureC = 29.5, weatherCode = 0, locationName = "Jakarta", updatedAtMillis = 123L)
        val playing = NowPlayingInfo(title = "Song", artist = "Artist", packageName = "com.music", isPlaying = true)

        var state = reduceWidgets(WidgetsState(), WidgetsIntent.WeatherInfoLoaded(info)).state
        state = reduceWidgets(state, WidgetsIntent.NotificationAccessUpdated(true)).state
        state = reduceWidgets(state, WidgetsIntent.NowPlayingUpdated(playing)).state

        assertEquals(info, state.weatherInfo)
        assertTrue(state.notificationAccessGranted)
        assertEquals(playing, state.nowPlaying)

        val openSettings = reduceWidgets(state, WidgetsIntent.OpenNotificationAccessClicked)
        assertEquals(WidgetsEffect.OpenNotificationAccessSettings, openSettings.effect)
    }
}

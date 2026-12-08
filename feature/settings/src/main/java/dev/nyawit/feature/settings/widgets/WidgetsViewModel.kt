package dev.nyawit.feature.settings.widgets

import androidx.lifecycle.viewModelScope
import dev.nyawit.core.ui.mvi.MviViewModel
import dev.nyawit.domain.media.NowPlayingMonitor
import dev.nyawit.domain.weather.WeatherRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Widgets MVI loop: configures the Weather widget via [WeatherRepository] and monitors
 * Notification Listener access & active media playback via [NowPlayingMonitor].
 */
class WidgetsViewModel(
    private val weatherRepository: WeatherRepository,
    private val nowPlayingMonitor: NowPlayingMonitor,
) : MviViewModel<WidgetsState, WidgetsIntent, WidgetsEffect>(WidgetsState()) {

    private var watching: Job? = null
    private var searchJob: Job? = null
    private var refreshJob: Job? = null

    override fun dispatch(intent: WidgetsIntent) {
        when (intent) {
            WidgetsIntent.Started -> startWatching()
            WidgetsIntent.Stopped -> stopWatching()
            else -> {
                val transition = reduceWidgets(currentState, intent)
                setState { transition.state }
                when (val effect = transition.effect) {
                    is WidgetsEffect.SaveWeatherConfig -> {
                        weatherRepository.saveConfig(effect.config)
                        if (effect.shouldRefresh) {
                            launchRefresh()
                        }
                    }
                    is WidgetsEffect.SearchCity -> launchCitySearch(effect.query)
                    WidgetsEffect.RefreshWeather -> launchRefresh()
                    WidgetsEffect.OpenNotificationAccessSettings ->
                        nowPlayingMonitor.openAccessSettings()
                    null -> Unit
                }
            }
        }
    }

    private fun startWatching() {
        dispatch(WidgetsIntent.NotificationAccessUpdated(nowPlayingMonitor.isAccessGranted()))
        if (watching != null) return
        watching = viewModelScope.launch {
            launch {
                weatherRepository.observeConfig().collect { config ->
                    dispatch(WidgetsIntent.WeatherConfigLoaded(config))
                }
            }
            launch {
                weatherRepository.observeWeather().collect { info ->
                    dispatch(WidgetsIntent.WeatherInfoLoaded(info))
                }
            }
            launch {
                nowPlayingMonitor.observe().collect { info ->
                    dispatch(WidgetsIntent.NowPlayingUpdated(info))
                }
            }
        }
    }

    private fun launchCitySearch(query: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            try {
                val results = weatherRepository.searchCity(query)
                dispatch(WidgetsIntent.CitySearchCompleted(results))
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                dispatch(WidgetsIntent.CitySearchFailed)
            }
        }
    }

    private fun launchRefresh() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            try {
                weatherRepository.refresh()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Keep cached snapshot on network/API failures; refresh button returns to ready.
            }
            dispatch(WidgetsIntent.RefreshWeatherFinished)
        }
    }

    private fun stopWatching() {
        watching?.cancel()
        watching = null
    }

    override fun onCleared() {
        watching?.cancel()
        watching = null
        searchJob?.cancel()
        searchJob = null
        refreshJob?.cancel()
        refreshJob = null
    }
}

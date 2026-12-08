package dev.nyawit.domain.weather

import kotlinx.coroutines.flow.Flow

/** High-level condition category mapped from Open-Meteo WMO weather codes. */
enum class WeatherCondition {
    CLEAR,
    CLOUDY,
    FOG,
    RAIN,
    STORM,
    SNOW,
    ;

    companion object {
        fun fromWmoCode(code: Int): WeatherCondition = when (code) {
            0, 1 -> CLEAR
            2, 3 -> CLOUDY
            45, 48 -> FOG
            51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> RAIN
            71, 73, 75, 77, 85, 86 -> SNOW
            95, 96, 99 -> STORM
            else -> CLOUDY
        }
    }
}

/** Searchable city/coordinate entry returned by geocoding. */
data class WeatherLocation(
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
)

/** Saved weather widget settings. */
data class WeatherSettingsConfig(
    val enabled: Boolean = false,
    val cityName: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
)

/** Latest cached weather snapshot for the home screen. */
data class WeatherInfo(
    val temperatureC: Double,
    val weatherCode: Int,
    val locationName: String,
    val updatedAtMillis: Long,
) {
    val condition: WeatherCondition get() = WeatherCondition.fromWmoCode(weatherCode)
}

/** Port: stores weather widget configuration and fetches forecasts via Open-Meteo. */
interface WeatherRepository {
    fun observeConfig(): Flow<WeatherSettingsConfig>
    fun observeWeather(): Flow<WeatherInfo?>
    fun saveConfig(config: WeatherSettingsConfig)
    suspend fun searchCity(query: String): List<WeatherLocation>
    suspend fun refresh()
}

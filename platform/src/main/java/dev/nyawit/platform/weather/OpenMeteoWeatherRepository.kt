package dev.nyawit.platform.weather

import android.content.Context
import dev.nyawit.domain.weather.WeatherInfo
import dev.nyawit.domain.weather.WeatherLocation
import dev.nyawit.domain.weather.WeatherRepository
import dev.nyawit.domain.weather.WeatherSettingsConfig
import dev.nyawit.platform.preferences.changes
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * [WeatherRepository] backed by Open-Meteo geocoding and forecast APIs with
 * SharedPreferences caching (`weather`).
 */
class OpenMeteoWeatherRepository(context: Context) : WeatherRepository {

    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    override fun observeConfig(): Flow<WeatherSettingsConfig> =
        preferences.changes().map { readConfig() }.distinctUntilChanged()

    override fun observeWeather(): Flow<WeatherInfo?> =
        preferences.changes().map {
            val config = readConfig()
            if (!config.enabled || config.latitude == null || config.longitude == null) {
                null
            } else {
                readCachedWeather()
            }
        }.distinctUntilChanged()

    override fun saveConfig(config: WeatherSettingsConfig) {
        preferences.edit().apply {
            putBoolean(KEY_ENABLED, config.enabled)
            putString(KEY_CITY_NAME, config.cityName)
            if (config.latitude != null) {
                putString(KEY_LAT, config.latitude.toString())
            } else {
                remove(KEY_LAT)
            }
            if (config.longitude != null) {
                putString(KEY_LON, config.longitude.toString())
            } else {
                remove(KEY_LON)
            }
        }.apply()
    }

    override suspend fun searchCity(query: String): List<WeatherLocation> =
        withContext(Dispatchers.IO) {
            val trimmed = query.trim()
            if (trimmed.isEmpty()) return@withContext emptyList()
            var connection: HttpURLConnection? = null
            try {
                val encoded = URLEncoder.encode(trimmed, Charsets.UTF_8.name())
                val url =
                    "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=5&language=en&format=json"
                connection = openConnection(url)
                val body = readBody(connection)
                parseGeocodingResults(body)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                emptyList()
            } finally {
                connection?.disconnect()
            }
        }

    override suspend fun refresh() {
        withContext(Dispatchers.IO) {
            val config = readConfig()
            val lat = config.latitude
            val lon = config.longitude
            if (!config.enabled || lat == null || lon == null) return@withContext

            val cached = readCachedWeather()
            val cachedLat = readDouble(KEY_CACHED_LAT)
            val cachedLon = readDouble(KEY_CACHED_LON)
            val now = System.currentTimeMillis()
            val cacheFresh = cached != null &&
                (now - cached.updatedAtMillis) in 0 until CACHE_TTL_MS &&
                cached.locationName == config.cityName &&
                cachedLat == lat &&
                cachedLon == lon
            if (cacheFresh) return@withContext

            var connection: HttpURLConnection? = null
            try {
                val url =
                    "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,weather_code&timezone=auto"
                connection = openConnection(url)
                val body = readBody(connection)
                val snapshot = parseForecastCurrent(body) ?: return@withContext
                val locationName = config.cityName.ifBlank { "$lat, $lon" }
                preferences.edit()
                    .putString(KEY_TEMP_C, snapshot.first.toString())
                    .putInt(KEY_WEATHER_CODE, snapshot.second)
                    .putString(KEY_LOCATION_NAME, locationName)
                    .putLong(KEY_UPDATED_AT, System.currentTimeMillis())
                    .putString(KEY_CACHED_LAT, lat.toString())
                    .putString(KEY_CACHED_LON, lon.toString())
                    .apply()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Keep previously cached snapshot when offline or upstream fails.
            } finally {
                connection?.disconnect()
            }
        }
    }

    private fun readConfig(): WeatherSettingsConfig = WeatherSettingsConfig(
        enabled = preferences.getBoolean(KEY_ENABLED, false),
        cityName = preferences.getString(KEY_CITY_NAME, "").orEmpty(),
        latitude = readDouble(KEY_LAT),
        longitude = readDouble(KEY_LON),
    )

    private fun readCachedWeather(): WeatherInfo? {
        val tempC = readDouble(KEY_TEMP_C) ?: return null
        if (!preferences.contains(KEY_WEATHER_CODE)) return null
        val weatherCode = preferences.getInt(KEY_WEATHER_CODE, 0)
        val locationName = preferences.getString(KEY_LOCATION_NAME, "").orEmpty()
        val updatedAt = preferences.getLong(KEY_UPDATED_AT, 0L)
        if (updatedAt <= 0L) return null
        return WeatherInfo(
            temperatureC = tempC,
            weatherCode = weatherCode,
            locationName = locationName,
            updatedAtMillis = updatedAt,
        )
    }

    private fun readDouble(key: String): Double? {
        val raw = preferences.all[key] ?: return null
        return when (raw) {
            is Number -> raw.toDouble().takeIf { !it.isNaN() }
            is String -> raw.toDoubleOrNull()?.takeIf { !it.isNaN() }
            else -> null
        }
    }

    private fun openConnection(url: String): HttpURLConnection =
        (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            instanceFollowRedirects = true
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("Accept", "application/json")
        }

    private fun readBody(connection: HttpURLConnection): String {
        if (connection.responseCode !in 200..299) {
            throw IOException("Weather HTTP ${connection.responseCode}")
        }
        return connection.inputStream.bufferedReader().use { it.readText() }
    }

    internal companion object {
        const val FILE = "weather"
        const val KEY_ENABLED = "enabled"
        const val KEY_CITY_NAME = "city_name"
        const val KEY_LAT = "lat"
        const val KEY_LON = "lon"
        const val KEY_TEMP_C = "temp_c"
        const val KEY_WEATHER_CODE = "weather_code"
        const val KEY_LOCATION_NAME = "location_name"
        const val KEY_UPDATED_AT = "updated_at"
        const val KEY_CACHED_LAT = "cached_lat"
        const val KEY_CACHED_LON = "cached_lon"

        private const val CACHE_TTL_MS = 20L * 60L * 1000L
        private const val CONNECT_TIMEOUT_MS = 10_000
        private const val READ_TIMEOUT_MS = 15_000

        fun parseGeocodingResults(json: String): List<WeatherLocation> {
            val root = JSONObject(json)
            val results = root.optJSONArray("results") ?: return emptyList()
            val locations = ArrayList<WeatherLocation>(results.length())
            for (index in 0 until results.length()) {
                val item = results.optJSONObject(index) ?: continue
                val name = item.optString("name").trim()
                if (name.isEmpty()) continue
                if (!item.has("latitude") || !item.has("longitude")) continue
                val lat = item.optDouble("latitude", Double.NaN)
                val lon = item.optDouble("longitude", Double.NaN)
                if (lat.isNaN() || lon.isNaN()) continue
                val country = item.optString("country").trim()
                    .ifEmpty { item.optString("country_code").trim() }
                locations += WeatherLocation(
                    name = name,
                    country = country,
                    latitude = lat,
                    longitude = lon,
                )
            }
            return locations
        }

        fun parseForecastCurrent(json: String): Pair<Double, Int>? {
            val root = JSONObject(json)
            val current = root.optJSONObject("current") ?: return null
            if (!current.has("temperature_2m") || !current.has("weather_code")) return null
            val tempC = current.optDouble("temperature_2m", Double.NaN)
            if (tempC.isNaN()) return null
            val weatherCode = current.optInt("weather_code", Int.MIN_VALUE)
            if (weatherCode == Int.MIN_VALUE) return null
            return tempC to weatherCode
        }
    }
}

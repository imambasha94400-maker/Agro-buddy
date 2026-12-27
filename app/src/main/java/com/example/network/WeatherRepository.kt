package com.example.network

import android.util.Log
import com.example.data.AgriDistrict
import com.example.data.DailyForecastDay
import com.example.data.SpraySafetyLevel
import com.example.data.WeatherAdvisoryData
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

private const val TAG = "WeatherRepository"

@JsonClass(generateAdapter = true)
data class OpenMeteoResponse(
    @Json(name = "current") val current: CurrentWeatherDto?,
    @Json(name = "hourly") val hourly: HourlyWeatherDto?,
    @Json(name = "daily") val daily: DailyWeatherDto?
)

@JsonClass(generateAdapter = true)
data class CurrentWeatherDto(
    @Json(name = "temperature_2m") val temperature2m: Double?,
    @Json(name = "apparent_temperature") val apparentTemperature: Double?,
    @Json(name = "relative_humidity_2m") val relativeHumidity2m: Int?,
    @Json(name = "wind_speed_10m") val windSpeed10m: Double?,
    @Json(name = "weather_code") val weatherCode: Int?
)

@JsonClass(generateAdapter = true)
data class HourlyWeatherDto(
    @Json(name = "precipitation_probability") val precipitationProbability: List<Int>?
)

@JsonClass(generateAdapter = true)
data class DailyWeatherDto(
    @Json(name = "time") val time: List<String>?,
    @Json(name = "temperature_2m_max") val maxTemps: List<Double>?,
    @Json(name = "temperature_2m_min") val minTemps: List<Double>?,
    @Json(name = "precipitation_probability_max") val rainProbs: List<Int>?,
    @Json(name = "weather_code") val weatherCodes: List<Int>?
)

@JsonClass(generateAdapter = true)
data class GeocodingResponse(
    @Json(name = "results") val results: List<GeocodingResultDto>?
)

@JsonClass(generateAdapter = true)
data class GeocodingResultDto(
    @Json(name = "name") val name: String?,
    @Json(name = "admin1") val admin1: String?,
    @Json(name = "country_code") val countryCode: String?,
    @Json(name = "latitude") val latitude: Double?,
    @Json(name = "longitude") val longitude: Double?
)

interface OpenMeteoApi {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,weather_code",
        @Query("hourly") hourly: String = "precipitation_probability",
        @Query("daily") daily: String = "temperature_2m_max,temperature_2m_min,precipitation_probability_max,weather_code",
        @Query("forecast_days") forecastDays: Int = 7,
        @Query("timezone") timezone: String = "auto"
    ): OpenMeteoResponse
}

interface OpenMeteoGeocodingApi {
    @GET("v1/search")
    suspend fun searchLocation(
        @Query("name") name: String,
        @Query("count") count: Int = 8,
        @Query("language") language: String = "en",
        @Query("format") format: String = "json"
    ): GeocodingResponse
}

class WeatherRepository {

    private val moshi: Moshi by lazy {
        Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    }

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .build()
    }

    private val api: OpenMeteoApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(httpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenMeteoApi::class.java)
    }

    private val geocodingApi: OpenMeteoGeocodingApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://geocoding-api.open-meteo.com/")
            .client(httpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenMeteoGeocodingApi::class.java)
    }

    private val coordsCache = ConcurrentHashMap<String, Pair<Double, Double>>()

    private suspend fun resolveCoordinates(district: AgriDistrict): Pair<Double, Double> {
        if (!district.needsGeocoding) return district.latitude to district.longitude
        coordsCache[district.id]?.let { return it }

        val cleanName = district.name
            .substringBefore("(")
            .replace("Metropolitan", "")
            .replace("Urban", "")
            .replace("Rural", "")
            .replace("District", "")
            .trim()

        return try {
            val geo = geocodingApi.searchLocation(name = cleanName)
            val indiaHits = geo.results.orEmpty().filter {
                it.countryCode.equals("IN", ignoreCase = true) && it.latitude != null && it.longitude != null
            }
            val stateKey = district.state.substringBefore("(").trim().lowercase()
            val best = indiaHits.firstOrNull { hit ->
                hit.admin1.orEmpty().lowercase().contains(stateKey.take(5))
            } ?: indiaHits.firstOrNull()

            if (best?.latitude != null && best.longitude != null) {
                val resolved = best.latitude to best.longitude
                coordsCache[district.id] = resolved
                resolved
            } else {
                district.latitude to district.longitude
            }
        } catch (e: Exception) {
            Log.w(TAG, "Geocoding failed for ${district.name}, ${district.state}; using state coords", e)
            district.latitude to district.longitude
        }
    }

    suspend fun fetchWeatherForDistrict(district: AgriDistrict): WeatherAdvisoryData =
        withContext(Dispatchers.IO) {
            val timeStamp = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
            try {
                val (lat, lon) = resolveCoordinates(district)
                val response = api.getForecast(latitude = lat, longitude = lon)
                val current = response.current
                val temp = current?.temperature2m ?: district.fallbackTempC
                val feelsLike = current?.apparentTemperature
                val humidity = current?.relativeHumidity2m ?: district.fallbackHumidity
                val wind = current?.windSpeed10m ?: district.fallbackWindKmh
                val rainProbs = response.hourly?.precipitationProbability.orEmpty()
                val nextRainProb = rainProbs.take(6).maxOrNull() ?: district.fallbackRainProb
                val condition = decodeWeatherCode(current?.weatherCode ?: 0)
                val forecast = parseDailyForecast(response.daily)

                buildAdvisory(
                    districtName = district.name,
                    stateName = district.state,
                    tempC = temp,
                    feelsLikeC = feelsLike,
                    humidity = humidity,
                    windKmh = wind,
                    rainProb = nextRainProb,
                    condition = condition,
                    forecastDays = forecast,
                    isLive = true,
                    timestamp = "Live • $timeStamp"
                )
            } catch (e: Exception) {
                Log.w(TAG, "Live weather fetch failed for ${district.name}; using offline estimate", e)
                buildAdvisory(
                    districtName = district.name,
                    stateName = district.state,
                    tempC = district.fallbackTempC,
                    feelsLikeC = null,
                    humidity = district.fallbackHumidity,
                    windKmh = district.fallbackWindKmh,
                    rainProb = district.fallbackRainProb,
                    condition = if (district.fallbackRainProb >= 40) "Scattered Showers" else "Partly Sunny",
                    forecastDays = emptyList(),
                    isLive = false,
                    timestamp = "Offline Estimate"
                )
            }
        }

    private fun parseDailyForecast(daily: DailyWeatherDto?): List<DailyForecastDay> {
        val dates = daily?.time.orEmpty()
        if (dates.isEmpty()) return emptyList()
        val inputFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val outFmt = SimpleDateFormat("EEE, d MMM", Locale.getDefault())
        return dates.indices.take(7).map { i ->
            val label = when (i) {
                0 -> "Today"
                1 -> "Tomorrow"
                else -> runCatching {
                    inputFmt.parse(dates[i])?.let { outFmt.format(it) } ?: dates[i]
                }.getOrDefault(dates[i])
            }
            DailyForecastDay(
                dateLabel = label,
                maxTempC = daily?.maxTemps?.getOrNull(i) ?: 30.0,
                minTempC = daily?.minTemps?.getOrNull(i) ?: 20.0,
                rainProbabilityPercent = daily?.rainProbs?.getOrNull(i) ?: 0,
                conditionLabel = decodeWeatherCode(daily?.weatherCodes?.getOrNull(i) ?: 0)
            )
        }
    }

    private fun buildAdvisory(
        districtName: String,
        stateName: String,
        tempC: Double,
        feelsLikeC: Double?,
        humidity: Int,
        windKmh: Double,
        rainProb: Int,
        condition: String,
        forecastDays: List<DailyForecastDay>,
        isLive: Boolean,
        timestamp: String
    ): WeatherAdvisoryData {
        val (safety, headline, detail, window) = when {
            rainProb >= 45 -> Quad(
                SpraySafetyLevel.AVOID,
                "Avoid Spraying — High Rain Risk ($rainProb%)",
                "Rain will wash away pesticides and foliar fertilizers before leaves absorb them, wasting money and causing runoff.",
                "Wait until rain probability drops below 25%"
            )
            windKmh > 18.0 -> Quad(
                SpraySafetyLevel.AVOID,
                "Avoid Spraying — Strong Winds (${"%.1f".format(windKmh)} km/h)",
                "High wind causes severe spray drift onto neighboring crops and reduces coverage on target leaves.",
                "Wait for calm winds under 12 km/h (early morning 6–8 AM)"
            )
            tempC > 37.0 -> Quad(
                SpraySafetyLevel.AVOID,
                "Avoid Spraying — Extreme Heat (${"%.1f".format(tempC)}°C)",
                "High temperature causes rapid droplet evaporation and can scorch tender leaves after chemical spraying.",
                "Spray only after 5:00 PM or before 8:00 AM"
            )
            rainProb >= 25 || windKmh > 12.0 || humidity < 35 -> Quad(
                SpraySafetyLevel.CAUTION,
                "Spray with Caution — Moderate Drift/Rain Watch",
                "Use coarse-droplet flat-fan nozzles, keep spray boom low to the canopy, and add a sticking agent.",
                "Best window: 6:00 AM – 8:30 AM or 4:30 PM – 6:00 PM"
            )
            else -> Quad(
                SpraySafetyLevel.SAFE,
                "Safe to Spray — Ideal Field Conditions",
                "Calm wind (${"%.1f".format(windKmh)} km/h), low rain risk ($rainProb%), and balanced humidity ($humidity%) allow strong leaf absorption.",
                "Recommended now or 6:00–9:00 AM / 4:00–6:00 PM"
            )
        }

        val irrigationTip = when {
            rainProb >= 55 -> "Skip irrigation today — high rain probability ($rainProb%) expected. Keep drainage channels open."
            tempC >= 36.0 && humidity < 45 -> "Heat stress alert: water early morning (5–8 AM) or use drip + straw mulch to reduce evaporation."
            tempC <= 10.0 -> "Cool/frost watch: light evening irrigation helps soil retain warmth and protects tender vegetables."
            else -> "Normal irrigation schedule suits current weather (${"%.1f".format(tempC)}°C, $humidity% RH). Prefer morning watering."
        }

        return WeatherAdvisoryData(
            districtName = districtName,
            stateName = stateName,
            temperatureC = tempC,
            humidityPercent = humidity,
            windSpeedKmh = windKmh,
            rainProbabilityPercent = rainProb,
            conditionLabel = condition,
            safetyLevel = safety,
            advisoryHeadline = headline,
            advisoryDetail = detail,
            bestSprayWindow = window,
            isLiveNetwork = isLive,
            lastUpdatedLabel = timestamp,
            feelsLikeC = feelsLikeC,
            irrigationTip = irrigationTip,
            forecastDays = forecastDays
        )
    }

    private fun decodeWeatherCode(code: Int): String = when (code) {
        0 -> "Clear Sky"
        1, 2 -> "Partly Cloudy"
        3 -> "Overcast"
        45, 48 -> "Morning Mist"
        51, 53, 55 -> "Light Drizzle"
        61, 63, 65 -> "Rain Showers"
        71, 73, 75 -> "Snowfall"
        80, 81, 82 -> "Heavy Showers"
        95, 96, 99 -> "Thunderstorm"
        else -> "Fair Weather"
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}

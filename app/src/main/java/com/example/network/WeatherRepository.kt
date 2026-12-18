package com.example.network

import android.util.Log
import com.example.data.AgriDistrict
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
import java.util.concurrent.TimeUnit

private const val TAG = "WeatherRepository"

@JsonClass(generateAdapter = true)
data class OpenMeteoResponse(
    @Json(name = "current") val current: CurrentWeatherDto?,
    @Json(name = "hourly") val hourly: HourlyWeatherDto?
)

@JsonClass(generateAdapter = true)
data class CurrentWeatherDto(
    @Json(name = "temperature_2m") val temperature2m: Double?,
    @Json(name = "relative_humidity_2m") val relativeHumidity2m: Int?,
    @Json(name = "wind_speed_10m") val windSpeed10m: Double?,
    @Json(name = "weather_code") val weatherCode: Int?
)

@JsonClass(generateAdapter = true)
data class HourlyWeatherDto(
    @Json(name = "precipitation_probability") val precipitationProbability: List<Int>?
)

interface OpenMeteoApi {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code",
        @Query("hourly") hourly: String = "precipitation_probability",
        @Query("forecast_days") forecastDays: Int = 1,
        @Query("timezone") timezone: String = "auto"
    ): OpenMeteoResponse
}

class WeatherRepository {

    private val api: OpenMeteoApi by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .build()
        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenMeteoApi::class.java)
    }

    suspend fun fetchWeatherForDistrict(district: AgriDistrict): WeatherAdvisoryData =
        withContext(Dispatchers.IO) {
            val timeStamp = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
            try {
                val response = api.getForecast(
                    latitude = district.latitude,
                    longitude = district.longitude
                )
                val current = response.current
                val temp = current?.temperature2m ?: district.fallbackTempC
                val humidity = current?.relativeHumidity2m ?: district.fallbackHumidity
                val wind = current?.windSpeed10m ?: district.fallbackWindKmh
                val rainProbs = response.hourly?.precipitationProbability.orEmpty()
                val nextRainProb = rainProbs.take(6).maxOrNull() ?: district.fallbackRainProb
                val condition = decodeWeatherCode(current?.weatherCode ?: 0)

                buildAdvisory(
                    districtName = district.name,
                    tempC = temp,
                    humidity = humidity,
                    windKmh = wind,
                    rainProb = nextRainProb,
                    condition = condition,
                    isLive = true,
                    timestamp = "Live • $timeStamp"
                )
            } catch (e: Exception) {
                Log.w(TAG, "Live weather fetch failed for ${district.name}; using offline seasonal estimate", e)
                buildAdvisory(
                    districtName = district.name,
                    tempC = district.fallbackTempC,
                    humidity = district.fallbackHumidity,
                    windKmh = district.fallbackWindKmh,
                    rainProb = district.fallbackRainProb,
                    condition = if (district.fallbackRainProb >= 40) "Scattered Showers" else "Partly Sunny",
                    isLive = false,
                    timestamp = "Offline Estimate"
                )
            }
        }

    private fun buildAdvisory(
        districtName: String,
        tempC: Double,
        humidity: Int,
        windKmh: Double,
        rainProb: Int,
        condition: String,
        isLive: Boolean,
        timestamp: String
    ): WeatherAdvisoryData {
        val (safety, headline, detail, window) = when {
            rainProb >= 45 -> Quad(
                SpraySafetyLevel.AVOID,
                "Avoid Spraying — High Rain Risk ($rainProb%)",
                "Rain will wash away pesticides and foliar fertilizers before leaves absorb them, wasting money and polluting runoff.",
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

        return WeatherAdvisoryData(
            districtName = districtName,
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
            lastUpdatedLabel = timestamp
        )
    }

    private fun decodeWeatherCode(code: Int): String = when (code) {
        0 -> "Clear Sky"
        1, 2 -> "Partly Cloudy"
        3 -> "Overcast"
        45, 48 -> "Morning Mist"
        51, 53, 55 -> "Light Drizzle"
        61, 63, 65 -> "Rain Showers"
        80, 81, 82 -> "Heavy Showers"
        95, 96, 99 -> "Thunderstorm"
        else -> "Fair Weather"
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}

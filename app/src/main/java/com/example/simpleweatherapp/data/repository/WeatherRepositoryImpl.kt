package com.example.simpleweatherapp.data.repository

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import com.example.simpleweatherapp.data.remote.ForecastResponseDTO
import com.example.simpleweatherapp.data.remote.WeatherApiService
import com.example.simpleweatherapp.domain.model.DailyForecast
import com.example.simpleweatherapp.domain.model.WeatherInfo
import com.example.simpleweatherapp.domain.model.WeatherType
import com.example.simpleweatherapp.domain.repository.WeatherRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import okio.IOException
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Named

class WeatherRepositoryImpl @Inject constructor(
    private val apiService: WeatherApiService,
    @param:Named("ApiKey") private val apiKey: String,
) : WeatherRepository {
    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun getWeather(latitude: Double, longitude: Double): Result<WeatherInfo> {
        return try {
            coroutineScope {
                val weatherResponse = async {
                    apiService.getWeather(
                        latitude = latitude,
                        longitude = longitude,
                        apiKey = apiKey
                    )
                }.await()

                val forecastResponse = async {
                    apiService.getForecast(
                        latitude = latitude,
                        longitude = longitude,
                        apiKey = apiKey
                    )
                }.await()

                val weatherCondition = weatherResponse.weather.firstOrNull()

                val iconUrl = "https://openweathermap.org/img/wn/${weatherCondition?.icon}@2x.png"
                Log.d("WeatherRepository", "icon: $iconUrl")

                val weatherInfo = WeatherInfo(
                    cityName = weatherResponse.cityName,
                    mainWeather = weatherCondition?.main ?: "Unknown",
                    weatherDescription = weatherCondition?.description ?: "",
                    weatherIcon = iconUrl,
                    weatherType = mapWeatherType(weatherCondition?.main?.lowercase() ?: ""),
                    temperature = weatherResponse.main.temp.toInt(),
                    tempMin = weatherResponse.main.tempMin.toInt(),
                    tempMax = weatherResponse.main.tempMax.toInt(),
                    feelsLike = weatherResponse.main.feelsLike.toInt(),
                    pressure = weatherResponse.main.pressure,
                    humidity = weatherResponse.main.humidity,
                    windSpeed = weatherResponse.wind.speed,
                    windDeg = weatherResponse.wind.deg,
                    windGust = weatherResponse.wind.gust,
                    dailyForecastLists = mapDailyForecast(forecastResponse)
                )

                Result.success(weatherInfo)
            }
        } catch (e: IOException) {
            Result.failure(e)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun mapDailyForecast(forecastResponse: ForecastResponseDTO): List<DailyForecast> {
        val zoneId = ZoneId.systemDefault()

        val items = forecastResponse.weatherItems

        return items.groupBy { item ->
            Instant.ofEpochSecond(item.dt).atZone(zoneId).toLocalDate()
        }.values.take(5).map { dayIntervals ->
            val currentTemp = dayIntervals.map { it.main.temp }.average().toInt()
            val minTemp = dayIntervals.minOf { it.main.tempMin }.toInt()
            val maxTemp = dayIntervals.maxOf { it.main.tempMax }.toInt()

            val middayInterval = dayIntervals[dayIntervals.size / 2]
            val iconCode = middayInterval.weather.firstOrNull()?.icon?.replace("n", "d")

            DailyForecast(
                timestamp = middayInterval.dt,
                currentTemp = currentTemp,
                minTemp = minTemp,
                maxTemp = maxTemp,
                icon = "https://openweathermap.org/img/wn/${iconCode}@2x.png"
            )
        }
    }

    private fun mapWeatherType(weather: String): WeatherType = when (weather) {
        "clear" -> WeatherType.CLEAR
        "clouds" -> WeatherType.CLOUDS
        "rain" -> WeatherType.RAIN
        "snow" -> WeatherType.SNOW
        "thunderstorm" -> WeatherType.THUNDERSTORM
        "drizzle" -> WeatherType.DRIZZLE
        "atmosphere" -> WeatherType.ATMOSPHERE
        else -> WeatherType.UNKNOWN
    }
}

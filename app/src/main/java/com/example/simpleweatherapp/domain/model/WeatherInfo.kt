package com.example.simpleweatherapp.domain.model

enum class WeatherType {
    CLEAR, CLOUDS, RAIN, SNOW, THUNDERSTORM, DRIZZLE, ATMOSPHERE, UNKNOWN
}

data class WeatherInfo(
    val cityName: String,
    val mainWeather: String,
    val weatherDescription: String,
    val weatherIcon: String,
    val weatherType: WeatherType,
    val temperature: Int,
    val tempMin: Int,
    val tempMax: Int,
    val feelsLike: Int,
    val pressure: Int,
    val humidity: Int,
    val windSpeed: Double,
    val windDeg: Int,
    val windGust: Double,
    val dailyForecastLists: List<DailyForecast>? = null,
)

data class DailyForecast(
    val timestamp: Long,
    val currentTemp: Int,
    val minTemp: Int,
    val maxTemp: Int,
    val icon: String,
)

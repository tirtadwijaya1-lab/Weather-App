package com.example.simpleweatherapp.data.remote

import com.google.gson.annotations.SerializedName

data class WeatherResponseDTO(
    @SerializedName("name")
    val cityName: String,

    val weather: List<WeatherDTO>,

    val main: MainDTO,

    val visibility: Int,

    val wind: WindDTO,
)

data class ForecastResponseDTO(
    @SerializedName("list")
    val weatherItems: List<WeatherItem>,

    val city: City
)

data class WeatherItem(
    val dt: Long,

    val weather: List<WeatherDTO>,

    val main: MainDTO,

    val wind: WindDTO,

    @SerializedName("dt_txt")
    val dateTimeText: String,
)

data class City(
    val name: String,
    val country: String
)

data class WeatherDTO(
    val main: String,
    val description: String,
    val icon: String,
)

data class MainDTO(
    val temp: Double,

    @SerializedName("feels_like")
    val feelsLike: Double,

    @SerializedName("temp_min")
    val tempMin: Double,

    @SerializedName("temp_max")
    val tempMax: Double,

    val pressure: Int,

    val humidity: Int,
)

data class WindDTO(
    val speed: Double,
    val deg: Int,
    val gust: Double,
)

package com.example.simpleweatherapp.domain.repository

import com.example.simpleweatherapp.domain.model.WeatherInfo

interface WeatherRepository {
    suspend fun getWeather(latitude: Double, longitude: Double): Result<WeatherInfo>
}

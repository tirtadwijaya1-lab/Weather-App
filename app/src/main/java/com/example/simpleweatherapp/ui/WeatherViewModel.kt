package com.example.simpleweatherapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.simpleweatherapp.domain.model.WeatherInfo
import com.example.simpleweatherapp.domain.repository.WeatherRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface WeatherUiState {
    data class Success(val data: WeatherInfo) : WeatherUiState
    data class Error(val error: String) : WeatherUiState
    object Loading : WeatherUiState
}

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        loadWeatherData()
    }

    fun loadWeatherData() {
        viewModelScope.launch {
            weatherRepository.getWeather(latitude = -6.3674936, longitude = 106.8541664)
                .onSuccess { weatherData -> _uiState.value = WeatherUiState.Success(weatherData) }
                .onFailure { error ->
                    _uiState.value =
                        WeatherUiState.Error(error.message ?: "Failed to Retrieve Weather Data")
                }
        }
    }
}

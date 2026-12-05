package com.example.simpleweatherapp.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
//import androidx.compose.animation.animateColorAsState
//import androidx.compose.animation.core.tween
//import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.simpleweatherapp.R
import com.example.simpleweatherapp.domain.model.DailyForecast
import com.example.simpleweatherapp.domain.model.WeatherInfo
import com.example.simpleweatherapp.domain.model.WeatherType
import com.example.simpleweatherapp.ui.WeatherUiState
import com.example.simpleweatherapp.ui.WeatherViewModel
import com.example.simpleweatherapp.ui.theme.SimpleWeatherAppTheme
import com.example.simpleweatherapp.ui.theme.WeatherBackgroundType
import com.example.simpleweatherapp.ui.theme.WeatherDynamicBackground
//import com.example.simpleweatherapp.ui.theme.getDynamicGradient
import java.text.SimpleDateFormat
import java.time.LocalTime
import java.time.ZoneId
import java.util.Date
import java.util.Locale

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun WeatherScreen(
    weatherViewModel: WeatherViewModel = hiltViewModel()
) {
    val state by weatherViewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        when (val currentState = state) {
            is WeatherUiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }

            is WeatherUiState.Success -> {
                WeatherContent(weatherData = currentState.data)
            }

            is WeatherUiState.Error -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(currentState.error, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun WeatherContent(
    weatherData: WeatherInfo
) {
//    val targetColors = getDynamicGradient(weatherData.weatherType)
//    val topColor by animateColorAsState(targetColors[0], tween(800), "topColor")
//    val bottomColor by animateColorAsState(targetColors[1], tween(800), "bottomColor")
    val weatherBgType: WeatherBackgroundType = when (weatherData.weatherType) {
        WeatherType.RAIN, WeatherType.THUNDERSTORM, WeatherType.DRIZZLE -> WeatherBackgroundType.RAINY
        WeatherType.CLOUDS, WeatherType.SNOW, WeatherType.ATMOSPHERE -> WeatherBackgroundType.CLOUDY
        else -> {
            val currentHour = LocalTime.now(ZoneId.systemDefault()).hour
            when (currentHour) {
                in 6..16 -> WeatherBackgroundType.CLEAR_DAY
                in 17..18 -> WeatherBackgroundType.SUNSET_DUSK
                else -> WeatherBackgroundType.CLEAR_NIGHT
            }
        }
    }

    WeatherDynamicBackground(weatherBgType) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
            // .padding(horizontal = 16.dp)
            // .background(brush = Brush.verticalGradient(listOf(topColor, bottomColor)))
        ) {
            /** Weather Section*/
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.End,
            ) {
                Text(
                    "${weatherData.temperature} °C",
                    modifier = Modifier.padding(vertical = 8.dp),
                    style = MaterialTheme.typography.displayLarge,
                    color = Color.White
                )

                Text(
                    weatherData.mainWeather,
                    modifier = Modifier.padding(vertical = 8.dp),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )

                AsyncImage(
                    model = weatherData.weatherIcon,
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .size(100.dp),
                    contentScale = ContentScale.Crop,
                    contentDescription = weatherData.mainWeather,
                    placeholder = painterResource(R.drawable.ic_launcher_foreground),
                    error = painterResource(R.drawable.ic_launcher_foreground),
                )
            }

            /** Forecast Section */
            HorizontalDivider(modifier = Modifier.height(24.dp), thickness = 2.dp)

            Text(
                "5-Day Forecast",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                modifier = Modifier.padding(start = 16.dp, bottom = 12.dp)
            )

            if (weatherData.dailyForecastLists != null)
                ForecastContent(weatherData.dailyForecastLists)
        }
    }
}

@Composable
fun ForecastContent(
    dailyForecastLists: List<DailyForecast>,
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {
        items(dailyForecastLists, key = { it.timestamp }) { item ->
            val date = Date(item.timestamp * 1000)
            val dayName = SimpleDateFormat("EEEE", Locale.getDefault()).format(date)

            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = dayName,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )

                    AsyncImage(
                        model = item.icon,
                        contentDescription = null,
                        modifier = Modifier.size(36.dp)
                    )

                    Text(
                        text = "${item.maxTemp}°C / ${item.minTemp}°C",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        modifier = Modifier.padding(start = 16.dp)
                    )
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true)
@Composable
fun WeatherContentPreview() {
    val fakeData = WeatherInfo(
        cityName = "Depok",
        mainWeather = "Clouds",
        weatherDescription = "Moderate Rain",
        weatherIcon = "https://openweathermap.org/payload/api/media/file/10d@2x.png",
        weatherType = WeatherType.CLEAR,
        temperature = 28,
        tempMin = 24,
        tempMax = 31,
        feelsLike = 29,
        pressure = 1015,
        humidity = 64,
        windSpeed = 0.62,
        windDeg = 349,
        windGust = 1.18
    )

    SimpleWeatherAppTheme {
        WeatherContent(weatherData = fakeData)
    }
}

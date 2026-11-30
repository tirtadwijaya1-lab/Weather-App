package com.example.simpleweatherapp.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.simpleweatherapp.domain.model.WeatherType

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

fun getDynamicGradient(condition: WeatherType): List<Color> {
    return when (condition) {
        WeatherType.CLEAR -> listOf(Color(0xFFF7B733), Color(0xFFFC4A1A))
        WeatherType.CLOUDS -> listOf(Color(0xFF617CA0), Color(0xFF3B4E66))
        WeatherType.RAIN -> listOf(Color(0xFF4B6CB7), Color(0xFF182848))
        WeatherType.SNOW -> listOf(Color(0xFF83A4D4), Color(0xFFB6FBFF))
        WeatherType.THUNDERSTORM -> listOf(Color(0xFF0F2027), Color(0xFF203A43))
        WeatherType.DRIZZLE -> listOf(Color(0xFF617CA0), Color(0xFF3B4E66))
        WeatherType.ATMOSPHERE -> listOf(Color(0xFF2193b0), Color(0xFF6dd5ed))
        WeatherType.UNKNOWN -> listOf(Color(0xFF2193b0), Color(0xFF6dd5ed))
    }
}

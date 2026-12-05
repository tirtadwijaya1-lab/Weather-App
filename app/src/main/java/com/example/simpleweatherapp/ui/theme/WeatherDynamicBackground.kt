package com.example.simpleweatherapp.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap

enum class WeatherBackgroundType {
    CLEAR_DAY,
    CLEAR_NIGHT,
    CLOUDY,
    RAINY,
    SUNSET_DUSK
}

@Composable
fun WeatherDynamicBackground(
    type: WeatherBackgroundType,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val (targetTop, targetMid, targetBottom) = when (type) {
        WeatherBackgroundType.CLEAR_DAY -> Triple(
            Color(0xFF1E88E5), // Deep sky blue
            Color(0xFF42A5F5), // Mid-azure
            Color(0xFF90CAF9)  // Soft horizon blue
        )

        WeatherBackgroundType.CLEAR_NIGHT -> Triple(
            Color(0xFF0B1026), // Deep midnight navy
            Color(0xFF1B2347), // Indigo night
            Color(0xFF2E386B)  // Twilight horizon
        )

        WeatherBackgroundType.CLOUDY -> Triple(
            Color(0xFF455A64), // Slate gray-blue
            Color(0xFF607D8B), // Overcast blue-gray
            Color(0xFF90A4AE)  // Muted mist
        )

        WeatherBackgroundType.RAINY -> Triple(
            Color(0xFF1A2332), // Dark storm navy
            Color(0xFF2C3E50), // Rain slate
            Color(0xFF3E5368)  // Wet steel
        )

        WeatherBackgroundType.SUNSET_DUSK -> Triple(
            Color(0xFF2C1E4A), // Deep twilight purple
            Color(0xFF8E3B6B), // Warm magenta-plum
            Color(0xFFE87A5D)  // Sunset coral-amber
        )
    }

    val topColor by animateColorAsState(targetTop, tween(600), label = "topColor")
    val midColor by animateColorAsState(targetMid, tween(600), label = "midColor")
    val bottomColor by animateColorAsState(targetBottom, tween(600), label = "bottomColor")

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(topColor, midColor, bottomColor)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            when (type) {
                WeatherBackgroundType.CLEAR_DAY -> {
                    // Subtle warm sun glow in top-right
                    val sunCenter = Offset(size.width * 0.82f, size.height * 0.14f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFF59D).copy(alpha = 0.45f),
                                Color(0xFFFFE082).copy(alpha = 0.15f),
                                Color.Transparent
                            ),
                            center = sunCenter,
                            radius = size.width * 0.45f
                        ),
                        radius = size.width * 0.45f,
                        center = sunCenter
                    )
                }

                WeatherBackgroundType.CLEAR_NIGHT -> {
                    // Subtle stars scattered in upper sky
                    val starPositions = listOf(
                        0.15f to 0.10f, 0.35f to 0.08f, 0.72f to 0.12f,
                        0.85f to 0.22f, 0.22f to 0.24f, 0.55f to 0.18f,
                        0.64f to 0.06f, 0.12f to 0.32f, 0.44f to 0.28f
                    )
                    starPositions.forEachIndexed { index, (xRatio, yRatio) ->
                        drawCircle(
                            color = Color.White.copy(alpha = if (index % 2 == 0) 0.7f else 0.35f),
                            radius = if (index % 3 == 0) 3.5f else 2f,
                            center = Offset(size.width * xRatio, size.height * yRatio)
                        )
                    }
                }

                WeatherBackgroundType.CLOUDY -> {
                    // Soft diffused cloud highlights
                    drawCircle(
                        color = Color.White.copy(alpha = 0.10f),
                        radius = size.width * 0.4f,
                        center = Offset(size.width * 0.2f, size.height * 0.18f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.08f),
                        radius = size.width * 0.5f,
                        center = Offset(size.width * 0.75f, size.height * 0.25f)
                    )
                }

                WeatherBackgroundType.RAINY -> {
                    // Diagonal subtle rain streaks
                    val drops = 24
                    for (i in 0 until drops) {
                        val startX = (size.width / 8f) * (i % 8) + (i * 17f % 40f)
                        val startY = (size.height / 4f) * (i / 6) + (i * 29f % 60f)
                        drawLine(
                            color = Color.White.copy(alpha = 0.12f),
                            start = Offset(startX, startY),
                            end = Offset(startX - 18f, startY + 55f),
                            strokeWidth = 2f,
                            cap = StrokeCap.Round
                        )
                    }
                }

                WeatherBackgroundType.SUNSET_DUSK -> {
                    // Horizon glow near bottom-center
                    val horizonCenter = Offset(size.width * 0.5f, size.height * 0.88f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFCC80).copy(alpha = 0.35f),
                                Color.Transparent
                            ),
                            center = horizonCenter,
                            radius = size.width * 0.65f
                        ),
                        radius = size.width * 0.65f,
                        center = horizonCenter
                    )
                }
            }
        }

        content()
    }
}

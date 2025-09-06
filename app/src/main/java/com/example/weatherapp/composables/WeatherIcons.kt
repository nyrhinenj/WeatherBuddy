package com.example.weatherapp.composables

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import com.example.weatherapp.R

/**
 * Composable that helps to choose an appropriate weather icon based on the provided weather code and time of day.
 *
 * @param code - The weather code.
 * @param time - The time in "HH:mm" format.
 * @return A [Painter] for the appropriate weather icon.
 */
@Composable
fun getWeatherIcon(code: Int, time: String): Painter {
    /** Extracts the "HH" digits of the time. */
    val forecastTime = time.substringBefore(":").toIntOrNull() ?: 12
    /** Defines the 'day' time */
    val day = forecastTime in 6..21
    return when (code) {
        0 -> {
            if (day) {
                painterResource(id = R.drawable.clear_sky_day)
            } else {
                painterResource(id = R.drawable.clear_sky_night)
            }
        }
        1, 2 ->
            if (day) {
                painterResource(id = R.drawable.mainly_clear_day)
            } else {
                painterResource(id = R.drawable.mainly_clear_night)
            }
        3 -> painterResource(id = R.drawable.overcast)
        45, 48 -> painterResource(id = R.drawable.fog)
        51, 53, 55 -> painterResource(id = R.drawable.drizzle)
        56, 57 -> painterResource(id = R.drawable.freezing_drizzle)
        61, 63, 65 -> painterResource(id = R.drawable.rain)
        66, 67 -> painterResource(id = R.drawable.freezing_rain)
        71, 73, 75, 77 -> painterResource(id = R.drawable.snow_grains)
        80, 81, 82 -> painterResource(id = R.drawable.rain_showers)
        85, 86 -> painterResource(id = R.drawable.snow_showers)
        95 -> painterResource(id = R.drawable.thunderstorm)
        96, 99 -> painterResource(id = R.drawable.thunderstorm_hail)
        else -> {
            painterResource(id = R.drawable.default_weather_pic)
        }
    }
}

/**
 * Composable that chooses a appropriate icon representing the apparent temperature.
 *
 * @param temperature - The temperature that defines which icon to display.
 * @return A [Painter] for the appropriate icon.
 */
@Composable
fun apparentWeatherIcons(temperature: Double): Painter {
    return when (temperature) {
        in -40.0..-15.0 -> painterResource(id = R.drawable.freezing)
        in -14.9..5.0 -> painterResource(id = R.drawable.cold)
        in 5.1..15.0 -> painterResource(id = R.drawable.warm)
        in 15.1..25.0 -> painterResource(id = R.drawable.sweating)
        in 25.1..40.0 -> painterResource(id = R.drawable.hot)
        else -> painterResource(id = R.drawable.man)
    }
}
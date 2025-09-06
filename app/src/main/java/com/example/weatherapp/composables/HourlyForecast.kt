package com.example.weatherapp.composables

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatherapp.dataclass.CurrentForecast
import com.example.weatherapp.dataclass.HourlyForecast
import com.example.weatherapp.viewmodel.ForecastViewModel
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.example.weatherapp.R

/**
 * Composable function which displays the hourly weather data for a specific city and date.
 * Fetches weather data from the [ForecastViewModel].
 *
 * @param date - the specified date for which the forecast is displayed.
 * @param city - the city for which the forecast is displayed.
 */
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HourlyForecast(date: String, city: String) {
    /** Shared ViewModel instance for weather data */
    val viewModel: ForecastViewModel = viewModel()
    /** Trigger fetch when composable is first launched or when the 'city' parameter changes. */
    LaunchedEffect(city) {
        viewModel.fetchWeather(city)
    }
    /** List of a hourly weather data fetched from ViewModel */
    val hourlyForecastList = viewModel.hourlyForecast
    /** List of a current weather data fetched from ViewModel */
    val currentForecastList = viewModel.currentForecast
    /** List of a daily weather data fetched from ViewModel */
    val dailyForecastList = viewModel.dailyForecast
    /** The current time in ("HH:mm") format. */
    val currentTime = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
    LazyColumn {
        item {
            Text(
                text = city.uppercase(),
                style = MaterialTheme.typography.displaySmall,
                modifier = Modifier.padding(start = 24.dp)
            )
            Text(
                text = "${date}",
                style = MaterialTheme.typography.displaySmall,
                modifier = Modifier.padding(start = 24.dp)
            )
        }
        item {
            if (dailyForecastList.isEmpty()) {
                Message(viewModel)
            } else {
                /** The first available day in the forecast list (today). */
                val today = dailyForecastList.first().daily.time[0]
                if (date == today) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (currentForecastList.isNotEmpty()) {
                            /** The current weather data for the ongoing day. */
                            val currentForecast = currentForecastList.first().current_weather
                            CurrentWeatherCard(currentForecast)
                        } else {
                            Text(text = "Current weather data not available")
                        }
                    }
                }
            }
        }
        item {
            LazyRow {
                items(hourlyForecastList) { hourlyForecastResponse ->
                    /** The hourly forecast data for a specific day. */
                    val hourlyForecast = hourlyForecastResponse.hourly
                    hourlyForecast.time.indices.forEach { index ->
                        /** The current timestamp in the forecast */
                        val time = hourlyForecast.time[index]
                        /** The first available day in the forecast list. Used to determine if the observed date is today. */
                        val today = dailyForecastList.first().daily.time[0]
                        if (time.contains(date)) {
                            if ((time.takeLast(5) >= currentTime && date == today) || date != today) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    WeatherCardHourly(
                                        hourlyForecast = hourlyForecast,
                                        index = index
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Composable that displays a card with hourly weather details for a specific time.
 * Displays:
 * - Time
 * - Temperature
 * - Weather Icon
 * - Apparent Temperature
 * - Wind Speed
 * - Relative humidity
 *
 * @param hourlyForecast - The hourly forecast data.
 * @param index - The index of the specified hourly forecast to be displayed.
 */
@Composable
fun WeatherCardHourly(hourlyForecast: HourlyForecast, index: Int) {
    Card (
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 5.dp,
                color = Color(0xFFFFC2E0),
                shape = RoundedCornerShape(12.dp)
            ),
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFECFF)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = hourlyForecast.time[index].takeLast(5),
                style = MaterialTheme.typography.titleLarge,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(15.dp))
            Row (
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painterResource(id = R.drawable.thermometer),
                    contentDescription = "Temperature",
                    modifier = Modifier.size(60.dp)
                )
                Text(
                    text = "${hourlyForecast.temperature_2m[index]} °C",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.Black
                )
            }

            Image(
                painter = getWeatherIcon(
                    code = hourlyForecast.weather_code[index],
                    time = hourlyForecast.time[index].takeLast(5)
                ),
                contentDescription = "Weather Icon"
            )
            Row (
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = apparentWeatherIcons(hourlyForecast.apparent_temperature[index]),
                    contentDescription = "Apparent Temperature",
                    modifier = Modifier.size(60.dp)
                )
                Text(
                    text = "${hourlyForecast.apparent_temperature[index]} °C",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.Black
                )
            }
            Row (
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painterResource(id = R.drawable.wind),
                    contentDescription = "Wind",
                    modifier = Modifier.size(50.dp)
                )
                Text(
                    text = "${"%.1f".format(hourlyForecast.wind_speed_10m[index] / 3.6)} m/s",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.Black
                )
            }
            Row (
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painterResource(id = R.drawable.humidity),
                    contentDescription = "Relative Humidity",
                    modifier = Modifier.size(40.dp)
                )
                Text(
                    text = "${hourlyForecast.relative_humidity_2m[index]} %",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.Black
                )
            }
        }
    }
}

/**
 * Composable that displays the current weather card.
 * Displays:
 * - Weather Icon
 * - Temperature
 * - Wind Speed
 *
 * @param currentForecast - The current weather data to be displayed.
 */
@Composable
fun CurrentWeatherCard(currentForecast: CurrentForecast) {
    Card (
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 5.dp,
                color = Color(0xFFFFC2E0),
                shape = RoundedCornerShape(12.dp)
            ),
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFECFF)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "NOW",
                style = MaterialTheme.typography.titleLarge,
                color = Color.Black
            )
            Image(
                painter = getWeatherIcon(
                    code = currentForecast.weathercode,
                    time = currentForecast.time.takeLast(5)
                ),
                contentDescription = "Weather Icon"
            )
            Row (
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painterResource(id = R.drawable.thermometer),
                    contentDescription = "Temperature",
                    modifier = Modifier.size(60.dp)
                )
                Text(
                    text = "${currentForecast.temperature} °C",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.Black
                )
            }
            Row (
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painterResource(id = R.drawable.wind),
                    contentDescription = "Wind Speed",
                    modifier = Modifier.size(60.dp)
                )
                Text(
                    text = "${"%.1f".format(currentForecast.windspeed / 3.6)} m/s",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.Black
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Image(
                painter = apparentWeatherIcons(currentForecast.temperature),
                contentDescription = "Apparent Temperature",
                modifier = Modifier.size(100.dp)
            )
        }
    }
}



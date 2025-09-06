package com.example.weatherapp.composables

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.weatherapp.dataclass.DailyForecast
import com.example.weatherapp.viewmodel.ForecastViewModel
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.example.weatherapp.R
import com.example.weatherapp.ui.theme.bristol
import java.time.LocalDate
import java.time.format.DateTimeFormatter


/**
 * Composable to display weekly weather data.
 * Display a text input field for user to search forecasts by city name.
 *
 * @param navController - NavController to navigate to the hourly forecast screen.
 */
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun WeekForecast(navController: NavController, viewModel: ForecastViewModel) {
    /** State variable for the input field */
    var input = remember { mutableStateOf("") }
    /** Store the state of gps to check if gps location is loaded. */
    val gpsReady by viewModel.isGPSLoaded
    /** List of daily forecast data retrieved from ViewModel. */
    val dailyForecastList = viewModel.dailyForecast
    /** Stores the city name of the current location. */
    val locationGPS = viewModel.locationGPS


    /** Triggers when gps location is fully loaded. */
    LaunchedEffect(dailyForecastList.isEmpty()) {
        if (viewModel.dailyForecast.isEmpty() && gpsReady) {
            viewModel.fetchWeather(viewModel.cityName.value)
        }
    }

    if (dailyForecastList.isEmpty()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Message(viewModel)
        }
    } else {
        LazyColumn {
            item {
                Row (
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = input.value,
                        onValueChange = { input.value = it },
                        label = { Text("Enter city name:") },
                        modifier = Modifier
                            .padding(10.dp)
                    )
                    Button(
                        onClick = {
                            viewModel.fetchWeather(input.value)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFFECFF),
                            contentColor = Color.Black
                        ),
                        border = BorderStroke(5.dp, Color(0xFFFFC2E0)),
                        modifier = Modifier.padding(horizontal = 13.dp)
                    ) {
                        Text(
                            text = "SEARCH",
                            fontFamily = bristol
                            )
                    }
                }
            }
            item {
                Column (
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${viewModel.displayName.value.uppercase()}",
                        style = MaterialTheme.typography.displaySmall,
                        modifier = Modifier.padding(start = 24.dp)
                    )
                    Button(
                        onClick = {
                            viewModel.fetchWeather(locationGPS.value)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFFECFF),
                            contentColor = Color.Black
                        ),
                        border = BorderStroke(5.dp, Color(0xFFFFC2E0)),
                        modifier = Modifier.padding(horizontal = 13.dp)
                    ) {
                        Text(text = "USE GPS LOCATION",
                            fontFamily = bristol
                        )
                    }
                }
            }
            items(dailyForecastList) { dailyForecastResponse ->
                /** Contains the daily weather data. */
                val dailyForecast = dailyForecastResponse.daily
                dailyForecast.time.indices.forEach { index ->
                    Box(modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        WeatherCard(
                            dailyForecast = dailyForecast,
                            index = index,
                            navController = navController,
                            city = viewModel.displayName.value)
                    }
                }
            }
        }
    }
}

/**
 * Composable to display a single day's forecast as a card.
 * Navigates to a detailed hourly forecast screen when clicked.
 *
 * @param dailyForecast - The daily weather data.
 * @param index - The index of the day in the forecast data.
 * @param navController - The navController used to navigate to the hourly forecast screen.
 * @param city - The name of the city for which the forecast is being shown.
 */
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun WeatherCard(dailyForecast: DailyForecast, index: Int, navController: NavController, city: String) {
    /** Gets the current date to determine if the forecast is for today. */
    val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
    Card (
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 5.dp,
                color = Color(0xFFFFC2E0),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable {
                navController.navigate("hourly/${dailyForecast.time[index]}/$city")
            },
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
            if (dailyForecast.time[index] == today) {
                Text(
                    text = "TODAY",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.Black
                )
            } else {
                Text(
                    text = "${dailyForecast.time[index]}",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.Black
                )
            }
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
                    text = "${dailyForecast.temperature_2m_mean[index]} °C",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.Black
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = apparentWeatherIcons(dailyForecast.apparent_temperature_mean[index]),
                    contentDescription = "Apparent Temperature",
                    modifier = Modifier.size(60.dp)
                )
                Text(
                    text = "${dailyForecast.apparent_temperature_mean[index]} °C",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.Black
                )
            }
            Image(
                painter = getWeatherIcon(
                    code = dailyForecast.weather_code[index],
                    time = dailyForecast.time[index].takeLast(5)
                ),
                contentDescription = "Weather Icon"
            )
            Row (
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painterResource(id = R.drawable.wind),
                    contentDescription = "Wind",
                    modifier = Modifier.size(50.dp)
                )
                Text(
                    text = "${"%.1f".format(dailyForecast.wind_speed_10m_max[index] / 3.6)} m/s",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.Black
                )
            }
            Row {
                Column {
                    Row (
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Min:",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(start = 8.dp),
                            color = Color.Black
                        )
                        Text(
                            text = "${dailyForecast.temperature_2m_min[index]} °C",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(end = 8.dp, start = 8.dp),
                            color = Color.Black


                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Row (
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Sunrise:",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(start = 8.dp),
                            color = Color.Black
                        )
                        Text(
                            text = " ${dailyForecast.sunrise[index].takeLast(5)}",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(end = 8.dp),
                            color = Color.Black
                        )
                    }
                }
                Column {
                    Row (
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Max:",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(start = 8.dp),
                            color = Color.Black
                        )
                        Text(
                            text = "${dailyForecast.temperature_2m_max[index]} °C",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(start = 8.dp),
                            color = Color.Black
                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Row (
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Sunset:",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(start = 8.dp),
                            color = Color.Black
                        )
                        Text(
                            text = "${dailyForecast.sunset[index].takeLast(5)}",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(start = 8.dp),
                            color = Color.Black
                        )
                    }
                }
            }
        }
    }
}

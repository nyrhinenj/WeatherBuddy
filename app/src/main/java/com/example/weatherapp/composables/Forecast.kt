package com.example.weatherapp.composables

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.weatherapp.utils.FetchCurrent
import com.example.weatherapp.viewmodel.ForecastViewModel

/**
 * Forecast composable that defines the navigation structure for the Weather App.
 * It uses the Jetpack Compose's [NavHost] to manage navigation and display different views.
 *
 * - WeekForecast: Displays the weekly 7-day forecast.
 * - HourlyForecast: Displays the hourly forecast for a specific day.
 *
 * On default the app starts by showing the weekly forecast for the current location if gps access is granted.
 */
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun Forecast(modifier: Modifier) {
    /** Initializes the NavController for between screens navigation. */
    val navController = rememberNavController()
    /** Define the ViewModel instance to be used. */
    var viewModel = ForecastViewModel()
    /** Defines the default city for the application. */
    val defaultCity = FetchCurrent(viewModel)

    Box(modifier = modifier.fillMaxSize()) {
        NavHost(navController = navController, startDestination = "week_forecast/${defaultCity}") {
            composable("week_forecast/{city}") {
                WeekForecast(navController = navController, viewModel)
            }
            composable("hourly/{date}/{city}") { backStackEntry ->
                /** Extracts the date argument from the route or uses the default value */
                val date = backStackEntry.arguments?.getString("date") ?: ""
                /** Extracts the city argument from the route or uses the default value. */
                val city = backStackEntry.arguments?.getString("city") ?: "defaultCity"
                HourlyForecast(date = date, city = city)
            }
        }
    }
}
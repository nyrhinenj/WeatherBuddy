/**
 * ViewModel that is responsible for fetching and storing weather data for specific coordinates.
 * Interacts with APIs to:
 * - fetch coordinates from a city name.
 * - fetch weather data based on coordinates.
 * Exposes data as observable state to the UI.
 */

package com.example.weatherapp.viewmodel

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.dataclass.CoordinatesResponse
import com.example.weatherapp.dataclass.CurrentForecastResponse
import com.example.weatherapp.dataclass.DailyForecastResponse
import com.example.weatherapp.dataclass.HourlyForecastResponse
import com.example.weatherapp.network.CoordinateService
import com.example.weatherapp.network.WeatherService
import kotlinx.coroutines.launch


/**
 * Viewmodel that handles fetching and storing daily, hourly and current forecasts.
 * Gets coordinates for the provided city name.
 */

class ForecastViewModel : ViewModel() {

    /** Internal state list storing daily forecast responses. */
    private val _dailyForecast: SnapshotStateList<DailyForecastResponse> = mutableStateListOf()
    /** public accessor for daily forecast. */
    val dailyForecast: List<DailyForecastResponse> get() = _dailyForecast

    /** Internal state list storing hourly forecast responses. */
    private val _hourlyWeather: SnapshotStateList<HourlyForecastResponse> = mutableStateListOf()
    /** public accessor for hourly forecast. */
    val hourlyForecast: List<HourlyForecastResponse> get() = _hourlyWeather

    /** Internal state list storing current forecast responses. */
    private val _currentWeather: SnapshotStateList<CurrentForecastResponse> = mutableStateListOf()
    /** public accessor for current forecast. */
    val currentForecast: List<CurrentForecastResponse> get() = _currentWeather

    /** Stores the user input city name. */
    var cityName = mutableStateOf("Seinäjoki")
        private set
    /** Stores the city's display name. */
    var displayName = mutableStateOf("")
        private set
    /** Stores the gps state. */
    var isGPSLoaded = mutableStateOf(false)
        private set

    /** Stores the city name of the GPS location. */
    var locationGPS = mutableStateOf("")
        private set


    /**
     * Function to fetch weather data for a specified city.
     * - Resolves coordinates from the city name.
     * - Updates the display name.
     * - Fetches forecasts based on the coordinates.
     *
     * @param city - the city name provided by the user.
     */
    fun fetchWeather(city: String) {
        cityName.value = city
        viewModelScope.launch {
            try {
                /** Make a network request to get the coordinates for the city */
                val coordinatesResult: List<CoordinatesResponse> = CoordinateService.service.getCoordinates(city)
                /** Stores the result from the network request */
                val result = coordinatesResult.firstOrNull()
                if (result != null) {
                    displayName.value = result.display_name.split(",")[0]
                    /** The latitude for the city */
                    val latitude = result.lat.toDouble()
                    /** The longitude for the city */
                    val longitude = result.lon.toDouble()
                    fetchWeatherData(latitude, longitude)
                } else {
                    Log.e("FETCHWEATHER", "No coordinates found for '${city}'")
                }
            } catch(e: Exception) {
                Log.e("FETCHWEATHER", "Error while fetching coordinates: ${e.message}")
            }
        }
    }

    /**
     * Function to fetch city name for coordinates.
     * - Resolves city name based on coordinates.
     * - Updates the display name.
     *
     * @param lat - the latitude of the location.
     * @param lon - the longitude of the location.
     */
    fun fetchCity(lat: Double, lon: Double) {
        viewModelScope.launch {
            try {
                /** Make a network request to get the city name for location */
                val cityResult = CoordinateService.service.getCity(lat, lon)
                /** Store the result from the network request */
                val result = cityResult
                if (result != null) {
                    /** Extract the city name */
                    val resolvedCity = result.address.city
                        ?: result.address.town
                        ?: result.address.village
                        ?: result.display_name.split(",").last().trim()
                    cityName.value = resolvedCity.uppercase()
                    displayName.value = resolvedCity.uppercase()
                    locationGPS.value = resolvedCity
                    fetchWeatherData(lat, lon)
                    isGPSLoaded.value = true
                } else {
                    Log.e("FETCHCITY", "No city found for coordinates: ${lat}, ${lon}")
                }
            } catch (e: Exception) {
                Log.e("FETCHCITY", "Error while fetching city name: ${e.message}")
            }
        }
    }

    /**
     * Fetches weather data for given coordinates.
     * - Daily forecast data to get average data for the next 7-days.
     * - Hourly forecast data to get hourly data for the next 7-days.
     * - Current forecast data to get the current weather.
     *
     * Updates the corresponding state lists.
     *
     * @param latitude - The latitude of the location.
     * @param longitude - The longitude of the location.
     */
    private suspend fun fetchWeatherData(latitude: Double, longitude: Double) {
        try {
            /** Make a network request to get daily data */
            val dailyResponse = WeatherService.service.getDailyForecast(
                latitude = latitude,
                longitude = longitude,
                timezone = "auto"
            )
            _dailyForecast.clear()
            _dailyForecast.add(dailyResponse)
        } catch (e: Exception) {
            Log.e("DAILY", "Error while fetching daily weather details: ${e.message}")
        }

        try {
            /** Make a network request to get hourly data */
            val hourlyResponse = WeatherService.service.getHourlyForecast(
                latitude = latitude,
                longitude = longitude,
                timezone = "auto"
            )

            _hourlyWeather.clear()
            _hourlyWeather.add(hourlyResponse)
        } catch (e: Exception) {
            Log.e("HOURLY", "Error while fetching hourly weather details: ${e.message}")
        }

        try {
            /** Make a network request to get current data */
            val currentResponse = WeatherService.service.getCurrentForecast(
                latitude = latitude,
                longitude = longitude,
                timezone = "auto"
            )
            _currentWeather.clear()
            _currentWeather.add(currentResponse)
        } catch (e: Exception) {
            Log.e("CURRENT", "Error while fetching current weather details: ${e.message}")
        }
    }
}
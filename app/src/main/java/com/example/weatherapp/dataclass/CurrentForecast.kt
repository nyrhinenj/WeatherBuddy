package com.example.weatherapp.dataclass

/**
 * Response wrapper for the data received from the API.
 * Contains [CurrentForecast] instance which holds current data.
 */
data class CurrentForecastResponse(val current_weather: CurrentForecast)

/**
 * Data class representing current weather data.
 *
 * @property time - ISO 8601 timestamp (e.g. "2025-04-29T15:00").
 * @property temperature - Current temperature value (°C).
 * @property windspeed - Current wind speed (km/h).
 * @property weathercode - current weather condition code (Detailed information of the code meanings available in the API documentation).
 *
 */
data class CurrentForecast(
    val time: String,
    val temperature: Double,
    val windspeed: Double,
    val weathercode: Int
)

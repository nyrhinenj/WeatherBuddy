package com.example.weatherapp.dataclass

/**
 * Response wrapper for the data received from the API.
 * Contains [HourlyForecast] instance which holds hourly data.
 */
data class HourlyForecastResponse(val hourly: HourlyForecast)

/**
 * Data class representing hourly weather data.
 *
 * @property time - List of ISO 8601 timestamps (e.g. "2025-04-29T15:00").
 * @property temperature_2m - Hourly temperature values (°C).
 * @property apparent_temperature - Hourly 'feels like' temperatures (°C).
 * @property wind_speed_10m - Hourly wind speeds (km/h).
 * @property relative_humidity_2m - Hourly humidity values (%).
 * @property weather_code - Hourly weather condition codes (Detailed information of the code meanings available in the API documentation).
 */
data class HourlyForecast(
    val time: List<String>,
    val temperature_2m: List<Double>,
    val apparent_temperature: List<Double>,
    val wind_speed_10m: List<Double>,
    val relative_humidity_2m: List<Double>,
    val weather_code: List<Int>
)

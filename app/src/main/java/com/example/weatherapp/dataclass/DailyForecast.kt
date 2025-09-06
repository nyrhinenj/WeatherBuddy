package com.example.weatherapp.dataclass

/**
 * Response wrapper for the data received from the API.
 * Contains [DailyForecast] instance which holds daily data.
 */
data class DailyForecastResponse(val daily: DailyForecast)

/**
 * Data class representing daily weather data.
 *
 * @property time - List of ISO 8601 timestamps (e.g. "2025-04-29T15:00").
 * @property temperature_2m_max - Days max temperature value (°C).
 * @property temperature_2m_min - Days min temperature value (°C).
 * @property temperature_2m_mean - Days mean temperature value (°C).
 * @property apparent_temperature_mean - Days 'feel like' mean temperature value (°C).
 * @property weather_code - Daily weather condition codes (Detailed information of the code meanings available in the API documentation).
 * @property sunrise - Daily sunrise time (e.g. "2025-04-29T5:30").
 * @property sunset - Daily sunset time (e.g. "2025-04-29T21:45").
 * @property wind_speed_10m_max: Days max wind speed (km/h).
 */
data class DailyForecast(
    val time: List<String>,
    val temperature_2m_max: List<Double>,
    val temperature_2m_min: List<Double>,
    val temperature_2m_mean: List<Double>,
    val apparent_temperature_mean: List<Double>,
    val weather_code: List<Int>,
    val sunrise: List<String>,
    val sunset: List<String>,
    val wind_speed_10m_max: List<Double>
)


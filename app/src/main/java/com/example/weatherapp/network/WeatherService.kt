/**
 * Defines the API interface to:
 * - Fetch weather data from the Open-Meteo API.
 * - Fetch coordinates for the specified city name from Nominatim OpenStreetMap.
 *
 * Includes endpoints for:
 * - Daily forecast
 * - Hourly forecast
 * - Current forecast
 * - Coordinates
 */

package com.example.weatherapp.network

import com.example.weatherapp.dataclass.CityResponse
import com.example.weatherapp.dataclass.CoordinatesResponse
import com.example.weatherapp.dataclass.CurrentForecastResponse
import com.example.weatherapp.dataclass.DailyForecastResponse
import com.example.weatherapp.dataclass.HourlyForecastResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit interface for Open-Meteo API.
 */
interface WeatherService {
    /** Singleton instance of the WeatherService using Retrofit. */
    companion object {
        val service: WeatherService by lazy {
            Retrofit.Builder()
                .baseUrl("https://api.open-meteo.com/v1/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(WeatherService::class.java)
        }
    }
    /** Fetches daily forecast data.
     *
     * @param latitude - The latitude of the location.
     * @param longitude - The longitude of the location.
     * @param timezone - The timezone used for the forecast data.
     * @param daily - List of daily parameters to include in the response.
     * @return [DailyForecastResponse] object that contains daily weather data:
     * - min temperature
     * - max temperature
     * - mean temperature
     * - apparent temperatures
     * - weather code
     * - sunrise
     * - sunset
     * - wind speed
     */
    @GET("forecast")
    suspend fun getDailyForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("timezone") timezone: String = "auto",
        @Query("daily") daily : String = "temperature_2m_max,temperature_2m_mean,temperature_2m_min," +
                "apparent_temperature_mean,weather_code,sunrise,sunset,wind_speed_10m_max"
    ): DailyForecastResponse

    /** Fetches hourly forecast data.
     *
     * @param latitude - The latitude of the location.
     * @param longitude - The longitude of the location.
     * @param timezone - The timezone used for the forecast data.
     * @param hourly - List of hourly parameters to include in the response.
     * @return [HourlyForecastResponse] object that contains hourly weather data:
     * - temperature
     * - apparent temperature
     * - wind speed
     * - relative humidity
     * - weather code
     */
    @GET("forecast")
    suspend fun getHourlyForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("timezone") timezone: String = "auto",
        @Query("hourly") hourly: String = "temperature_2m,apparent_temperature," +
                "wind_speed_10m,relative_humidity_2m,weather_code"
    ): HourlyForecastResponse

    /** Fetches current forecast data.
     *
     * @param latitude - The latitude of the location.
     * @param longitude - The longitude of the location.
     * @param timezone - The timezone used for the forecast data.
     * @param current_weather - Flag to request the current weather for the location.
     * @return [CurrentForecastResponse] object that contains current weather data:
     * - temperature
     * - wind speed
     * - weather code
     */
    @GET("forecast")
    suspend fun getCurrentForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("timezone") timezone: String = "auto",
        @Query("current_weather") current_weather: Boolean = true
    ): CurrentForecastResponse
}

/** Retrofit instance for Nominatim OpenStreetMap. */
interface CoordinateService {
    /** Singleton instance of the CoordinateService using Retrofit. */
    companion object {
        val service: CoordinateService by lazy {
            Retrofit.Builder()
                .baseUrl("https://nominatim.openstreetmap.org/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(CoordinateService::class.java)
        }
    }

    /** Fetches the coordinates based on city name.
     *
     * @param city - The city name to search for.
     * @param format - Response format (json).
     * @return A list of [CoordinatesResponse] objects:
     * - latitude
     * - longitude
     * - display name
     */
    @GET("search")
    suspend fun getCoordinates(
        @Query("q") city: String,
        @Query("format") format: String = "json"
    ): List<CoordinatesResponse>

    /** Fetches the city name based on coordinates.
     *
     * @param latitude - The latitude of the location.
     * @param longitude - The longitude of the location.
     * @param format - Response format (json).
     * @return A list of [CoordinatesResponse] objects:
     * - latitude
     * - longitude
     * - display name
     */
    @GET("reverse")
    suspend fun getCity(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("format") format: String = "json"
    ): CityResponse
}


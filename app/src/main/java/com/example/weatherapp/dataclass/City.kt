package com.example.weatherapp.dataclass

/**
 * Response wrapper for the data received from the API.
 * Contains [Address] instance which holds location data.
 *
 * @property display_name - The name that is displayed for the city.
 * @property address - The specific address for the location.
 */
data class CityResponse(
    val display_name: String,
    val address: Address
)
/**
 * Data class representing location data.
 *
 * @property city - The city name of the location.
 * @property town - The town name of the location.
 * @property village - The village name of the location.
 *
 */
data class Address(
    val city: String? = null,
    val town: String? = null,
    val village: String? = null
)

package com.example.weatherapp.dataclass

/**
 * Data class representing location data.
 *
 * @property lat - Latitude of the location as a string.
 * @property lon - Longitude of the location as a string.
 * @property display_name - Display name of the location (e.g. "Tampere, Tampere sub-region, Pirkanmaa, Mainland Finland, Finland").
 *
 */
data class CoordinatesResponse(
    val lat: String,
    val lon: String,
    val display_name: String
)

package com.bonial.brochureviewer.domain.model

/**
 * Domain model representing a geographic location.
 *
 * @property latitude Latitude coordinate
 * @property longitude Longitude coordinate
 */
data class Location(
    val latitude: Double,
    val longitude: Double
) {
    init {
        require(latitude in -90.0..90.0) { "Latitude must be between -90 and 90" }
        require(longitude in -180.0..180.0) { "Longitude must be between -180 and 180" }
    }

    companion object {
        /**
         * Creates a Location from nullable coordinates
         * @return Location if both coordinates are valid, null otherwise
         */
        fun fromNullable(latitude: Double?, longitude: Double?): Location? {
            return if (latitude != null && longitude != null) {
                try {
                    Location(latitude, longitude)
                } catch (e: IllegalArgumentException) {
                    null
                }
            } else {
                null
            }
        }
    }
}

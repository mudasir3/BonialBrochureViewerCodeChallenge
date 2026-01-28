package com.bonial.brochureviewer.domain.model

/**
 * Domain model representing a brochure.
 * This is the core business model used throughout the application.
 *
 * @property id Unique identifier for the brochure
 * @property retailerName Name of the retailer
 * @property imageUrl URL of the brochure image (nullable if unavailable)
 * @property isPremium Whether this is a premium brochure (determines layout)
 * @property distanceInKm Distance from user location in kilometers (nullable if location unavailable)
 * @property latitude Latitude of the brochure location
 * @property longitude Longitude of the brochure location
 */
data class Brochure(
    val id: String,
    val retailerName: String,
    val imageUrl: String?,
    val isPremium: Boolean,
    val distanceInKm: Double?,
    val latitude: Double?,
    val longitude: Double?
) {
    /**
     * Checks if the brochure has a valid image URL
     */
    fun hasImage(): Boolean = !imageUrl.isNullOrBlank()

    /**
     * Checks if the brochure has location data
     */
    fun hasLocation(): Boolean = latitude != null && longitude != null

    /**
     * Checks if the brochure is within a specified distance
     * @param maxDistanceKm Maximum distance in kilometers
     * @return true if within distance or distance is unknown
     */
    fun isWithinDistance(maxDistanceKm: Double): Boolean {
        return distanceInKm == null || distanceInKm <= maxDistanceKm
    }
}

package com.bonial.brochureviewer.domain.usecase

import com.bonial.brochureviewer.domain.model.Location
import javax.inject.Inject
import kotlin.math.*

/**
 * Use case for calculating distance between two geographic locations.
 * Uses the Haversine formula for accurate distance calculation.
 */
class CalculateDistanceUseCase @Inject constructor() {

    /**
     * Calculates the distance between two locations using the Haversine formula.
     *
     * @param from Starting location
     * @param to Destination location
     * @return Distance in kilometers
     */
    operator fun invoke(from: Location, to: Location): Double {
        return calculateHaversineDistance(
            lat1 = from.latitude,
            lon1 = from.longitude,
            lat2 = to.latitude,
            lon2 = to.longitude
        )
    }

    /**
     * Haversine formula implementation for calculating great-circle distance.
     * More accurate than simple Euclidean distance for geographic coordinates.
     *
     * @param lat1 Latitude of first point in degrees
     * @param lon1 Longitude of first point in degrees
     * @param lat2 Latitude of second point in degrees
     * @param lon2 Longitude of second point in degrees
     * @return Distance in kilometers
     */
    private fun calculateHaversineDistance(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val earthRadiusKm = 6371.0

        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)

        val lat1Rad = Math.toRadians(lat1)
        val lat2Rad = Math.toRadians(lat2)

        val a = sin(dLat / 2).pow(2) +
                sin(dLon / 2).pow(2) *
                cos(lat1Rad) *
                cos(lat2Rad)

        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return earthRadiusKm * c
    }
}

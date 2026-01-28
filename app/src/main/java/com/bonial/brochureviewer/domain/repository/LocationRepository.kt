package com.bonial.brochureviewer.domain.repository

import com.bonial.brochureviewer.domain.model.Location
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for location operations.
 */
interface LocationRepository {
    /**
     * Observes the current user location.
     *
     * @return Flow of Location updates or null if unavailable
     */
    fun observeLocation(): Flow<Location?>

    /**
     * Gets the current user location as a single value.
     *
     * @return Current location or null if unavailable
     */
    suspend fun getCurrentLocation(): Location?

    /**
     * Checks if location permission is granted.
     *
     * @return true if permission is granted
     */
    suspend fun hasLocationPermission(): Boolean
}

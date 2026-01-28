package com.bonial.brochureviewer.domain.usecase

import com.bonial.brochureviewer.domain.model.Brochure
import com.bonial.brochureviewer.domain.model.Location
import com.bonial.brochureviewer.domain.repository.BrochureRepository
import com.bonial.brochureviewer.domain.repository.LocationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import timber.log.Timber
import javax.inject.Inject

/**
 * Use case for retrieving and processing brochures.
 * Handles business logic for fetching, filtering, and enriching brochure data.
 */
class GetBrochuresUseCase @Inject constructor(
    private val brochureRepository: BrochureRepository,
    private val locationRepository: LocationRepository,
    private val calculateDistanceUseCase: CalculateDistanceUseCase
) {

    /**
     * Executes the use case to get brochures with optional distance filtering.
     *
     * @param maxDistanceKm Maximum distance in kilometers for filtering (null = no filter)
     * @return Flow emitting Result with list of brochures
     */
    operator fun invoke(maxDistanceKm: Double? = null): Flow<Result<List<Brochure>>> = flow {
        Timber.d("GetBrochuresUseCase: Starting with maxDistance=$maxDistanceKm km")

        // Fetch brochures from repository
        val brochuresResult = brochureRepository.getBrochures()

        brochuresResult.fold(
            onSuccess = { brochures ->
                Timber.d("GetBrochuresUseCase: Fetched ${brochures.size} brochures")

                // If distance filtering is requested, get user location
                val userLocation = if (maxDistanceKm != null) {
                    locationRepository.getCurrentLocation()
                } else {
                    null
                }

                // Process brochures: calculate distances and filter
                val processedBrochures = processBrochures(
                    brochures = brochures,
                    userLocation = userLocation,
                    maxDistanceKm = maxDistanceKm
                )

                Timber.d("GetBrochuresUseCase: Processed ${processedBrochures.size} brochures")
                emit(Result.success(processedBrochures))
            },
            onFailure = { error ->
                Timber.e(error, "GetBrochuresUseCase: Failed to fetch brochures")
                emit(Result.failure(error))
            }
        )
    }

    /**
     * Processes brochures by calculating distances and applying filters.
     *
     * @param brochures List of brochures to process
     * @param userLocation User's current location (null if unavailable)
     * @param maxDistanceKm Maximum distance filter (null if no filter)
     * @return Processed and filtered list of brochures
     */
    private fun processBrochures(
        brochures: List<Brochure>,
        userLocation: Location?,
        maxDistanceKm: Double?
    ): List<Brochure> {
        return brochures
            .map { brochure ->
                // Calculate distance if both user location and brochure location are available
                val distance = if (userLocation != null && brochure.hasLocation()) {
                    val brochureLocation = Location(
                        latitude = brochure.latitude!!,
                        longitude = brochure.longitude!!
                    )
                    calculateDistanceUseCase(userLocation, brochureLocation)
                } else {
                    brochure.distanceInKm
                }

                // Return brochure with updated distance
                brochure.copy(distanceInKm = distance)
            }
            .filter { brochure ->
                // Apply distance filter if specified
                if (maxDistanceKm != null) {
                    brochure.isWithinDistance(maxDistanceKm)
                } else {
                    true
                }
            }
            .sortedBy { it.distanceInKm ?: Double.MAX_VALUE } // Sort by distance, unknowns at end
    }
}

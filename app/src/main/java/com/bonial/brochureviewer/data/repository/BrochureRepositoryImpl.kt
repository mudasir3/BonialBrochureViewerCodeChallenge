package com.bonial.brochureviewer.data.repository

import com.bonial.brochureviewer.data.mapper.BrochureMapper
import com.bonial.brochureviewer.data.remote.BrochureRemoteDataSource
import com.bonial.brochureviewer.domain.model.Brochure
import com.bonial.brochureviewer.domain.repository.BrochureRepository
import timber.log.Timber
import javax.inject.Inject

/**
 * Implementation of BrochureRepository.
 * Coordinates data fetching and transformation between data sources and domain layer.
 */
class BrochureRepositoryImpl @Inject constructor(
    private val remoteDataSource: BrochureRemoteDataSource
) : BrochureRepository {

    /**
     * Fetches all available brochures from the remote data source.
     * Maps DTOs to domain models and handles errors.
     *
     * @return Result containing list of brochures or error
     */

    override suspend fun getBrochures(): Result<List<Brochure>> = try {
        Timber.d("BrochureRepository: Fetching brochures")

        val response = remoteDataSource.getShelfData()
        val brochures = BrochureMapper.toDomainList(response)
        Timber.d("BrochureRepository: Successfully fetched ${brochures.size} brochures")

        Result.success(brochures)
    } catch (e: Exception) {
        Timber.e(e, "BrochureRepository: Failed to fetch brochures")

        Result.failure(e)
    }
}

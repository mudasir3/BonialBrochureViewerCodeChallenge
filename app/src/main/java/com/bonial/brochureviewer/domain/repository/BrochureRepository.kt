package com.bonial.brochureviewer.domain.repository

import com.bonial.brochureviewer.domain.model.Brochure

/**
 * Repository interface for brochure data operations.
 * Follows the Repository pattern to abstract data sources from business logic.
 */
interface BrochureRepository {
    /**
     * Fetches all available brochures from the data source.
     *
     * @return Result containing list of brochures or error
     */
    suspend fun getBrochures(): Result<List<Brochure>>
}

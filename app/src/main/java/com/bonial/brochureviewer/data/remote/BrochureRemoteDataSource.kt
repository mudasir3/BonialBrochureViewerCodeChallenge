package com.bonial.brochureviewer.data.remote

import com.bonial.brochureviewer.data.remote.dto.ShelfResponseDto

/**
 * Interface for remote brochure data source.
 * Abstracts the network implementation details.
 */
interface BrochureRemoteDataSource {
    /**
     * Fetches shelf data from the remote API.
     *
     * @return ShelfResponseDto containing all items
     * @throws Exception if network request fails
     */
    suspend fun getShelfData(): ShelfResponseDto
}

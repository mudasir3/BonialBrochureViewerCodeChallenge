package com.bonial.brochureviewer.data.remote

import com.bonial.brochureviewer.data.remote.dto.ShelfResponseDto
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.request
import io.ktor.http.*
import timber.log.Timber
import javax.inject.Inject

/**
 * Ktor implementation of BrochureRemoteDataSource.
 * Handles HTTP requests to the brochure API.
 */
class BrochureRemoteDataSourceImpl @Inject constructor(
    private val httpClient: HttpClient
) : BrochureRemoteDataSource {

    companion object {
        private const val BASE_URL = "https://mobile-s3-test-assets.aws-sdlc-bonial.com"
        private const val SHELF_ENDPOINT = "/shelf.json"
    }

    /**
     * Fetches shelf data from the remote API using Ktor.
     *
     * @return ShelfResponseDto containing all items
     * @throws Exception if network request fails
     */
    override suspend fun getShelfData(): ShelfResponseDto {
        Timber.d("Fetching shelf data from: $BASE_URL$SHELF_ENDPOINT")

        return try {
            val response = httpClient.get {
                url {
                    protocol = URLProtocol.HTTPS
                    host = "mobile-s3-test-assets.aws-sdlc-bonial.com"
                    path(SHELF_ENDPOINT)
                }
                contentType(ContentType.Application.Json)
            }

            val shelfResponse = response.body<ShelfResponseDto>()
            Timber.d("Successfully fetched ${shelfResponse.embedded.contents.size} items")
            shelfResponse
        } catch (e: Exception) {
            Timber.e(e, "Failed to fetch shelf data")
            throw e
        }
    }
}

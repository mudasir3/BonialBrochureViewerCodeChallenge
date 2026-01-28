package com.bonial.brochureviewer.data.mapper

import com.bonial.brochureviewer.data.remote.dto.BrochureContentDto
import com.bonial.brochureviewer.data.remote.dto.ShelfItemDto
import com.bonial.brochureviewer.data.remote.dto.ShelfResponseDto
import com.bonial.brochureviewer.domain.model.Brochure
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromJsonElement
import timber.log.Timber

/**
 * Mapper to convert data layer DTOs to domain models.
 * Handles the transformation and validation of data.
 */
object BrochureMapper {

    private const val CONTENT_TYPE_BROCHURE = "brochure"
    private const val CONTENT_TYPE_BROCHURE_PREMIUM = "brochurePremium"

    private val allowedTypes = setOf(CONTENT_TYPE_BROCHURE,CONTENT_TYPE_BROCHURE_PREMIUM)

    private val json = Json {
        ignoreUnknownKeys = true
    }

    /**
     * Maps a list of ShelfItemDto to domain Brochure models.
     * Filters only brochure and brochurePremium content types.
     *
     * @param items List of shelf items from API
     * @return List of valid Brochure domain models
     */


    fun toDomainList(response: ShelfResponseDto): List<Brochure> {
        return response.embedded.contents
            .filter { it.contentType in allowedTypes }
            .mapNotNull { item ->
                val contentElement = item.content ?: return@mapNotNull null
                // Convert JsonElement → BrochureContentDto
                val brochureDto = runCatching {
                    json.decodeFromJsonElement<BrochureContentDto>(contentElement)
                }.onFailure {
                    Timber.e(it, "Failed to decode brochure content: $contentElement")
                }.getOrNull() ?: return@mapNotNull null

                Brochure(
                    id = brochureDto.id.toString(),
                    retailerName = brochureDto.publisher.name,
                    imageUrl = brochureDto.brochureImage,
                    isPremium = item.contentType == "brochurePremium",
                    distanceInKm = brochureDto.distance,
                    latitude = brochureDto.closestStore?.latitude,
                    longitude = brochureDto.closestStore?.longitude
                )
            }
    }

    /**
     * Maps a single ShelfItemDto to a Brochure domain model.
     *
     * @param dto The shelf item DTO
     * @return Brochure domain model or null if invalid
     */
    fun toDomain(dto: ShelfItemDto): Brochure? {
        // Validate required fields
        val id = dto.id ?: return null
        val retailerName = dto.retailer?.name ?: return null
        val contentType = dto.contentType ?: return null

        if (!isValidBrochureType(contentType)) {
            return null
        }

        val isPremium = contentType == CONTENT_TYPE_BROCHURE_PREMIUM

        // Extract image URL (prefer brochure image, fallback to retailer logo)
        val imageUrl = dto.brochure?.image ?: dto.retailer?.logo

        // Extract location data
        val latitude = dto.location?.lat
        val longitude = dto.location?.lng

        return Brochure(
            id = id,
            retailerName = retailerName,
            imageUrl = imageUrl,
            isPremium = isPremium,
            distanceInKm = null, // Will be calculated later if needed
            latitude = latitude,
            longitude = longitude
        )
    }

    /**
     * Checks if the content type is a valid brochure type.
     *
     * @param contentType The content type string
     * @return true if it's a brochure or brochurePremium
     */
    private fun isValidBrochureType(contentType: String?): Boolean {
        return contentType == CONTENT_TYPE_BROCHURE || 
               contentType == CONTENT_TYPE_BROCHURE_PREMIUM
    }
}

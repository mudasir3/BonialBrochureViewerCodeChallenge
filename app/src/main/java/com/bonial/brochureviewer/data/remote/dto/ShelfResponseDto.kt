package com.bonial.brochureviewer.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/**
 * Data Transfer Object for the shelf API response.
 * Represents the JSON structure from the API.
 */
@Serializable
data class ShelfResponseDto(
    @SerialName("_embedded")
    val embedded: EmbeddedDto
)

@Serializable
data class EmbeddedDto(
    @SerialName("contents")
    val contents: List<ShelfContentDto>
)

@Serializable
data class ShelfContentDto(
    @SerialName("contentType")
    val contentType: String,

    @SerialName("content")
    val content: JsonElement? = null
)

@Serializable
data class BrochureContentDto(
    @SerialName("id")
    val id: Long,

    @SerialName("brochureImage")
    val brochureImage: String?,

    @SerialName("distance")
    val distance: Double?,

    @SerialName("publisher")
    val publisher: PublisherDto,

    @SerialName("closestStore")
    val closestStore: StoreDto? = null
)


@Serializable
data class ContentDto(
    @SerialName("id")
    val id: Long,

    @SerialName("title")
    val title: String,

    @SerialName("brochureImage")
    val brochureImage: String?,

    @SerialName("pageCount")
    val pageCount: Int,

    @SerialName("distance")
    val distance: Double?,

    @SerialName("publisher")
    val publisher: PublisherDto,

    @SerialName("closestStore")
    val closestStore: StoreDto? = null
)


@Serializable
data class PublisherDto(
    @SerialName("id")
    val id: String,

    @SerialName("name")
    val name: String
)

@Serializable
data class StoreDto(
    @SerialName("latitude")
    val latitude: Double,

    @SerialName("longitude")
    val longitude: Double
)


/**
 * Data Transfer Object for individual shelf items.
 */
@Serializable
data class ShelfItemDto(
    @SerialName("id")
    val id: String? = null,

    @SerialName("contentType")
    val contentType: String? = null,

    @SerialName("retailer")
    val retailer: RetailerDto? = null,

    @SerialName("brochure")
    val brochure: BrochureDto? = null,

    @SerialName("location")
    val location: LocationDto? = null
)

/**
 * Data Transfer Object for retailer information.
 */
@Serializable
data class RetailerDto(
    @SerialName("id")
    val id: String? = null,

    @SerialName("name")
    val name: String? = null,

    @SerialName("logo")
    val logo: String? = null
)

/**
 * Data Transfer Object for brochure information.
 */
@Serializable
data class BrochureDto(
    @SerialName("id")
    val id: String? = null,

    @SerialName("title")
    val title: String? = null,

    @SerialName("image")
    val image: String? = null,

    @SerialName("pageCount")
    val pageCount: Int? = null,

    @SerialName("validFrom")
    val validFrom: String? = null,

    @SerialName("validUntil")
    val validUntil: String? = null
)

/**
 * Data Transfer Object for location information.
 */
@Serializable
data class LocationDto(
    @SerialName("lat")
    val lat: Double? = null,

    @SerialName("lng")
    val lng: Double? = null,

    @SerialName("address")
    val address: String? = null
)

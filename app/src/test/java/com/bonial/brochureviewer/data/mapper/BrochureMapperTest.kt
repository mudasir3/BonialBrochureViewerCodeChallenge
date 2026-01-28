package com.bonial.brochureviewer.data.mapper

import com.bonial.brochureviewer.data.remote.dto.*
import com.google.common.truth.Truth.assertThat
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import org.junit.Test

/**
 * Unit tests for BrochureMapper.
 * Tests DTO to domain model mapping logic.
 */
class BrochureMapperTest {

    private fun brochureContentJson(
        id: Long = 1,
        retailerName: String = "Test Retailer",
        image: String? = "http://example.com/brochure.jpg",
        distance: Double? = null,
        lat: Double? = 52.52,
        lng: Double? = 13.405
    ): JsonElement {
        return Json.parseToJsonElement(
            """
        {
          "id": $id,
          "brochureImage": ${image?.let { "\"$it\"" } ?: "null"},
          "distance": ${distance ?: "null"},
          "publisher": {
            "name": "$retailerName"
          },
          "closestStore": ${
                if (lat != null || lng != null)
                    """{ "latitude": $lat, "longitude": $lng }"""
                else "null"
            }
        }
        """.trimIndent()
        )
    }

    @Test
    fun `toDomain maps valid brochure item correctly`() {
        val response = ShelfResponseDto(
            embedded = EmbeddedDto(
                contents = listOf(
                    ShelfContentDto(
                        contentType = "brochure",
                        content = brochureContentJson()
                    )
                )
            )
        )

        val result = BrochureMapper.toDomainList(response)

        assertThat(result).hasSize(1)
        val brochure = result.first()

        assertThat(brochure.id).isEqualTo("1")
        assertThat(brochure.retailerName).isEqualTo("Test Retailer")
        assertThat(brochure.imageUrl).isEqualTo("http://example.com/brochure.jpg")
        assertThat(brochure.isPremium).isFalse()
        assertThat(brochure.latitude).isEqualTo(52.52)
        assertThat(brochure.longitude).isEqualTo(13.405)
    }


    @Test
    fun `toDomain maps premium brochure correctly`() {
        val response = ShelfResponseDto(
            embedded = EmbeddedDto(
                contents = listOf(
                    ShelfContentDto(
                        contentType = "brochurePremium",
                        content = brochureContentJson()
                    )
                )
            )
        )

        val result = BrochureMapper.toDomainList(response)

        assertThat(result).hasSize(1)
        assertThat(result.first().isPremium).isTrue()
    }

    @Test
    fun `toDomainList filters invalid content types`() {
        val response = ShelfResponseDto(
            embedded = EmbeddedDto(
                contents = listOf(
                    ShelfContentDto(
                        contentType = "other",
                        content = brochureContentJson()
                    ),
                    ShelfContentDto(
                        contentType = "brochure",
                        content = brochureContentJson(id = 2)
                    )
                )
            )
        )

        val result = BrochureMapper.toDomainList(response)

        assertThat(result).hasSize(1)
        assertThat(result.first().id).isEqualTo("2")
    }

    @Test
    fun `toDomainList skips items with invalid json`() {
        val response = ShelfResponseDto(
            embedded = EmbeddedDto(
                contents = listOf(
                    ShelfContentDto(
                        contentType = "brochure",
                        content = Json.parseToJsonElement("""{ "invalid": true }""")
                    )
                )
            )
        )

        val result = BrochureMapper.toDomainList(response)

        assertThat(result).isEmpty()
    }


    @Test
    fun `toDomain returns null when content type is invalid`() {
        // Given
        val dto = ShelfItemDto(
            id = "123",
            contentType = "other",
            retailer = RetailerDto(name = "Test Retailer"),
            brochure = null,
            location = null
        )

        // When
        val result = BrochureMapper.toDomain(dto)

        // Then
        assertThat(result).isNull()
    }

    @Test
    fun `toDomain handles null location gracefully`() {
        // Given
        val dto = ShelfItemDto(
            id = "123",
            contentType = "brochure",
            retailer = RetailerDto(name = "Test Retailer"),
            brochure = null,
            location = null
        )

        // When
        val result = BrochureMapper.toDomain(dto)

        // Then
        assertThat(result).isNotNull()
        assertThat(result?.latitude).isNull()
        assertThat(result?.longitude).isNull()
    }

    @Test
    fun `toDomainList filters and maps valid items`() {
        // Given
        val response = ShelfResponseDto(
            embedded = EmbeddedDto(
                contents = listOf(
                    ShelfContentDto(
                        contentType = "brochure",
                        content = brochureContentJson(
                            id = 1,
                            retailerName = "Store A"
                        )
                    ),
                    ShelfContentDto(
                        contentType = "brochurePremium",
                        content = brochureContentJson(
                            id = 2,
                            retailerName = "Store B"
                        )
                    ),
                    ShelfContentDto(
                        contentType = "other",
                        content = brochureContentJson(
                            id = 3,
                            retailerName = "Store C"
                        )
                    ),
                    ShelfContentDto(
                        contentType = "brochure",
                        // invalid JSON → should be skipped
                        content = Json.parseToJsonElement("""{ "invalid": true }""")
                    )
                )
            )
        )

        // When
        val result = BrochureMapper.toDomainList(response)

        // Then
        assertThat(result).hasSize(2)
        assertThat(result.map { it.id }).containsExactly("1", "2")
        assertThat(result.first { it.id == "2" }.isPremium).isTrue()
    }

    @Test
    fun `toDomainList handles empty list`() {
        val response = ShelfResponseDto(
            embedded = EmbeddedDto(contents = emptyList())
        )

        val result = BrochureMapper.toDomainList(response)

        assertThat(result).isEmpty()
    }


    @Test
    fun `toDomainList handles all invalid items`() {
        // Given
        val response = ShelfResponseDto(
            embedded = EmbeddedDto(
                contents = listOf(
                    // Invalid content type
                    ShelfContentDto(
                        contentType = "other",
                        content = brochureContentJson(
                            id = 1,
                            retailerName = "Store A"
                        )
                    ),
                    // Missing content
                    ShelfContentDto(
                        contentType = "brochure",
                        content = null
                    ),
                    // Invalid JSON structure
                    ShelfContentDto(
                        contentType = "brochure",
                        content = Json.parseToJsonElement("""{ "foo": "bar" }""")
                    )
                )
            )
        )

        // When
        val result = BrochureMapper.toDomainList(response)

        // Then
        assertThat(result).isEmpty()
    }


    @Test
    fun `toDomain handles partial location data`() {
        // Given
        val dtoWithOnlyLat = ShelfItemDto(
            id = "123",
            contentType = "brochure",
            retailer = RetailerDto(name = "Test Retailer"),
            brochure = null,
            location = LocationDto(lat = 52.5200, lng = null)
        )

        // When
        val result = BrochureMapper.toDomain(dtoWithOnlyLat)

        // Then
        assertThat(result).isNotNull()
        assertThat(result?.latitude).isEqualTo(52.5200)
        assertThat(result?.longitude).isNull()
    }

    @Test
    fun `toDomain handles both image sources null`() {
        // Given
        val dto = ShelfItemDto(
            id = "123",
            contentType = "brochure",
            retailer = RetailerDto(name = "Test Retailer", logo = null),
            brochure = BrochureDto(image = null),
            location = null
        )

        // When
        val result = BrochureMapper.toDomain(dto)

        // Then
        assertThat(result).isNotNull()
        assertThat(result?.imageUrl).isNull()
    }
}

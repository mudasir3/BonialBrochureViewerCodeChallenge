package com.bonial.brochureviewer.data.repository

import com.bonial.brochureviewer.data.mapper.BrochureMapper
import com.bonial.brochureviewer.data.remote.BrochureRemoteDataSource
import com.bonial.brochureviewer.data.remote.dto.*
import com.bonial.brochureviewer.domain.model.Brochure
import com.google.common.truth.Truth.assertThat
import io.mockk.*
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.io.IOException

/**
 * Updated unit tests for BrochureRepositoryImpl using new DTO structure:
 * ShelfResponseDto -> EmbeddedDto -> List<ShelfContentDto>
 * Each ShelfContentDto.content is a JsonElement representing BrochureContentDto
 */
class BrochureRepositoryImplTest {

    private lateinit var repository: BrochureRepositoryImpl
    private lateinit var remoteDataSource: BrochureRemoteDataSource

    private val json = Json { encodeDefaults = true }

    @Before
    fun setup() {
        remoteDataSource = mockk()
        repository = BrochureRepositoryImpl(remoteDataSource)
    }

    @After
    fun tearDown() {
        clearAllMocks()
    }

    /** Helper to create ShelfContentDto with BrochureContentDto as JsonElement */
    private fun makeContent(
        id: Long,
        retailerName: String,
        brochureImage: String? = null,
        isPremium: Boolean = false,
        distance: Double? = null,
        latitude: Double? = null,
        longitude: Double? = null
    ): ShelfContentDto {
        val contentObj = buildJsonObject {
            put("id", id)
            put("brochureImage", brochureImage)
            put("distance", distance)
            putJsonObject("publisher") {
                put("name", retailerName)
            }
            if (latitude != null || longitude != null) {
                putJsonObject("closestStore") {
                    latitude?.let { put("latitude", it) }
                    longitude?.let { put("longitude", it) }
                }
            }
        }
        return ShelfContentDto(
            contentType = if (isPremium) "brochurePremium" else "brochure",
            content = contentObj
        )
    }

    @Test
    fun `getBrochures returns success with mapped brochures`() = runTest {
        // Given
        val shelfResponse = ShelfResponseDto(
            embedded = EmbeddedDto(
                contents = listOf(
                    makeContent(
                        id = 1,
                        retailerName = "Store A",
                        brochureImage = "http://example.com/brochure1.jpg",
                        latitude = 52.52,
                        longitude = 13.405
                    ),
                    makeContent(
                        id = 2,
                        retailerName = "Store B",
                        brochureImage = "http://example.com/brochure2.jpg",
                        isPremium = true,
                        latitude = 48.1351,
                        longitude = 11.5820
                    ),
                    ShelfContentDto(contentType = "other", content = null) // should be ignored
                )
            )
        )

        coEvery { remoteDataSource.getShelfData() } returns shelfResponse

        // When
        val result = repository.getBrochures()

        // Then
        assertThat(result.isSuccess).isTrue()
        val brochures = result.getOrNull()
        assertThat(brochures).hasSize(2)

        // Verify first brochure
        val first = brochures?.get(0)
        assertThat(first?.id).isEqualTo("1")
        assertThat(first?.retailerName).isEqualTo("Store A")
        assertThat(first?.isPremium).isFalse()
        assertThat(first?.imageUrl).isEqualTo("http://example.com/brochure1.jpg")
        assertThat(first?.latitude).isEqualTo(52.52)
        assertThat(first?.longitude).isEqualTo(13.405)

        // Verify second brochure (premium)
        val second = brochures?.get(1)
        assertThat(second?.id).isEqualTo("2")
        assertThat(second?.retailerName).isEqualTo("Store B")
        assertThat(second?.isPremium).isTrue()
    }

    @Test
    fun `getBrochures handles empty response`() = runTest {
        // Given
        val shelfResponse = ShelfResponseDto(
            embedded = EmbeddedDto(contents = emptyList())
        )
        coEvery { remoteDataSource.getShelfData() } returns shelfResponse

        // When
        val result = repository.getBrochures()

        // Then
        assertThat(result.isSuccess).isTrue()
        assertThat(result.getOrNull()).isEmpty()
    }

    @Test
    fun `getBrochures handles network error`() = runTest {
        // Given
        val networkError = IOException("Network failed")
        coEvery { remoteDataSource.getShelfData() } throws networkError

        // When
        val result = repository.getBrochures()

        // Then
        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isEqualTo(networkError)
    }

    @Test
    fun `getBrochures filters out invalid content types`() = runTest {
        // Given
        val shelfResponse = ShelfResponseDto(
            embedded = EmbeddedDto(
                contents = listOf(
                    makeContent(1, "Store A"),
                    ShelfContentDto(contentType = "advertisement", content = null),
                    ShelfContentDto(contentType = "promotion", content = null)
                )
            )
        )
        coEvery { remoteDataSource.getShelfData() } returns shelfResponse

        // When
        val result = repository.getBrochures()

        // Then
        val brochures = result.getOrNull()
        assertThat(brochures).hasSize(1)
        assertThat(brochures?.first()?.id).isEqualTo("1")
    }

    @Test
    fun `getBrochures filters out items with missing content`() = runTest {
        // Given
        val shelfResponse = ShelfResponseDto(
            embedded = EmbeddedDto(
                contents = listOf(
                    makeContent(1, "Store A"),
                    ShelfContentDto(contentType = "brochure", content = null), // invalid
                    makeContent(2, "Store B")
                )
            )
        )
        coEvery { remoteDataSource.getShelfData() } returns shelfResponse

        // When
        val result = repository.getBrochures()

        // Then
        val brochures = result.getOrNull()
        assertThat(brochures).hasSize(2)
        assertThat(brochures?.map { it.id }).containsExactly("1", "2")
    }

    @Test
    fun `getBrochures handles partial location data`() = runTest {
        // Given
        val shelfResponse = ShelfResponseDto(
            embedded = EmbeddedDto(
                contents = listOf(
                    makeContent(1, "Store A", latitude = 52.52, longitude = null),
                    makeContent(2, "Store B", latitude = null, longitude = 13.405)
                )
            )
        )
        coEvery { remoteDataSource.getShelfData() } returns shelfResponse

        // When
        val result = repository.getBrochures()

        // Then
        val brochures = result.getOrNull()
        assertThat(brochures?.get(0)?.latitude).isEqualTo(52.52)
        assertThat(brochures?.get(0)?.longitude).isNull()
        assertThat(brochures?.get(1)?.latitude).isNull()
        assertThat(brochures?.get(1)?.longitude).isEqualTo(13.405)
    }

    @Test
    fun `getBrochures preserves brochure properties`() = runTest {
        // Given
        val shelfResponse = ShelfResponseDto(
            embedded = EmbeddedDto(
                contents = listOf(
                    makeContent(1, "Store A", brochureImage = "image1.jpg"),
                    makeContent(2, "Store B", brochureImage = "image2.jpg", isPremium = true)
                )
            )
        )
        coEvery { remoteDataSource.getShelfData() } returns shelfResponse

        // When
        val result = repository.getBrochures()

        // Then
        val brochures = result.getOrNull()
        assertThat(brochures).hasSize(2)
        assertThat(brochures?.first()?.imageUrl).isEqualTo("image1.jpg")
        assertThat(brochures?.last()?.isPremium).isTrue()
    }
}

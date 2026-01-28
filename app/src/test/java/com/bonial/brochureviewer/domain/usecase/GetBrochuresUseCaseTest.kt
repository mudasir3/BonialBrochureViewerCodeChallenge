package com.bonial.brochureviewer.domain.usecase

import app.cash.turbine.test
import com.bonial.brochureviewer.domain.model.Brochure
import com.bonial.brochureviewer.domain.model.Location
import com.bonial.brochureviewer.domain.repository.BrochureRepository
import com.bonial.brochureviewer.domain.repository.LocationRepository
import com.google.common.truth.Truth.assertThat
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for GetBrochuresUseCase.
 * Tests business logic for fetching and filtering brochures.
 */
class GetBrochuresUseCaseTest {

    private lateinit var getBrochuresUseCase: GetBrochuresUseCase
    private lateinit var brochureRepository: BrochureRepository
    private lateinit var locationRepository: LocationRepository
    private lateinit var calculateDistanceUseCase: CalculateDistanceUseCase

    private val testBrochures = listOf(
        Brochure(
            id = "1",
            retailerName = "Store A",
            imageUrl = "http://example.com/image1.jpg",
            isPremium = false,
            distanceInKm = null,
            latitude = 52.5200,
            longitude = 13.4050
        ),
        Brochure(
            id = "2",
            retailerName = "Store B",
            imageUrl = "http://example.com/image2.jpg",
            isPremium = true,
            distanceInKm = null,
            latitude = 52.5300,
            longitude = 13.4150
        ),
        Brochure(
            id = "3",
            retailerName = "Store C",
            imageUrl = null,
            isPremium = false,
            distanceInKm = null,
            latitude = 48.1351,
            longitude = 11.5820
        )
    )

    @Before
    fun setup() {
        brochureRepository = mockk()
        locationRepository = mockk()
        calculateDistanceUseCase = CalculateDistanceUseCase()

        getBrochuresUseCase = GetBrochuresUseCase(
            brochureRepository = brochureRepository,
            locationRepository = locationRepository,
            calculateDistanceUseCase = calculateDistanceUseCase
        )
    }

    @After
    fun tearDown() {
        clearAllMocks()
    }

    @Test
    fun `invoke without distance filter returns all brochures`() = runTest {
        // Given
        coEvery { brochureRepository.getBrochures() } returns Result.success(testBrochures)

        // When
        getBrochuresUseCase(maxDistanceKm = null).test {
            // Then
            val result = awaitItem()
            assertThat(result.isSuccess).isTrue()
            assertThat(result.getOrNull()).hasSize(3)
            assertThat(result.getOrNull()).containsExactlyElementsIn(testBrochures)
            awaitComplete()
        }

        // Verify
        coVerify(exactly = 1) { brochureRepository.getBrochures() }
        coVerify(exactly = 0) { locationRepository.getCurrentLocation() }
    }

    @Test
    fun `invoke with distance filter calculates distances`() = runTest {
        // Given
        val userLocation = Location(latitude = 52.5200, longitude = 13.4050)
        coEvery { brochureRepository.getBrochures() } returns Result.success(testBrochures)
        coEvery { locationRepository.getCurrentLocation() } returns userLocation

        // When
        getBrochuresUseCase(maxDistanceKm = 10.0).test {
            // Then
            val result = awaitItem()
            assertThat(result.isSuccess).isTrue()
            
            val brochures = result.getOrNull()
            assertThat(brochures).isNotNull()
            
            // All brochures should have distance calculated
            brochures?.forEach { brochure ->
                if (brochure.hasLocation()) {
                    assertThat(brochure.distanceInKm).isNotNull()
                }
            }
            
            awaitComplete()
        }

        // Verify
        coVerify(exactly = 1) { brochureRepository.getBrochures() }
        coVerify(exactly = 1) { locationRepository.getCurrentLocation() }
    }

    @Test
    fun `invoke with distance filter filters out distant brochures`() = runTest {
        // Given
        val userLocation = Location(latitude = 52.5200, longitude = 13.4050) // Berlin
        coEvery { brochureRepository.getBrochures() } returns Result.success(testBrochures)
        coEvery { locationRepository.getCurrentLocation() } returns userLocation

        // When - Filter to 5km (Store C in Munich should be filtered out)
        getBrochuresUseCase(maxDistanceKm = 5.0).test {
            // Then
            val result = awaitItem()
            assertThat(result.isSuccess).isTrue()
            
            val brochures = result.getOrNull()
            assertThat(brochures).isNotNull()
            
            // Store C should be filtered out (it's in Munich, ~500km away)
            assertThat(brochures).hasSize(2)
            assertThat(brochures?.map { it.id }).containsExactly("1", "2")
            
            awaitComplete()
        }
    }

    @Test
    fun `invoke without user location keeps all brochures when filtering`() = runTest {
        // Given
        coEvery { brochureRepository.getBrochures() } returns Result.success(testBrochures)
        coEvery { locationRepository.getCurrentLocation() } returns null

        // When
        getBrochuresUseCase(maxDistanceKm = 5.0).test {
            // Then - Without user location, no filtering should occur
            val result = awaitItem()
            assertThat(result.isSuccess).isTrue()
            assertThat(result.getOrNull()).hasSize(3)
            awaitComplete()
        }
    }

    @Test
    fun `invoke sorts brochures by distance`() = runTest {
        // Given
        val userLocation = Location(latitude = 52.5200, longitude = 13.4050)
        coEvery { brochureRepository.getBrochures() } returns Result.success(testBrochures)
        coEvery { locationRepository.getCurrentLocation() } returns userLocation

        // When
        getBrochuresUseCase(maxDistanceKm = 1000.0).test {
            // Then
            val result = awaitItem()
            assertThat(result.isSuccess).isTrue()
            
            val brochures = result.getOrNull()
            assertThat(brochures).isNotNull()
            
            // Brochures should be sorted by distance
            val distances = brochures?.mapNotNull { it.distanceInKm }
            assertThat(distances).isInOrder()
            
            awaitComplete()
        }
    }

    @Test
    fun `invoke handles repository error`() = runTest {
        // Given
        val error = Exception("Network error")
        coEvery { brochureRepository.getBrochures() } returns Result.failure(error)

        // When
        getBrochuresUseCase(maxDistanceKm = null).test {
            // Then
            val result = awaitItem()
            assertThat(result.isFailure).isTrue()
            assertThat(result.exceptionOrNull()).isEqualTo(error)
            awaitComplete()
        }
    }

    @Test
    fun `invoke handles empty brochure list`() = runTest {
        // Given
        coEvery { brochureRepository.getBrochures() } returns Result.success(emptyList())

        // When
        getBrochuresUseCase(maxDistanceKm = null).test {
            // Then
            val result = awaitItem()
            assertThat(result.isSuccess).isTrue()
            assertThat(result.getOrNull()).isEmpty()
            awaitComplete()
        }
    }

    @Test
    fun `invoke handles brochures without location data`() = runTest {
        // Given
        val brochuresWithoutLocation = listOf(
            Brochure(
                id = "1",
                retailerName = "Store A",
                imageUrl = "http://example.com/image1.jpg",
                isPremium = false,
                distanceInKm = null,
                latitude = null,
                longitude = null
            )
        )
        val userLocation = Location(latitude = 52.5200, longitude = 13.4050)
        
        coEvery { brochureRepository.getBrochures() } returns Result.success(brochuresWithoutLocation)
        coEvery { locationRepository.getCurrentLocation() } returns userLocation

        // When
        getBrochuresUseCase(maxDistanceKm = 5.0).test {
            // Then - Brochures without location should still be included
            val result = awaitItem()
            assertThat(result.isSuccess).isTrue()
            assertThat(result.getOrNull()).hasSize(1)
            assertThat(result.getOrNull()?.first()?.distanceInKm).isNull()
            awaitComplete()
        }
    }
}

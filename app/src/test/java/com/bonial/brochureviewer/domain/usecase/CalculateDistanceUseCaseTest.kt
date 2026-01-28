package com.bonial.brochureviewer.domain.usecase

import com.bonial.brochureviewer.domain.model.Location
import com.google.common.truth.Truth.assertThat
import org.junit.Before
import org.junit.Test
import kotlin.math.abs

/**
 * Unit tests for CalculateDistanceUseCase.
 * Tests the Haversine formula implementation for distance calculation.
 */
class CalculateDistanceUseCaseTest {

    private lateinit var calculateDistanceUseCase: CalculateDistanceUseCase

    @Before
    fun setup() {
        calculateDistanceUseCase = CalculateDistanceUseCase()
    }

    @Test
    fun `calculate distance between same location returns zero`() {
        // Given
        val location = Location(latitude = 52.5200, longitude = 13.4050) // Berlin

        // When
        val distance = calculateDistanceUseCase(from = location, to = location)

        // Then
        assertThat(distance).isWithin(0.001).of(0.0)
    }

    @Test
    fun `calculate distance between Berlin and Munich`() {
        // Given
        val berlin = Location(latitude = 52.5200, longitude = 13.4050)
        val munich = Location(latitude = 48.1351, longitude = 11.5820)

        // When
        val distance = calculateDistanceUseCase(from = berlin, to = munich)

        // Then - Actual distance is approximately 504 km
        assertThat(distance).isGreaterThan(500.0)
        assertThat(distance).isLessThan(510.0)
    }

    @Test
    fun `calculate distance between New York and London`() {
        // Given
        val newYork = Location(latitude = 40.7128, longitude = -74.0060)
        val london = Location(latitude = 51.5074, longitude = -0.1278)

        // When
        val distance = calculateDistanceUseCase(from = newYork, to = london)

        // Then - Actual distance is approximately 5570 km
        assertThat(distance).isGreaterThan(5550.0)
        assertThat(distance).isLessThan(5590.0)
    }

    @Test
    fun `calculate distance is symmetric`() {
        // Given
        val location1 = Location(latitude = 52.5200, longitude = 13.4050)
        val location2 = Location(latitude = 48.1351, longitude = 11.5820)

        // When
        val distance1to2 = calculateDistanceUseCase(from = location1, to = location2)
        val distance2to1 = calculateDistanceUseCase(from = location2, to = location1)

        // Then
        assertThat(abs(distance1to2 - distance2to1)).isLessThan(0.001)
    }

    @Test
    fun `calculate short distance accurately`() {
        // Given - Two locations approximately 1 km apart
        val location1 = Location(latitude = 52.5200, longitude = 13.4050)
        val location2 = Location(latitude = 52.5290, longitude = 13.4050)

        // When
        val distance = calculateDistanceUseCase(from = location1, to = location2)

        // Then - Should be approximately 1 km
        assertThat(distance).isGreaterThan(0.9)
        assertThat(distance).isLessThan(1.1)
    }

    @Test
    fun `calculate distance across international date line`() {
        // Given - Locations on opposite sides of date line
        val location1 = Location(latitude = 0.0, longitude = 179.0)
        val location2 = Location(latitude = 0.0, longitude = -179.0)

        // When
        val distance = calculateDistanceUseCase(from = location1, to = location2)

        // Then - Should be approximately 222 km (at equator, 2 degrees)
        assertThat(distance).isGreaterThan(200.0)
        assertThat(distance).isLessThan(250.0)
    }

    @Test
    fun `calculate distance at equator vs poles`() {
        // Given
        val equator1 = Location(latitude = 0.0, longitude = 0.0)
        val equator2 = Location(latitude = 0.0, longitude = 1.0)
        
        val pole1 = Location(latitude = 89.0, longitude = 0.0)
        val pole2 = Location(latitude = 89.0, longitude = 1.0)

        // When
        val equatorDistance = calculateDistanceUseCase(from = equator1, to = equator2)
        val poleDistance = calculateDistanceUseCase(from = pole1, to = pole2)

        // Then - Distance at poles should be much shorter than at equator for same longitude difference
        assertThat(poleDistance).isLessThan(equatorDistance)
    }
}

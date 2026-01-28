package com.bonial.brochureviewer.domain.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * Unit tests for Brochure domain model.
 * Tests utility methods and business logic.
 */
class BrochureTest {

    @Test
    fun `hasImage returns true when imageUrl is not null and not blank`() {
        // Given
        val brochure = Brochure(
            id = "1",
            retailerName = "Test Store",
            imageUrl = "http://example.com/image.jpg",
            isPremium = false,
            distanceInKm = null,
            latitude = null,
            longitude = null
        )

        // When/Then
        assertThat(brochure.hasImage()).isTrue()
    }

    @Test
    fun `hasImage returns false when imageUrl is null`() {
        // Given
        val brochure = Brochure(
            id = "1",
            retailerName = "Test Store",
            imageUrl = null,
            isPremium = false,
            distanceInKm = null,
            latitude = null,
            longitude = null
        )

        // When/Then
        assertThat(brochure.hasImage()).isFalse()
    }

    @Test
    fun `hasImage returns false when imageUrl is blank`() {
        // Given
        val brochure = Brochure(
            id = "1",
            retailerName = "Test Store",
            imageUrl = "   ",
            isPremium = false,
            distanceInKm = null,
            latitude = null,
            longitude = null
        )

        // When/Then
        assertThat(brochure.hasImage()).isFalse()
    }

    @Test
    fun `hasLocation returns true when both coordinates are present`() {
        // Given
        val brochure = Brochure(
            id = "1",
            retailerName = "Test Store",
            imageUrl = null,
            isPremium = false,
            distanceInKm = null,
            latitude = 52.5200,
            longitude = 13.4050
        )

        // When/Then
        assertThat(brochure.hasLocation()).isTrue()
    }

    @Test
    fun `hasLocation returns false when latitude is null`() {
        // Given
        val brochure = Brochure(
            id = "1",
            retailerName = "Test Store",
            imageUrl = null,
            isPremium = false,
            distanceInKm = null,
            latitude = null,
            longitude = 13.4050
        )

        // When/Then
        assertThat(brochure.hasLocation()).isFalse()
    }

    @Test
    fun `hasLocation returns false when longitude is null`() {
        // Given
        val brochure = Brochure(
            id = "1",
            retailerName = "Test Store",
            imageUrl = null,
            isPremium = false,
            distanceInKm = null,
            latitude = 52.5200,
            longitude = null
        )

        // When/Then
        assertThat(brochure.hasLocation()).isFalse()
    }

    @Test
    fun `isWithinDistance returns true when distance is within limit`() {
        // Given
        val brochure = Brochure(
            id = "1",
            retailerName = "Test Store",
            imageUrl = null,
            isPremium = false,
            distanceInKm = 3.0,
            latitude = 52.5200,
            longitude = 13.4050
        )

        // When/Then
        assertThat(brochure.isWithinDistance(5.0)).isTrue()
    }

    @Test
    fun `isWithinDistance returns true when distance equals limit`() {
        // Given
        val brochure = Brochure(
            id = "1",
            retailerName = "Test Store",
            imageUrl = null,
            isPremium = false,
            distanceInKm = 5.0,
            latitude = 52.5200,
            longitude = 13.4050
        )

        // When/Then
        assertThat(brochure.isWithinDistance(5.0)).isTrue()
    }

    @Test
    fun `isWithinDistance returns false when distance exceeds limit`() {
        // Given
        val brochure = Brochure(
            id = "1",
            retailerName = "Test Store",
            imageUrl = null,
            isPremium = false,
            distanceInKm = 7.0,
            latitude = 52.5200,
            longitude = 13.4050
        )

        // When/Then
        assertThat(brochure.isWithinDistance(5.0)).isFalse()
    }

    @Test
    fun `isWithinDistance returns true when distance is null`() {
        // Given
        val brochure = Brochure(
            id = "1",
            retailerName = "Test Store",
            imageUrl = null,
            isPremium = false,
            distanceInKm = null,
            latitude = null,
            longitude = null
        )

        // When/Then - Unknown distance is considered "within" to avoid filtering
        assertThat(brochure.isWithinDistance(5.0)).isTrue()
    }

    @Test
    fun `premium brochure has isPremium true`() {
        // Given
        val brochure = Brochure(
            id = "1",
            retailerName = "Premium Store",
            imageUrl = null,
            isPremium = true,
            distanceInKm = null,
            latitude = null,
            longitude = null
        )

        // When/Then
        assertThat(brochure.isPremium).isTrue()
    }

    @Test
    fun `regular brochure has isPremium false`() {
        // Given
        val brochure = Brochure(
            id = "1",
            retailerName = "Regular Store",
            imageUrl = null,
            isPremium = false,
            distanceInKm = null,
            latitude = null,
            longitude = null
        )

        // When/Then
        assertThat(brochure.isPremium).isFalse()
    }

    @Test
    fun `brochure equality works correctly`() {
        // Given
        val brochure1 = Brochure(
            id = "1",
            retailerName = "Test Store",
            imageUrl = "http://example.com/image.jpg",
            isPremium = false,
            distanceInKm = 3.0,
            latitude = 52.5200,
            longitude = 13.4050
        )
        val brochure2 = Brochure(
            id = "1",
            retailerName = "Test Store",
            imageUrl = "http://example.com/image.jpg",
            isPremium = false,
            distanceInKm = 3.0,
            latitude = 52.5200,
            longitude = 13.4050
        )

        // When/Then
        assertThat(brochure1).isEqualTo(brochure2)
    }

    @Test
    fun `brochure copy works correctly`() {
        // Given
        val original = Brochure(
            id = "1",
            retailerName = "Test Store",
            imageUrl = "http://example.com/image.jpg",
            isPremium = false,
            distanceInKm = null,
            latitude = 52.5200,
            longitude = 13.4050
        )

        // When
        val copy = original.copy(distanceInKm = 5.5)

        // Then
        assertThat(copy.id).isEqualTo(original.id)
        assertThat(copy.retailerName).isEqualTo(original.retailerName)
        assertThat(copy.distanceInKm).isEqualTo(5.5)
        assertThat(copy.distanceInKm).isNotEqualTo(original.distanceInKm)
    }
}

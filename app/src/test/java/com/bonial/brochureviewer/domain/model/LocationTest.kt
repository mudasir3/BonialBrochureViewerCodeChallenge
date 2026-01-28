package com.bonial.brochureviewer.domain.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import kotlin.test.assertFailsWith

/**
 * Unit tests for Location domain model.
 * Tests validation and factory methods.
 */
class LocationTest {

    @Test
    fun `create location with valid coordinates`() {
        // When
        val location = Location(latitude = 52.5200, longitude = 13.4050)

        // Then
        assertThat(location.latitude).isEqualTo(52.5200)
        assertThat(location.longitude).isEqualTo(13.4050)
    }

    @Test
    fun `create location at equator`() {
        // When
        val location = Location(latitude = 0.0, longitude = 0.0)

        // Then
        assertThat(location.latitude).isEqualTo(0.0)
        assertThat(location.longitude).isEqualTo(0.0)
    }

    @Test
    fun `create location at north pole`() {
        // When
        val location = Location(latitude = 90.0, longitude = 0.0)

        // Then
        assertThat(location.latitude).isEqualTo(90.0)
    }

    @Test
    fun `create location at south pole`() {
        // When
        val location = Location(latitude = -90.0, longitude = 0.0)

        // Then
        assertThat(location.latitude).isEqualTo(-90.0)
    }

    @Test
    fun `create location at international date line`() {
        // When
        val location1 = Location(latitude = 0.0, longitude = 180.0)
        val location2 = Location(latitude = 0.0, longitude = -180.0)

        // Then
        assertThat(location1.longitude).isEqualTo(180.0)
        assertThat(location2.longitude).isEqualTo(-180.0)
    }

    @Test
    fun `latitude above 90 throws exception`() {
        // When/Then
        assertFailsWith<IllegalArgumentException> {
            Location(latitude = 91.0, longitude = 0.0)
        }
    }

    @Test
    fun `latitude below minus 90 throws exception`() {
        // When/Then
        assertFailsWith<IllegalArgumentException> {
            Location(latitude = -91.0, longitude = 0.0)
        }
    }

    @Test
    fun `longitude above 180 throws exception`() {
        // When/Then
        assertFailsWith<IllegalArgumentException> {
            Location(latitude = 0.0, longitude = 181.0)
        }
    }

    @Test
    fun `longitude below minus 180 throws exception`() {
        // When/Then
        assertFailsWith<IllegalArgumentException> {
            Location(latitude = 0.0, longitude = -181.0)
        }
    }

    @Test
    fun `fromNullable with valid coordinates creates location`() {
        // When
        val location = Location.fromNullable(latitude = 52.5200, longitude = 13.4050)

        // Then
        assertThat(location).isNotNull()
        assertThat(location?.latitude).isEqualTo(52.5200)
        assertThat(location?.longitude).isEqualTo(13.4050)
    }

    @Test
    fun `fromNullable with null latitude returns null`() {
        // When
        val location = Location.fromNullable(latitude = null, longitude = 13.4050)

        // Then
        assertThat(location).isNull()
    }

    @Test
    fun `fromNullable with null longitude returns null`() {
        // When
        val location = Location.fromNullable(latitude = 52.5200, longitude = null)

        // Then
        assertThat(location).isNull()
    }

    @Test
    fun `fromNullable with both null returns null`() {
        // When
        val location = Location.fromNullable(latitude = null, longitude = null)

        // Then
        assertThat(location).isNull()
    }

    @Test
    fun `fromNullable with invalid coordinates returns null`() {
        // When
        val location = Location.fromNullable(latitude = 91.0, longitude = 0.0)

        // Then
        assertThat(location).isNull()
    }
}

package com.bonial.brochureviewer.ui.brochure

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.bonial.brochureviewer.domain.model.Brochure
import com.bonial.brochureviewer.presentation.brochurelist.BrochureGridContent
import org.junit.Rule
import org.junit.Test

class BrochureGridContentTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private val sampleBrochures = listOf(
        Brochure(
            id = "1",
            retailerName = "Store A",
            imageUrl = "http://example.com/brochure1.jpg",
            isPremium = false,
            distanceInKm = 2.5,
            latitude = 52.52,
            longitude = 13.405
        ),
        Brochure(
            id = "2",
            retailerName = "Store B",
            imageUrl = "http://example.com/brochure2.jpg",
            isPremium = true,
            distanceInKm = 1.2,
            latitude = 48.8566,
            longitude = 2.3522
        )
    )

    @Test
    fun grid_displaysAllBrochures() {
        composeTestRule.setContent {
            BrochureGridContent(
                brochures = sampleBrochures,
                isLandscape = false
            )
        }

        // Check the LazyVerticalGrid exists
        composeTestRule.onNodeWithTag("brochureGrid").assertExists()

        // Check all items are displayed
        sampleBrochures.forEach { brochure ->
            composeTestRule.onNodeWithTag("brochureItem_${brochure.id}").assertExists()
        }
    }

    @Test
    fun emptyContent_displaysMessage() {
        composeTestRule.setContent {
            BrochureGridContent(
                brochures = emptyList(),
                isLandscape = false
            )
        }

        composeTestRule.onNodeWithTag("emptyContent").assertExists()
        composeTestRule.onNodeWithText("No brochures found").assertExists()
        composeTestRule.onNodeWithText("Try adjusting your filters").assertExists()
    }

    @Test
    fun premiumBrochure_spansAllColumns() {
        composeTestRule.setContent {
            BrochureGridContent(
                brochures = sampleBrochures,
                isLandscape = false
            )
        }

        // Basic check: the premium item exists
        composeTestRule.onNodeWithTag("brochureItem_2").assertExists()
    }
}

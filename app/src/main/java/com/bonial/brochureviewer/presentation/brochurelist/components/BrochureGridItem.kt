package com.bonial.brochureviewer.presentation.brochurelist.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.bonial.brochureviewer.R
import com.bonial.brochureviewer.domain.model.Brochure

/**
 * Composable for displaying a single brochure in the grid.
 * Shows brochure image and retailer name.
 *
 * @param brochure The brochure to display
 * @param modifier Optional modifier
 */
@Composable
fun BrochureGridItem(
    brochure: Brochure,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Brochure Image
            BrochureImage(
                imageUrl = brochure.imageUrl,
                retailerName = brochure.retailerName,
                isPremium = brochure.isPremium,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(if (brochure.isPremium) 16f / 9f else 3f / 4f)
            )

            // Retailer Information
            BrochureInfo(
                brochure = brochure,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            )
        }
    }
}

/**
 * Composable for displaying the brochure image.
 * Shows placeholder if image is unavailable.
 */
@Composable
private fun BrochureImage(
    imageUrl: String?,
    retailerName: String,
    isPremium: Boolean,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        if (!imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = "Brochure image for $retailerName",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                error = painterResource(id = R.drawable.placeholder_brochure),
                placeholder = painterResource(id = R.drawable.placeholder_brochure)
            )
        } else {
            // Placeholder image
            AsyncImage(
                model = R.drawable.placeholder_brochure,
                contentDescription = "Placeholder brochure image",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Premium badge
        if (isPremium) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
                color = MaterialTheme.colorScheme.primary,
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = "PREMIUM",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

/**
 * Composable for displaying brochure information.
 */
@Composable
private fun BrochureInfo(
    brochure: Brochure,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        // Retailer name
        Text(
            text = brochure.retailerName,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        // Distance information if available
        if (brochure.distanceInKm != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = String.format("%.1f km away", brochure.distanceInKm),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

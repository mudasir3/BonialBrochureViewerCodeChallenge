package com.bonial.brochureviewer.presentation.brochurelist

import android.Manifest
import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.bonial.brochureviewer.domain.model.Brochure
import com.bonial.brochureviewer.presentation.brochurelist.components.BrochureGridItem
import com.bonial.brochureviewer.presentation.brochurelist.components.ErrorContent
import com.bonial.brochureviewer.presentation.brochurelist.components.LoadingContent
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState

/**
 * Main composable for the brochure list screen.
 * Observes ViewModel state and renders appropriate UI.
 *
 * @param viewModel The ViewModel managing this screen's state
 * @param modifier Optional modifier for customization
 */
@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun BrochureListScreen(
    viewModel: BrochureListViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val configuration = LocalConfiguration.current

    // Location permissions state
    val locationPermissionsState = rememberMultiplePermissionsState(
        permissions = listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )

    // Handle permission changes
    LaunchedEffect(locationPermissionsState.allPermissionsGranted) {
        if (locationPermissionsState.allPermissionsGranted) {
            viewModel.processIntent(BrochureListIntent.OnLocationPermissionGranted)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bonial Brochures") },
                actions = {
                    // Distance filter toggle button
                    if (state is BrochureListState.Success) {
                        val successState = state as BrochureListState.Success
                        
                        IconButton(
                            onClick = {
                                if (!successState.hasLocationPermission && 
                                    !locationPermissionsState.allPermissionsGranted) {
                                    // Request permission
                                    locationPermissionsState.launchMultiplePermissionRequest()
                                } else {
                                    viewModel.processIntent(BrochureListIntent.ToggleDistanceFilter)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.FilterList,
                                contentDescription = "Toggle distance filter",
                                tint = if (successState.isDistanceFilterEnabled) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (val currentState = state) {
                is BrochureListState.Initial -> {
                    // Show nothing or a placeholder
                }

                is BrochureListState.Loading -> {
                    LoadingContent()
                }

                is BrochureListState.Success -> {
                    BrochureGridContent(
                        brochures = currentState.brochures,
                        isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Show filter info if active
                    if (currentState.isDistanceFilterEnabled && currentState.isFiltered()) {
                        FilterInfoBanner(
                            filteredCount = currentState.filteredCount,
                            totalCount = currentState.totalCount,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(16.dp)
                        )
                    }
                }

                is BrochureListState.Error -> {
                    ErrorContent(
                        message = currentState.message,
                        onRetry = if (currentState.canRetry) {
                            { viewModel.processIntent(BrochureListIntent.RetryLoading) }
                        } else null
                    )
                }
            }
        }
    }
}

/**
 * Composable that displays brochures in a grid layout.
 * Handles responsive column count based on orientation.
 *
 * @param brochures List of brochures to display
 * @param isLandscape Whether the device is in landscape orientation
 * @param modifier Optional modifier
 */
@Composable
public fun BrochureGridContent(
    brochures: List<Brochure>,
    isLandscape: Boolean,
    modifier: Modifier = Modifier
) {
    val columnCount = if (isLandscape) 3 else 2

    if (brochures.isEmpty()) {
        EmptyContent(modifier = Modifier.testTag("emptyContent"))
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(columnCount),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = modifier.testTag("brochureGrid")
        ) {
            items(
                items = brochures,
                key = { brochure -> brochure.id },
                span = { brochure ->
                    // Premium brochures span all columns
                    GridItemSpan(if (brochure.isPremium) columnCount else 1)
                }
            ) { brochure ->
                BrochureGridItem(
                    brochure = brochure,
                    modifier = Modifier.fillMaxWidth()
                        .testTag("brochureItem_${brochure.id}")
                )
            }
        }
    }
}

/**
 * Composable for empty state.
 */
@Composable
private fun EmptyContent(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "No brochures found",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Try adjusting your filters",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Banner showing filter information.
 */
@Composable
private fun FilterInfoBanner(
    filteredCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Text(
            text = "Showing $filteredCount of $totalCount brochures within 5km",
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
    }
}

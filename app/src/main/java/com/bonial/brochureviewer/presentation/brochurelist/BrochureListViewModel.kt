package com.bonial.brochureviewer.presentation.brochurelist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bonial.brochureviewer.domain.repository.LocationRepository
import com.bonial.brochureviewer.domain.usecase.GetBrochuresUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * ViewModel for the brochure list screen following MVI architecture.
 * Processes intents and emits immutable states.
 *
 * @property getBrochuresUseCase Use case for fetching brochures
 * @property locationRepository Repository for location operations
 */
@HiltViewModel
class BrochureListViewModel @Inject constructor(
    private val getBrochuresUseCase: GetBrochuresUseCase,
    private val locationRepository: LocationRepository
) : ViewModel() {

    companion object {
        private const val MAX_DISTANCE_KM = 5.0
    }

    // Internal mutable state flow
    private val _state = MutableStateFlow<BrochureListState>(BrochureListState.Initial)

    /**
     * Public immutable state flow exposed to the UI.
     */
    val state: StateFlow<BrochureListState> = _state.asStateFlow()

    // Cached data for filtering
    private var cachedBrochures: List<com.bonial.brochureviewer.domain.model.Brochure> = emptyList()
    private var isDistanceFilterEnabled = false
    private var hasLocationPermission = false

    init {
        // Load brochures on initialization
        processIntent(BrochureListIntent.LoadBrochures)
        
        // Check location permission status
        checkLocationPermission()
    }

    /**
     * Processes user intents and updates state accordingly.
     * This is the single entry point for all user interactions.
     *
     * @param intent The user intent to process
     */
    fun processIntent(intent: BrochureListIntent) {
        Timber.d("Processing intent: $intent")
        
        when (intent) {
            is BrochureListIntent.LoadBrochures -> loadBrochures()
            is BrochureListIntent.RetryLoading -> loadBrochures()
            is BrochureListIntent.ToggleDistanceFilter -> toggleDistanceFilter()
            is BrochureListIntent.RequestLocationPermission -> requestLocationPermission()
            is BrochureListIntent.OnLocationPermissionGranted -> onLocationPermissionGranted()
            is BrochureListIntent.OnLocationPermissionDenied -> onLocationPermissionDenied()
        }
    }

    /**
     * Loads brochures using the use case.
     * Applies distance filter if enabled and location permission is granted.
     */
    private fun loadBrochures() {
        viewModelScope.launch {
            _state.value = BrochureListState.Loading
            
            // Determine if we should apply distance filter
            val maxDistance = if (isDistanceFilterEnabled && hasLocationPermission) {
                MAX_DISTANCE_KM
            } else {
                null
            }
            
            getBrochuresUseCase(maxDistance)
                .catch { error ->
                    Timber.e(error, "Error loading brochures")
                    _state.value = BrochureListState.Error(
                        message = error.message ?: "Failed to load brochures",
                        canRetry = true
                    )
                }
                .collect { result ->
                    result.fold(
                        onSuccess = { brochures ->
                            cachedBrochures = brochures
                            
                            _state.value = BrochureListState.Success(
                                brochures = brochures,
                                isDistanceFilterEnabled = isDistanceFilterEnabled,
                                hasLocationPermission = hasLocationPermission,
                                filteredCount = brochures.size,
                                totalCount = brochures.size
                            )
                            
                            Timber.d("Successfully loaded ${brochures.size} brochures")
                        },
                        onFailure = { error ->
                            Timber.e(error, "Error loading brochures")
                            _state.value = BrochureListState.Error(
                                message = error.message ?: "Failed to load brochures",
                                canRetry = true
                            )
                        }
                    )
                }
        }
    }

    /**
     * Toggles the distance filter on/off.
     * If location permission is not granted, prompts for permission.
     */
    private fun toggleDistanceFilter() {
        if (!isDistanceFilterEnabled && !hasLocationPermission) {
            // User wants to enable filter but doesn't have permission
            requestLocationPermission()
            return
        }

        isDistanceFilterEnabled = !isDistanceFilterEnabled
        Timber.d("Distance filter toggled: $isDistanceFilterEnabled")
        
        // Reload brochures with new filter setting
        loadBrochures()
    }

    /**
     * Requests location permission.
     * The actual permission request is handled by the UI layer.
     */
    private fun requestLocationPermission() {
        Timber.d("Location permission requested")
        // The UI layer will handle the actual permission request
        // and call back with OnLocationPermissionGranted or OnLocationPermissionDenied
    }

    /**
     * Handles location permission being granted.
     */
    private fun onLocationPermissionGranted() {
        hasLocationPermission = true
        Timber.d("Location permission granted")
        
        // If filter was trying to be enabled, reload with filter
        if (isDistanceFilterEnabled) {
            loadBrochures()
        }
    }

    /**
     * Handles location permission being denied.
     */
    private fun onLocationPermissionDenied() {
        hasLocationPermission = false
        isDistanceFilterEnabled = false
        Timber.d("Location permission denied")
        
        // Update state to reflect permission denial
        val currentState = _state.value
        if (currentState is BrochureListState.Success) {
            _state.value = currentState.copy(
                isDistanceFilterEnabled = false,
                hasLocationPermission = false
            )
        }
    }

    /**
     * Checks current location permission status.
     */
    private fun checkLocationPermission() {
        viewModelScope.launch {
            hasLocationPermission = locationRepository.hasLocationPermission()
            Timber.d("Location permission status: $hasLocationPermission")
        }
    }
}

package com.bonial.brochureviewer.presentation.brochurelist

/**
 * Sealed interface representing all possible user intents/actions in the brochure list screen.
 * Part of the MVI (Model-View-Intent) architecture pattern.
 */
sealed interface BrochureListIntent {
    /**
     * Intent to load brochures (initial load).
     */
    data object LoadBrochures : BrochureListIntent

    /**
     * Intent to retry loading brochures after an error.
     */
    data object RetryLoading : BrochureListIntent

    /**
     * Intent to toggle the distance filter on/off.
     */
    data object ToggleDistanceFilter : BrochureListIntent

    /**
     * Intent to request location permission.
     */
    data object RequestLocationPermission : BrochureListIntent

    /**
     * Intent triggered when location permission is granted.
     */
    data object OnLocationPermissionGranted : BrochureListIntent

    /**
     * Intent triggered when location permission is denied.
     */
    data object OnLocationPermissionDenied : BrochureListIntent
}

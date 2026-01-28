package com.bonial.brochureviewer.presentation.brochurelist

import com.bonial.brochureviewer.domain.model.Brochure

/**
 * Sealed interface representing all possible states of the brochure list screen.
 * Part of the MVI (Model-View-Intent) architecture pattern.
 * All states are immutable to ensure unidirectional data flow.
 */
sealed interface BrochureListState {
    /**
     * Initial state before any data is loaded.
     */
    data object Initial : BrochureListState

    /**
     * State when brochures are being loaded.
     */
    data object Loading : BrochureListState

    /**
     * State when brochures are successfully loaded and displayed.
     *
     * @property brochures List of brochures to display
     * @property isDistanceFilterEnabled Whether distance filtering is active
     * @property hasLocationPermission Whether location permission is granted
     * @property filteredCount Number of brochures after filtering
     * @property totalCount Total number of brochures before filtering
     */
    data class Success(
        val brochures: List<Brochure>,
        val isDistanceFilterEnabled: Boolean = false,
        val hasLocationPermission: Boolean = false,
        val filteredCount: Int = 0,
        val totalCount: Int = 0
    ) : BrochureListState {
        /**
         * Checks if any brochures are available to display.
         */
        fun hasBrochures(): Boolean = brochures.isNotEmpty()

        /**
         * Checks if filtering has reduced the number of brochures.
         */
        fun isFiltered(): Boolean = filteredCount < totalCount
    }

    /**
     * State when an error occurs during loading.
     *
     * @property message Error message to display
     * @property canRetry Whether the user can retry the operation
     */
    data class Error(
        val message: String,
        val canRetry: Boolean = true
    ) : BrochureListState
}

package com.bonial.brochureviewer.presentation.brochurelist

import app.cash.turbine.test
import com.bonial.brochureviewer.domain.model.Brochure
import com.bonial.brochureviewer.domain.repository.LocationRepository
import com.bonial.brochureviewer.domain.usecase.GetBrochuresUseCase
import com.google.common.truth.Truth.assertThat
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for BrochureListViewModel.
 * Tests MVI state management and intent processing.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class BrochureListViewModelTest {

    private lateinit var viewModel: BrochureListViewModel
    private lateinit var getBrochuresUseCase: GetBrochuresUseCase
    private lateinit var locationRepository: LocationRepository
    private val testDispatcher = StandardTestDispatcher()

    private val testBrochures = listOf(
        Brochure(
            id = "1",
            retailerName = "Store A",
            imageUrl = "http://example.com/image1.jpg",
            isPremium = false,
            distanceInKm = 2.0,
            latitude = 52.5200,
            longitude = 13.4050
        ),
        Brochure(
            id = "2",
            retailerName = "Store B",
            imageUrl = "http://example.com/image2.jpg",
            isPremium = true,
            distanceInKm = 4.5,
            latitude = 52.5300,
            longitude = 13.4150
        )
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        
        getBrochuresUseCase = mockk()
        locationRepository = mockk()
        
        // Default mock behaviors
        coEvery { locationRepository.hasLocationPermission() } returns false
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        clearAllMocks()
    }

    @Test
    fun `initial state is Initial`() = runTest {
        // When
        viewModel = createViewModel()

        // Then
        assertThat(viewModel.state.value).isInstanceOf(BrochureListState.Initial::class.java)
    }

    @Test
    fun `LoadBrochures intent transitions to Loading then Success`() = runTest {
        // Given
        every { getBrochuresUseCase(null) } returns flowOf(Result.success(testBrochures))
        viewModel = createViewModel()

        // When
        viewModel.state.test {
            // Skip initial state
            skipItems(1)
            
            // Then - Should go to Loading
            assertThat(awaitItem()).isInstanceOf(BrochureListState.Loading::class.java)
            
            // Then - Should go to Success
            val successState = awaitItem()
            assertThat(successState).isInstanceOf(BrochureListState.Success::class.java)
            assertThat((successState as BrochureListState.Success).brochures).hasSize(2)
        }
    }

    @Test
    fun `LoadBrochures intent with error transitions to Error state`() = runTest {
        // Given
        val error = Exception("Network error")
        every { getBrochuresUseCase(null) } returns flowOf(Result.failure(error))
        viewModel = createViewModel()

        // When
        viewModel.state.test {
            // Skip initial state
            skipItems(1)
            
            // Skip Loading state
            skipItems(1)
            
            // Then - Should go to Error
            val errorState = awaitItem()
            assertThat(errorState).isInstanceOf(BrochureListState.Error::class.java)
            assertThat((errorState as BrochureListState.Error).message).contains("Network error")
            assertThat(errorState.canRetry).isTrue()
        }
    }

    @Test
    fun `RetryLoading intent reloads brochures`() = runTest {
        // Given
        every { getBrochuresUseCase(null) } returns flowOf(Result.success(testBrochures))
        viewModel = createViewModel()
        advanceUntilIdle()

        // When
        viewModel.processIntent(BrochureListIntent.RetryLoading)
        advanceUntilIdle()

        // Then
        verify(atLeast = 2) { getBrochuresUseCase(null) }
        assertThat(viewModel.state.value).isInstanceOf(BrochureListState.Success::class.java)
    }

    @Test
    fun `ToggleDistanceFilter without permission requests permission`() = runTest {
        // Given
        every { getBrochuresUseCase(null) } returns flowOf(Result.success(testBrochures))
        coEvery { locationRepository.hasLocationPermission() } returns false
        viewModel = createViewModel()
        advanceUntilIdle()

        // When
        viewModel.processIntent(BrochureListIntent.ToggleDistanceFilter)
        advanceUntilIdle()

        // Then - Should not enable filter yet
        val state = viewModel.state.value
        assertThat(state).isInstanceOf(BrochureListState.Success::class.java)
        assertThat((state as BrochureListState.Success).isDistanceFilterEnabled).isFalse()
    }

    @Test
    fun `ToggleDistanceFilter with permission enables filter`() = runTest {
        // Given
        coEvery { locationRepository.hasLocationPermission() } returns true
        every { getBrochuresUseCase(null) } returns flowOf(Result.success(testBrochures))
        every { getBrochuresUseCase(5.0) } returns flowOf(Result.success(testBrochures))
        viewModel = createViewModel()
        advanceUntilIdle()

        // When
        viewModel.processIntent(BrochureListIntent.ToggleDistanceFilter)
        advanceUntilIdle()

        // Then
        val state = viewModel.state.value
        assertThat(state).isInstanceOf(BrochureListState.Success::class.java)
        verify { getBrochuresUseCase(5.0) }
    }

    @Test
    fun `OnLocationPermissionGranted updates state`() = runTest {
        // Given
        every { getBrochuresUseCase(null) } returns flowOf(Result.success(testBrochures))
        viewModel = createViewModel()
        advanceUntilIdle()

        // When
        viewModel.processIntent(BrochureListIntent.OnLocationPermissionGranted)
        advanceUntilIdle()

        // Then
        val state = viewModel.state.value
        assertThat(state).isInstanceOf(BrochureListState.Success::class.java)
        assertThat((state as BrochureListState.Success).hasLocationPermission).isTrue()
    }

    @Test
    fun `OnLocationPermissionDenied disables filter and updates state`() = runTest {
        // Given
        every { getBrochuresUseCase(null) } returns flowOf(Result.success(testBrochures))
        coEvery { locationRepository.hasLocationPermission() } returns true
        viewModel = createViewModel()
        advanceUntilIdle()

        // When
        viewModel.processIntent(BrochureListIntent.OnLocationPermissionDenied)
        advanceUntilIdle()

        // Then
        val state = viewModel.state.value
        assertThat(state).isInstanceOf(BrochureListState.Success::class.java)
        assertThat((state as BrochureListState.Success).hasLocationPermission).isFalse()
        assertThat(state.isDistanceFilterEnabled).isFalse()
    }

    @Test
    fun `Success state calculates filtered and total counts correctly`() = runTest {
        // Given
        every { getBrochuresUseCase(null) } returns flowOf(Result.success(testBrochures))
        viewModel = createViewModel()

        // When
        viewModel.state.test {
            // Skip to Success state
            skipItems(2)
            
            val successState = awaitItem() as BrochureListState.Success
            
            // Then
            assertThat(successState.filteredCount).isEqualTo(2)
            assertThat(successState.totalCount).isEqualTo(2)
            assertThat(successState.hasBrochures()).isTrue()
            assertThat(successState.isFiltered()).isFalse()
        }
    }

    @Test
    fun `empty brochure list shows Success state with empty list`() = runTest {
        // Given
        every { getBrochuresUseCase(null) } returns flowOf(Result.success(emptyList()))
        viewModel = createViewModel()

        // When
        viewModel.state.test {
            // Skip to Success state
            skipItems(2)
            
            val successState = awaitItem() as BrochureListState.Success
            
            // Then
            assertThat(successState.brochures).isEmpty()
            assertThat(successState.hasBrochures()).isFalse()
        }
    }

    @Test
    fun `LoadBrochures is called on ViewModel initialization`() = runTest {
        // Given
        every { getBrochuresUseCase(null) } returns flowOf(Result.success(testBrochures))

        // When
        viewModel = createViewModel()
        advanceUntilIdle()

        // Then
        verify(atLeast = 1) { getBrochuresUseCase(null) }
    }

    @Test
    fun `multiple rapid intent processing works correctly`() = runTest {
        // Given
        every { getBrochuresUseCase(null) } returns flowOf(Result.success(testBrochures))
        every { getBrochuresUseCase(5.0) } returns flowOf(Result.success(testBrochures))
        coEvery { locationRepository.hasLocationPermission() } returns true
        viewModel = createViewModel()
        advanceUntilIdle()

        // When - Process multiple intents rapidly
        viewModel.processIntent(BrochureListIntent.ToggleDistanceFilter)
        viewModel.processIntent(BrochureListIntent.ToggleDistanceFilter)
        viewModel.processIntent(BrochureListIntent.RetryLoading)
        advanceUntilIdle()

        // Then - Should handle all intents without crashing
        assertThat(viewModel.state.value).isInstanceOf(BrochureListState.Success::class.java)
    }

    private fun createViewModel(): BrochureListViewModel {
        return BrochureListViewModel(
            getBrochuresUseCase = getBrochuresUseCase,
            locationRepository = locationRepository
        )
    }
}

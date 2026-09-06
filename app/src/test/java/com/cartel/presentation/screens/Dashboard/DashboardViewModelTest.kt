package com.cartel.presentation.screens.dashboard

import com.disposal.cartel.domain.model.WeightReading
import com.disposal.cartel.domain.model.WeightStatus
// import com.disposal.cartel.domain.usecase.GetWeightReadingUseCase
import com.disposal.cartel.domain.usecase.ZeroTruckUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {
    private lateinit var viewModel: DashboardViewModel
    private val mockGetWeightUseCase: GetWeightReadingUseCase = mockk()
    private val mockZeroUseCase: ZeroTruckUseCase = mockk()

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        // Mock default behavior for init block
        coEvery { mockGetWeightUseCase() } returns flowOf()

        viewModel =
            DashboardViewModel(
                mockGetWeightUseCase,
                mockZeroUseCase,
            )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `when weight reading is emitted then state should be updated`() =
        runTest {
            val mockWeight =
                WeightReading(
                    id = "1",
                    truckId = "TRUCK-001",
                    lastLoad = 100.0,
                    netWeight = 50.0,
                    grossWeight = 150.0,
                    tare = 100.0,
                    timestamp = System.currentTimeMillis(),
                    status = WeightStatus.STABLE,
                )

            coEvery { mockGetWeightUseCase() } returns flowOf(mockWeight)

            // Re-init to trigger the flow collection with the mocked flow
            viewModel = DashboardViewModel(mockGetWeightUseCase, mockZeroUseCase)

            advanceUntilIdle()

            val result = viewModel.weightState.value
            assertEquals(mockWeight, result)
        }

    @Test
    fun `when zero truck is successful then error should be null`() =
        runTest {
            coEvery { mockZeroUseCase("TRUCK-001") } returns Unit

            viewModel.zeroTruck("TRUCK-001")

            advanceUntilIdle()

            assertNull(viewModel.error.value)
        }
}

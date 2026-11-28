package com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels

import com.upchiapas.kt_demohilt.features.explorer.domain.FakeExplorerRepository
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveActiveRouteUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveStepsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `combines steps and active route into state`() = runTest(dispatcher) {
        val fake = FakeExplorerRepository().apply { steps.value = 1234 }
        val viewModel = DashboardViewModel(
            observeSteps = ObserveStepsUseCase(fake),
            observeActiveRoute = ObserveActiveRouteUseCase(fake),
        )

        val job = launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        assertEquals(1234, viewModel.uiState.value.steps)
        assertEquals(null, viewModel.uiState.value.activeRoute)
        job.cancel()
    }
}

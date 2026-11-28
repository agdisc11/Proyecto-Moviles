package com.upchiapas.kt_demohilt.features.explorer.domain.usecases

import com.upchiapas.kt_demohilt.features.explorer.domain.FakeExplorerRepository
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Route
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.RouteStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StartRouteUseCaseTest {

    @Test
    fun `returns route on success`() = runTest {
        val route = Route(id = 1, startTime = 100L, status = RouteStatus.ACTIVE)
        val fake = FakeExplorerRepository().apply { startRouteResult = Result.success(route) }
        val useCase = StartRouteUseCase(fake)

        assertEquals(route, useCase().getOrThrow())
    }

    @Test
    fun `returns failure when repository fails`() = runTest {
        val fake = FakeExplorerRepository().apply {
            startRouteResult = Result.failure(Exception("boom"))
        }
        val useCase = StartRouteUseCase(fake)

        assertTrue(useCase().isFailure)
    }
}

package com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels

import android.app.Application
import com.upchiapas.kt_demohilt.core.session.UserRole
import com.upchiapas.kt_demohilt.core.session.UserSession
import com.upchiapas.kt_demohilt.core.settings.SettingsManager
import com.upchiapas.kt_demohilt.features.auth.domain.repositories.AuthRepository
import com.upchiapas.kt_demohilt.features.auth.domain.usecases.ObserveSessionUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.FakeExplorerRepository
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Offer
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveActiveRouteUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveOffersUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveStepsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

// Robolectric: SettingsManager necesita un Context real para su DataStore.
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class DashboardViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `combines steps, route, offers, session and settings into state`() = runTest(dispatcher) {
        val offer = Offer(
            id = 1,
            businessName = "Café La Selva",
            title = "2x1 en latte",
            description = "Lunes a viernes",
            latitude = 16.75,
            longitude = -93.10,
        )
        val fake = FakeExplorerRepository().apply {
            steps.value = 1234
            offers = listOf(offer)
        }
        val session = UserSession(
            token = "jwt",
            userId = "1",
            role = UserRole.EXPLORER,
            name = "Sofía",
            email = "sofia@andara.app",
        )
        val viewModel = DashboardViewModel(
            observeSteps = ObserveStepsUseCase(fake),
            observeActiveRoute = ObserveActiveRouteUseCase(fake),
            observeOffers = ObserveOffersUseCase(fake),
            observeSession = ObserveSessionUseCase(FakeAuthRepository(session)),
            settingsManager = SettingsManager(RuntimeEnvironment.getApplication()),
        )

        val job = launch { viewModel.uiState.collect {} }
        // DataStore lee en otro hilo: esperamos al primer estado combinado.
        val state = viewModel.uiState.first { it.userName.isNotEmpty() }

        assertEquals(1234, state.steps)
        assertEquals(null, state.activeRoute)
        assertEquals(listOf(offer), state.offers)
        assertEquals("Sofía", state.userName)
        assertEquals(10_000, state.stepGoal)
        job.cancel()
    }

    private class FakeAuthRepository(private val session: UserSession?) : AuthRepository {
        override suspend fun login(email: String, password: String): Result<UserSession> =
            Result.failure(Exception("no implementado"))

        override suspend fun register(name: String, email: String, password: String, role: UserRole): Result<UserSession> =
            Result.failure(Exception("no implementado"))

        override fun observeSession(): Flow<UserSession?> = flowOf(session)
        override suspend fun registerPushToken(token: String): Result<Unit> = Result.success(Unit)
        override suspend fun logout() = Unit
    }
}

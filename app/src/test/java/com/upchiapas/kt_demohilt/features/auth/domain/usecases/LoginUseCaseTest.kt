package com.upchiapas.kt_demohilt.features.auth.domain.usecases

import com.upchiapas.kt_demohilt.core.session.UserRole
import com.upchiapas.kt_demohilt.core.session.UserSession
import com.upchiapas.kt_demohilt.features.auth.domain.repositories.AuthRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginUseCaseTest {

    @Test
    fun `returns session on success`() = runTest {
        val session = UserSession(
            token = "jwt",
            userId = "1",
            role = UserRole.EXPLORER,
            name = "Sofía",
            email = "sofia@andara.app",
        )
        val fake = FakeAuthRepository(loginResult = Result.success(session))

        val result = LoginUseCase(fake)("sofia@andara.app", "123456")

        assertEquals(session, result.getOrThrow())
    }

    @Test
    fun `returns failure when repository fails`() = runTest {
        val fake = FakeAuthRepository(loginResult = Result.failure(Exception("boom")))

        assertTrue(LoginUseCase(fake)("a@b.com", "123456").isFailure)
    }

    private class FakeAuthRepository(
        private val loginResult: Result<UserSession>,
    ) : AuthRepository {
        override suspend fun login(email: String, password: String): Result<UserSession> = loginResult
        override suspend fun register(name: String, email: String, password: String, role: UserRole): Result<UserSession> =
            Result.failure(Exception("no implementado"))

        override fun observeSession(): Flow<UserSession?> = flowOf(null)
        override suspend fun registerPushToken(token: String): Result<Unit> = Result.success(Unit)
        override suspend fun logout() = Unit
    }
}

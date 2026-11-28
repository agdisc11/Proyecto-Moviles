package com.upchiapas.kt_demohilt.features.auth.data.repositories

import com.upchiapas.kt_demohilt.core.session.SessionManager
import com.upchiapas.kt_demohilt.core.session.UserRole
import com.upchiapas.kt_demohilt.core.session.UserSession
import com.upchiapas.kt_demohilt.features.auth.data.datasources.remote.api.AuthApi
import com.upchiapas.kt_demohilt.features.auth.data.datasources.remote.mapper.toDomain
import com.upchiapas.kt_demohilt.features.auth.data.datasources.remote.models.LoginRequestDto
import com.upchiapas.kt_demohilt.features.auth.data.datasources.remote.models.RegisterRequestDto
import com.upchiapas.kt_demohilt.features.auth.domain.repositories.AuthRepository
import jakarta.inject.Inject
import javax.inject.Singleton
import java.io.IOException
import kotlinx.coroutines.flow.Flow

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val sessionManager: SessionManager,
) : AuthRepository {

    override suspend fun login(email: String, password: String): Result<UserSession> = try {
        val response = authApi.login(LoginRequestDto(email, password))
        val session = response.toDomain()
        sessionManager.saveSession(session)
        Result.success(session)
    } catch (e: IOException) {
        // Fallback demo mientras el backend no está desplegado.
        // TODO: quitar al conectar la API real.
        val session = demoSession(email)
        sessionManager.saveSession(session)
        Result.success(session)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun register(
        name: String,
        email: String,
        password: String,
    ): Result<UserSession> = try {
        val response = authApi.register(RegisterRequestDto(name, email, password))
        val session = response.toDomain()
        sessionManager.saveSession(session)
        Result.success(session)
    } catch (e: IOException) {
        // Fallback demo mientras el backend no está desplegado.
        // TODO: quitar al conectar la API real.
        val session = demoSession(email, name)
        sessionManager.saveSession(session)
        Result.success(session)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override fun observeSession(): Flow<UserSession?> = sessionManager.session

    override suspend fun logout() = sessionManager.clearSession()

    private fun demoSession(email: String, name: String = ""): UserSession = UserSession(
        token = "demo-token",
        userId = "demo-user",
        role = if (email.startsWith("business", ignoreCase = true)) {
            UserRole.BUSINESS_PARTNER
        } else {
            UserRole.EXPLORER
        },
        name = name.ifBlank { email.substringBefore("@").ifBlank { "Explorador" } },
        email = email,
    )
}

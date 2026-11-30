package com.upchiapas.kt_demohilt.features.auth.data.repositories

import android.util.Log
import com.upchiapas.kt_demohilt.core.session.SessionManager
import com.upchiapas.kt_demohilt.core.session.UserRole
import com.upchiapas.kt_demohilt.core.session.UserSession
import com.upchiapas.kt_demohilt.features.auth.data.datasources.push.PushTokenDataSource
import com.upchiapas.kt_demohilt.features.auth.data.datasources.remote.api.AuthApi
import com.upchiapas.kt_demohilt.features.auth.data.datasources.remote.api.DeviceApi
import com.upchiapas.kt_demohilt.features.auth.data.datasources.remote.mapper.toDomain
import com.upchiapas.kt_demohilt.features.auth.data.datasources.remote.models.DeviceRequestDto
import com.upchiapas.kt_demohilt.features.auth.data.datasources.remote.models.LoginRequestDto
import com.upchiapas.kt_demohilt.features.auth.data.datasources.remote.models.RegisterRequestDto
import com.upchiapas.kt_demohilt.features.auth.domain.repositories.AuthRepository
import jakarta.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/** Autenticación real contra la API: el token y el rol se guardan en SessionManager. */
@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val deviceApi: DeviceApi,
    private val pushTokens: PushTokenDataSource,
    private val sessionManager: SessionManager,
) : AuthRepository {

    override suspend fun login(email: String, password: String): Result<UserSession> = runCatching {
        val session = authApi.login(LoginRequestDto(email, password)).toDomain()
        sessionManager.saveSession(session)
        registerCurrentDevice()
        session
    }

    override suspend fun register(
        name: String,
        email: String,
        password: String,
        role: UserRole,
    ): Result<UserSession> = runCatching {
        val session = authApi.register(RegisterRequestDto(name, email, password, role.name)).toDomain()
        sessionManager.saveSession(session)
        registerCurrentDevice()
        session
    }

    override suspend fun registerPushToken(token: String): Result<Unit> = runCatching {
        if (sessionManager.session.first() != null) deviceApi.register(DeviceRequestDto(token))
    }

    override fun observeSession(): Flow<UserSession?> = sessionManager.session

    /** Desasocia el dispositivo en la API (si hay red) y limpia la sesión local. */
    override suspend fun logout() {
        runCatching { pushTokens.currentToken()?.let { deviceApi.unregister(it) } }
            .onFailure { Log.w(TAG, "No se pudo desasociar el dispositivo: ${it.message}") }
        sessionManager.clearSession()
    }

    /** El push es opcional: si falla, la sesión sigue siendo válida. */
    private suspend fun registerCurrentDevice() {
        runCatching { pushTokens.currentToken()?.let { deviceApi.register(DeviceRequestDto(it)) } }
            .onFailure { Log.w(TAG, "No se pudo registrar el dispositivo: ${it.message}") }
    }

    private companion object {
        const val TAG = "AuthRepository"
    }
}

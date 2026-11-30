package com.upchiapas.kt_demohilt.features.auth.domain.repositories

import com.upchiapas.kt_demohilt.core.session.UserRole
import com.upchiapas.kt_demohilt.core.session.UserSession
import kotlinx.coroutines.flow.Flow

interface AuthRepository {

    suspend fun login(email: String, password: String): Result<UserSession>

    suspend fun register(name: String, email: String, password: String, role: UserRole): Result<UserSession>

    /** Asocia el token FCM del dispositivo al usuario de la sesión (si hay sesión). */
    suspend fun registerPushToken(token: String): Result<Unit>

    fun observeSession(): Flow<UserSession?>

    suspend fun logout()
}

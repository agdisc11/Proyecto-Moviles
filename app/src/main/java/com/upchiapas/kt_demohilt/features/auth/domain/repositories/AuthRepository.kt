package com.upchiapas.kt_demohilt.features.auth.domain.repositories

import com.upchiapas.kt_demohilt.core.session.UserSession
import kotlinx.coroutines.flow.Flow

interface AuthRepository {

    suspend fun login(email: String, password: String): Result<UserSession>

    suspend fun register(name: String, email: String, password: String): Result<UserSession>

    fun observeSession(): Flow<UserSession?>

    suspend fun logout()
}

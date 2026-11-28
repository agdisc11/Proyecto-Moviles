package com.upchiapas.kt_demohilt.features.auth.domain.usecases

import com.upchiapas.kt_demohilt.core.session.UserSession
import com.upchiapas.kt_demohilt.features.auth.domain.repositories.AuthRepository
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveSessionUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    operator fun invoke(): Flow<UserSession?> = repository.observeSession()
}

package com.upchiapas.kt_demohilt.features.auth.domain.usecases

import com.upchiapas.kt_demohilt.features.auth.domain.repositories.AuthRepository
import jakarta.inject.Inject

class RegisterPushTokenUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(token: String): Result<Unit> = repository.registerPushToken(token)
}

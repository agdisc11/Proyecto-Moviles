package com.upchiapas.kt_demohilt.features.auth.domain.usecases

import com.upchiapas.kt_demohilt.core.session.UserSession
import com.upchiapas.kt_demohilt.features.auth.domain.repositories.AuthRepository
import jakarta.inject.Inject

class LoginUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(email: String, password: String): Result<UserSession> =
        repository.login(email, password)
}

package com.upchiapas.kt_demohilt.features.auth.domain.usecases

import com.upchiapas.kt_demohilt.core.session.UserRole
import com.upchiapas.kt_demohilt.core.session.UserSession
import com.upchiapas.kt_demohilt.features.auth.domain.repositories.AuthRepository
import jakarta.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(
        name: String,
        email: String,
        password: String,
        role: UserRole,
    ): Result<UserSession> = repository.register(name, email, password, role)
}

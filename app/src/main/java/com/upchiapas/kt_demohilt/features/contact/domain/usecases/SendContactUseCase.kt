package com.upchiapas.kt_demohilt.features.contact.domain.usecases

import com.upchiapas.kt_demohilt.features.contact.domain.entities.ContactMessage
import com.upchiapas.kt_demohilt.features.contact.domain.repositories.ContactRepository
import jakarta.inject.Inject

class SendContactUseCase @Inject constructor(
    private val repository: ContactRepository,
) {
    suspend operator fun invoke(message: ContactMessage): Result<Unit> =
        repository.sendMessage(message)
}

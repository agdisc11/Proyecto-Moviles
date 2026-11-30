package com.upchiapas.kt_demohilt.features.contact.data.repositories

import com.upchiapas.kt_demohilt.features.contact.data.datasources.remote.api.ContactApi
import com.upchiapas.kt_demohilt.features.contact.data.datasources.remote.models.toDto
import com.upchiapas.kt_demohilt.features.contact.domain.entities.ContactMessage
import com.upchiapas.kt_demohilt.features.contact.domain.repositories.ContactRepository
import jakarta.inject.Inject
import javax.inject.Singleton

@Singleton
class ContactRepositoryImpl @Inject constructor(
    private val contactApi: ContactApi,
) : ContactRepository {

    override suspend fun sendMessage(message: ContactMessage): Result<Unit> = runCatching {
        contactApi.sendContact(message.toDto())
        Unit
    }
}

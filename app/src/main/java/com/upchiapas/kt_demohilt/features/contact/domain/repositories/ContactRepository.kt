package com.upchiapas.kt_demohilt.features.contact.domain.repositories

import com.upchiapas.kt_demohilt.features.contact.domain.entities.ContactMessage

interface ContactRepository {
    suspend fun sendMessage(message: ContactMessage): Result<Unit>
}

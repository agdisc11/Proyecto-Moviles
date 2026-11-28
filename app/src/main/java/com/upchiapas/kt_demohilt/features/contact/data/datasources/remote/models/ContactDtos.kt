package com.upchiapas.kt_demohilt.features.contact.data.datasources.remote.models

import com.upchiapas.kt_demohilt.features.contact.domain.entities.ContactMessage
import kotlinx.serialization.Serializable

@Serializable
data class ContactMessageDto(
    val name: String,
    val email: String,
    val subject: String,
    val message: String,
)

@Serializable
data class ContactResponseDto(
    val ok: Boolean = true,
    val message: String = "",
)

fun ContactMessage.toDto(): ContactMessageDto = ContactMessageDto(
    name = name,
    email = email,
    subject = subject,
    message = message,
)

package com.upchiapas.kt_demohilt.features.contact.data.repositories

import com.upchiapas.kt_demohilt.features.contact.data.datasources.remote.api.ContactApi
import com.upchiapas.kt_demohilt.features.contact.data.datasources.remote.models.toDto
import com.upchiapas.kt_demohilt.features.contact.domain.entities.ContactMessage
import com.upchiapas.kt_demohilt.features.contact.domain.repositories.ContactRepository
import jakarta.inject.Inject
import javax.inject.Singleton
import java.io.IOException

@Singleton
class ContactRepositoryImpl @Inject constructor(
    private val contactApi: ContactApi,
) : ContactRepository {

    override suspend fun sendMessage(message: ContactMessage): Result<Unit> = try {
        contactApi.sendContact(message.toDto())
        Result.success(Unit)
    } catch (e: IOException) {
        // Fallback demo mientras el backend no está desplegado.
        // TODO: quitar al conectar la API real.
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}

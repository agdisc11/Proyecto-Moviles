package com.upchiapas.kt_demohilt.features.contact.data.datasources.remote.api

import com.upchiapas.kt_demohilt.features.contact.data.datasources.remote.models.ContactMessageDto
import com.upchiapas.kt_demohilt.features.contact.data.datasources.remote.models.ContactResponseDto
import retrofit2.http.Body
import retrofit2.http.POST

interface ContactApi {

    @POST("contact")
    suspend fun sendContact(@Body body: ContactMessageDto): ContactResponseDto
}

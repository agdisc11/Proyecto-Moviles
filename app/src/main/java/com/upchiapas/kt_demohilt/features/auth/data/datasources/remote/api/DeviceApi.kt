package com.upchiapas.kt_demohilt.features.auth.data.datasources.remote.api

import com.upchiapas.kt_demohilt.features.auth.data.datasources.remote.models.DeviceRequestDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.POST
import retrofit2.http.Path

/** Registro del token FCM del dispositivo en la API. */
interface DeviceApi {

    @POST("devices")
    suspend fun register(@Body body: DeviceRequestDto)

    @DELETE("devices/{token}")
    suspend fun unregister(@Path("token") token: String)
}

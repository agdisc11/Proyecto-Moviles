package com.upchiapas.kt_demohilt.features.auth.data.datasources.remote.api

import com.upchiapas.kt_demohilt.features.auth.data.datasources.remote.models.AuthResponseDto
import com.upchiapas.kt_demohilt.features.auth.data.datasources.remote.models.LoginRequestDto
import com.upchiapas.kt_demohilt.features.auth.data.datasources.remote.models.RegisterRequestDto
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequestDto): AuthResponseDto

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequestDto): AuthResponseDto
}

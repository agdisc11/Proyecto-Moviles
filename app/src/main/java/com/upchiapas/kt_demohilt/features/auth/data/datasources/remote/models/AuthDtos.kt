package com.upchiapas.kt_demohilt.features.auth.data.datasources.remote.models

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String,
)

@Serializable
data class RegisterRequestDto(
    val name: String,
    val email: String,
    val password: String,
    /** EXPLORER | BUSINESS_PARTNER */
    val role: String,
)

@Serializable
data class DeviceRequestDto(
    val token: String,
    val platform: String = "android",
)

@Serializable
data class UserDto(
    val id: String,
    val name: String,
    val email: String,
    val role: String,
)

@Serializable
data class AuthResponseDto(
    val token: String,
    val user: UserDto,
)

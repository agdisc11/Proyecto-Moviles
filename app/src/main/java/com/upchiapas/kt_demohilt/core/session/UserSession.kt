package com.upchiapas.kt_demohilt.core.session

/** Roles de usuario de Andara. */
enum class UserRole { EXPLORER, BUSINESS_PARTNER }

/** Sesión autenticada de un usuario. */
data class UserSession(
    val token: String,
    val userId: String,
    val role: UserRole,
    val name: String,
    val email: String,
)

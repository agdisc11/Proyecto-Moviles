package com.upchiapas.kt_demohilt.features.auth.domain.entities

import com.upchiapas.kt_demohilt.core.session.UserRole

/** Usuario autenticado (dominio). */
data class User(
    val id: String,
    val name: String,
    val email: String,
    val role: UserRole,
)

package com.upchiapas.kt_demohilt.features.auth.data.datasources.remote.mapper

import com.upchiapas.kt_demohilt.core.session.UserRole
import com.upchiapas.kt_demohilt.core.session.UserSession
import com.upchiapas.kt_demohilt.features.auth.data.datasources.remote.models.AuthResponseDto
import com.upchiapas.kt_demohilt.features.auth.data.datasources.remote.models.UserDto
import com.upchiapas.kt_demohilt.features.auth.domain.entities.User

fun AuthResponseDto.toDomain(): UserSession = UserSession(
    token = token,
    userId = user.id,
    role = user.role.toRole(),
    name = user.name,
    email = user.email,
)

fun UserDto.toDomain(): User = User(
    id = id,
    name = name,
    email = email,
    role = role.toRole(),
)

private fun String.toRole(): UserRole =
    runCatching { UserRole.valueOf(this) }.getOrDefault(UserRole.EXPLORER)

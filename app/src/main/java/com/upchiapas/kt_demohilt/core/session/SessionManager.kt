package com.upchiapas.kt_demohilt.core.session

import kotlinx.coroutines.flow.Flow

/**
 * Abstracción de sesión: expone el estado autenticado y el token de forma
 * reactiva, y lo persiste detrás de una implementación (DataStore).
 */
interface SessionManager {

    /** Sesión actual (null si no hay usuario autenticado). */
    val session: Flow<UserSession?>

    /** Token actual para el interceptor (acceso síncrono). */
    val currentToken: String?

    suspend fun saveSession(session: UserSession)

    suspend fun clearSession()
}

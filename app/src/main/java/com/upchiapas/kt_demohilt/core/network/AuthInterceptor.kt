package com.upchiapas.kt_demohilt.core.network

import com.upchiapas.kt_demohilt.core.di.ApplicationScope
import com.upchiapas.kt_demohilt.core.session.SessionManager
import jakarta.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Añade `Authorization: Bearer <token>` a cada petición y, ante un `401`,
 * cierra la sesión (lo que redirige a Login desde la capa de presentación).
 */
class AuthInterceptor @Inject constructor(
    private val sessionManager: SessionManager,
    @ApplicationScope private val scope: CoroutineScope,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = sessionManager.currentToken
        val request = if (token.isNullOrBlank()) {
            chain.request()
        } else {
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }
        val response = chain.proceed(request)

        // Solo un 401 sobre el token vigente significa sesión expirada; un 401 sin token
        // (p. ej. una petición que salió justo antes de guardar la sesión) no cierra nada.
        if (response.code == 401 && !token.isNullOrBlank() && token == sessionManager.currentToken) {
            scope.launch { sessionManager.clearSession() }
        }
        return response
    }
}

package com.upchiapas.kt_demohilt.features.auth.presentation.viewmodels

import java.io.IOException
import retrofit2.HttpException

/** Convierte una excepción en un mensaje legible para la UI. */
fun Throwable.toUserMessage(): String = when (this) {
    is HttpException -> when (code()) {
        401 -> "Correo o contraseña incorrectos"
        409 -> "El correo ya está registrado"
        in 500..599 -> "Error del servidor. Intenta más tarde"
        else -> "Error del servidor (${code()})"
    }
    is IOException -> "Sin conexión. Revisa tu internet"
    else -> message ?: "Error inesperado"
}

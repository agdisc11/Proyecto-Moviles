package com.upchiapas.kt_demohilt.features.auth.presentation.viewmodels

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import retrofit2.HttpException
import java.io.IOException

private val json = Json { ignoreUnknownKeys = true }

/** Lee `{"error":{"message":"..."}}` del cuerpo de error de la API. */
private fun HttpException.serverMessage(): String? = runCatching {
    val body = response()?.errorBody()?.string() ?: return null
    json.parseToJsonElement(body).jsonObject["error"]?.jsonObject?.get("message")?.jsonPrimitive?.content
}.getOrNull()

/** Convierte una excepción en un mensaje legible para la UI (prefiere el mensaje del servidor). */
fun Throwable.toUserMessage(): String = when (this) {
    is HttpException -> serverMessage() ?: when (code()) {
        401 -> "Correo o contraseña incorrectos"
        403 -> "No tienes permiso para esta acción"
        409 -> "El correo ya está registrado"
        in 500..599 -> "Error del servidor. Intenta más tarde"
        else -> "Error del servidor (${code()})"
    }
    is IOException -> "Sin conexión. Revisa tu internet"
    else -> message ?: "Error inesperado"
}

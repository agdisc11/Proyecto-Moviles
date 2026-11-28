package com.upchiapas.kt_demohilt.features.explorer.domain.entities

/** Lugar visitado guardado por el Explorer (Pin). */
data class SavedPlace(
    val id: Long = 0,
    val name: String,
    val note: String = "",
    val latitude: Double,
    val longitude: Double,
    val photoUri: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

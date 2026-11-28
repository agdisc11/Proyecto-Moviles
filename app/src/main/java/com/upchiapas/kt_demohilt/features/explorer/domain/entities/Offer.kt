package com.upchiapas.kt_demohilt.features.explorer.domain.entities

/** Oferta geolocalizada de un Business Partner (para proximidad y descubrimiento). */
data class Offer(
    val id: Long = 0,
    val businessName: String,
    val title: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val radiusMeters: Double = 150.0,
)

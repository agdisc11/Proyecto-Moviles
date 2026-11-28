package com.upchiapas.kt_demohilt.features.explorer.domain.entities

/** Alerta de proximidad a un lugar guardado o a una oferta. */
data class ProximityAlert(
    val place: SavedPlace? = null,
    val offer: Offer? = null,
    val distanceMeters: Float,
)

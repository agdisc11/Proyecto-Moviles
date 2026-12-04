package com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "offers")
data class OfferEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val businessName: String,
    val title: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val radiusMeters: Double,
    /** Id del Business Partner dueño (viene de la API). */
    val ownerId: String = "",
    val views: Long = 0,
    val photoUrl: String? = null,
)

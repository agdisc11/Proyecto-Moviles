package com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_places")
data class SavedPlaceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val note: String,
    val latitude: Double,
    val longitude: Double,
    val photoUri: String?,
    val createdAt: Long,
    /** Id en la API; null mientras no se ha sincronizado. */
    val remoteId: Long? = null,
)

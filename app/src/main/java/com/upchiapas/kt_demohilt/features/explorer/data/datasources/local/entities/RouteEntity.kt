package com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "routes")
data class RouteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startTime: Long,
    val endTime: Long?,
    val totalSteps: Int,
    val totalDistanceMeters: Float,
    val status: String,
    /** Id en la API; null mientras no se ha sincronizado. */
    val remoteId: Long? = null,
)

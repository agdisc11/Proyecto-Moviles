package com.upchiapas.kt_demohilt.features.explorer.data.datasources.remote.mapper

import com.upchiapas.kt_demohilt.core.network.ApiConfig
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.entities.OfferEntity
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.entities.RouteEntity
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.entities.RoutePointEntity
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.entities.SavedPlaceEntity
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.remote.models.OfferDto
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.remote.models.PlaceDto
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.remote.models.PlaceRequestDto
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.remote.models.RouteDto
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.remote.models.RoutePointDto
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.remote.models.RouteRequestDto

/** Mapeos API <-> Room. La UI solo ve modelos de dominio (vía Room). */

fun OfferDto.toEntity() = OfferEntity(
    id = id,
    businessName = businessName,
    title = title,
    description = description,
    latitude = latitude,
    longitude = longitude,
    radiusMeters = radiusMeters,
    ownerId = ownerId,
    views = views,
    photoUrl = photoUrl?.let { ApiConfig.BASE_URL.trimEnd('/') + it },
)

fun RouteEntity.toRequest(points: List<RoutePointEntity>) = RouteRequestDto(
    name = "Recorrido",
    startTime = startTime,
    endTime = endTime,
    totalSteps = totalSteps,
    totalDistanceMeters = totalDistanceMeters.toDouble(),
    status = status,
    points = points.map { RoutePointDto(it.latitude, it.longitude, it.speedMps.toDouble(), it.timestampMillis) },
)

fun RouteDto.toEntity() = RouteEntity(
    startTime = startTime,
    endTime = endTime,
    totalSteps = totalSteps,
    totalDistanceMeters = totalDistanceMeters.toFloat(),
    status = status,
    remoteId = id,
)

fun RoutePointDto.toEntity(routeId: Long) = RoutePointEntity(
    routeId = routeId,
    latitude = latitude,
    longitude = longitude,
    speedMps = speedMps.toFloat(),
    timestampMillis = timestampMillis,
)

fun SavedPlaceEntity.toRequest() = PlaceRequestDto(
    name = name,
    note = note,
    latitude = latitude,
    longitude = longitude,
    createdAt = createdAt,
)

fun PlaceDto.toEntity() = SavedPlaceEntity(
    name = name,
    note = note,
    latitude = latitude,
    longitude = longitude,
    photoUri = photoUrl,
    createdAt = createdAt,
    remoteId = id,
)

package com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.mapper

import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.entities.OfferEntity
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.entities.RouteEntity
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.entities.RoutePointEntity
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.entities.SavedPlaceEntity
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Offer
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Route
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.RoutePoint
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.RouteStatus
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.SavedPlace

fun SavedPlaceEntity.toDomain(): SavedPlace = SavedPlace(
    id = id,
    name = name,
    note = note,
    latitude = latitude,
    longitude = longitude,
    photoUri = photoUri,
    createdAt = createdAt,
)

fun SavedPlace.toEntity(): SavedPlaceEntity = SavedPlaceEntity(
    id = id,
    name = name,
    note = note,
    latitude = latitude,
    longitude = longitude,
    photoUri = photoUri,
    createdAt = createdAt,
)

fun RouteEntity.toDomain(): Route = Route(
    id = id,
    startTime = startTime,
    endTime = endTime,
    totalSteps = totalSteps,
    totalDistanceMeters = totalDistanceMeters,
    status = runCatching { RouteStatus.valueOf(status) }.getOrDefault(RouteStatus.COMPLETED),
)

fun Route.toEntity(): RouteEntity = RouteEntity(
    id = id,
    startTime = startTime,
    endTime = endTime,
    totalSteps = totalSteps,
    totalDistanceMeters = totalDistanceMeters,
    status = status.name,
)

fun RoutePointEntity.toDomain(): RoutePoint = RoutePoint(
    id = id,
    routeId = routeId,
    latitude = latitude,
    longitude = longitude,
    speedMps = speedMps,
    timestampMillis = timestampMillis,
)

fun RoutePoint.toEntity(): RoutePointEntity = RoutePointEntity(
    id = id,
    routeId = routeId,
    latitude = latitude,
    longitude = longitude,
    speedMps = speedMps,
    timestampMillis = timestampMillis,
)

fun OfferEntity.toDomain(): Offer = Offer(
    id = id,
    businessName = businessName,
    title = title,
    description = description,
    latitude = latitude,
    longitude = longitude,
    radiusMeters = radiusMeters,
    photoUrl = photoUrl,
)

fun Offer.toEntity(): OfferEntity = OfferEntity(
    id = id,
    businessName = businessName,
    title = title,
    description = description,
    latitude = latitude,
    longitude = longitude,
    radiusMeters = radiusMeters,
    photoUrl = photoUrl,
)

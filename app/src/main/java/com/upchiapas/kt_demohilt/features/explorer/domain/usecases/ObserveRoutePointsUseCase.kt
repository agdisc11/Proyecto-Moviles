package com.upchiapas.kt_demohilt.features.explorer.domain.usecases

import com.upchiapas.kt_demohilt.features.explorer.domain.entities.RoutePoint
import com.upchiapas.kt_demohilt.features.explorer.domain.repositories.ExplorerRepository
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveRoutePointsUseCase @Inject constructor(
    private val repository: ExplorerRepository,
) {
    operator fun invoke(routeId: Long): Flow<List<RoutePoint>> =
        repository.observeRoutePoints(routeId)
}

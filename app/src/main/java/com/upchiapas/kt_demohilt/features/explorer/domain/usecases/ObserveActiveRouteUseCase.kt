package com.upchiapas.kt_demohilt.features.explorer.domain.usecases

import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Route
import com.upchiapas.kt_demohilt.features.explorer.domain.repositories.ExplorerRepository
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveActiveRouteUseCase @Inject constructor(
    private val repository: ExplorerRepository,
) {
    operator fun invoke(): Flow<Route?> = repository.observeActiveRoute()
}

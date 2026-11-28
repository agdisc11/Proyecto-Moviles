package com.upchiapas.kt_demohilt.features.explorer.domain.usecases

import com.upchiapas.kt_demohilt.features.explorer.domain.entities.GeoPoint
import com.upchiapas.kt_demohilt.features.explorer.domain.repositories.ExplorerRepository
import jakarta.inject.Inject

class GetCurrentLocationUseCase @Inject constructor(
    private val repository: ExplorerRepository,
) {
    suspend operator fun invoke(): Result<GeoPoint> = repository.getCurrentLocation()
}

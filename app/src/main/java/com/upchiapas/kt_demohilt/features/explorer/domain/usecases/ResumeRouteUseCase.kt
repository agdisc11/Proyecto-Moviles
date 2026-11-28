package com.upchiapas.kt_demohilt.features.explorer.domain.usecases

import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Route
import com.upchiapas.kt_demohilt.features.explorer.domain.repositories.ExplorerRepository
import jakarta.inject.Inject

class ResumeRouteUseCase @Inject constructor(
    private val repository: ExplorerRepository,
) {
    suspend operator fun invoke(): Result<Route> = repository.resumeRoute()
}

package com.upchiapas.kt_demohilt.features.businesspartner.domain.usecases

import com.upchiapas.kt_demohilt.features.businesspartner.domain.entities.PartnerMetrics
import com.upchiapas.kt_demohilt.features.businesspartner.domain.repositories.PartnerRepository
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveMetricsUseCase @Inject constructor(
    private val repository: PartnerRepository,
) {
    operator fun invoke(): Flow<PartnerMetrics> = repository.observeMetrics()
}

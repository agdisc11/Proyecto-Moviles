package com.upchiapas.kt_demohilt.features.explorer.domain.usecases

import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Offer
import com.upchiapas.kt_demohilt.features.explorer.domain.repositories.ExplorerRepository
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveOffersUseCase @Inject constructor(
    private val repository: ExplorerRepository,
) {
    operator fun invoke(): Flow<List<Offer>> = repository.observeOffers()
}

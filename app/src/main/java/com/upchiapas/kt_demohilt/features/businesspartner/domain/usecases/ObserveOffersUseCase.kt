package com.upchiapas.kt_demohilt.features.businesspartner.domain.usecases

import com.upchiapas.kt_demohilt.features.businesspartner.domain.repositories.PartnerRepository
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Offer
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveOffersUseCase @Inject constructor(
    private val repository: PartnerRepository,
) {
    operator fun invoke(): Flow<List<Offer>> = repository.observeOffers()
}

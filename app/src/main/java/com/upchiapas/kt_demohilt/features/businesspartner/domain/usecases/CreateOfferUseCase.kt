package com.upchiapas.kt_demohilt.features.businesspartner.domain.usecases

import com.upchiapas.kt_demohilt.features.businesspartner.domain.repositories.PartnerRepository
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Offer
import jakarta.inject.Inject

class CreateOfferUseCase @Inject constructor(
    private val repository: PartnerRepository,
) {
    suspend operator fun invoke(offer: Offer, photoUri: String? = null): Result<Offer> =
        repository.createOffer(offer, photoUri)
}

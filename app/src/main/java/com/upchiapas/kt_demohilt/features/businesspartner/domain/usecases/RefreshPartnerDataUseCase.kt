package com.upchiapas.kt_demohilt.features.businesspartner.domain.usecases

import com.upchiapas.kt_demohilt.features.businesspartner.domain.repositories.PartnerRepository
import jakarta.inject.Inject

class RefreshPartnerDataUseCase @Inject constructor(
    private val repository: PartnerRepository,
) {
    suspend operator fun invoke(): Result<Unit> = repository.refresh()
}

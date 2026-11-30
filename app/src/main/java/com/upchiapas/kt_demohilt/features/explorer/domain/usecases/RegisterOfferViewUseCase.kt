package com.upchiapas.kt_demohilt.features.explorer.domain.usecases

import com.upchiapas.kt_demohilt.features.explorer.domain.repositories.ExplorerRepository
import jakarta.inject.Inject

class RegisterOfferViewUseCase @Inject constructor(
    private val repository: ExplorerRepository,
) {
    suspend operator fun invoke(offerId: Long): Result<Unit> = repository.registerOfferView(offerId)
}

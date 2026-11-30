package com.upchiapas.kt_demohilt.features.explorer.domain.usecases

import com.upchiapas.kt_demohilt.features.explorer.domain.repositories.ExplorerRepository
import jakarta.inject.Inject

class RefreshExplorerDataUseCase @Inject constructor(
    private val repository: ExplorerRepository,
) {
    suspend operator fun invoke(): Result<Unit> = repository.refresh()
}

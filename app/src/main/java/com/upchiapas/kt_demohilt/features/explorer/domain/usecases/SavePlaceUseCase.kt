package com.upchiapas.kt_demohilt.features.explorer.domain.usecases

import com.upchiapas.kt_demohilt.features.explorer.domain.entities.SavedPlace
import com.upchiapas.kt_demohilt.features.explorer.domain.repositories.ExplorerRepository
import jakarta.inject.Inject

class SavePlaceUseCase @Inject constructor(
    private val repository: ExplorerRepository,
) {
    suspend operator fun invoke(place: SavedPlace): Result<SavedPlace> =
        repository.savePlace(place)
}

package com.upchiapas.kt_demohilt.features.businesspartner.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kt_demohilt.features.businesspartner.domain.usecases.CreateOfferUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Offer
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CreateOfferUiState(
    val businessName: String = "",
    val title: String = "",
    val description: String = "",
    val radius: String = "150",
    val isLoading: Boolean = false,
    val isCreated: Boolean = false,
    val businessNameError: String? = null,
    val titleError: String? = null,
    val error: String? = null,
)

@HiltViewModel
class CreateOfferViewModel @Inject constructor(
    private val createOfferUseCase: CreateOfferUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateOfferUiState())
    val uiState = _uiState.asStateFlow()

    fun onBusinessNameChange(value: String) =
        _uiState.update { it.copy(businessName = value, businessNameError = null) }

    fun onTitleChange(value: String) =
        _uiState.update { it.copy(title = value, titleError = null) }

    fun onDescriptionChange(value: String) =
        _uiState.update { it.copy(description = value) }

    fun onRadiusChange(value: String) = _uiState.update { it.copy(radius = value) }

    fun create() {
        val state = _uiState.value
        val businessNameError = if (state.businessName.isBlank()) "El nombre del negocio es obligatorio" else null
        val titleError = if (state.title.isBlank()) "El título de la oferta es obligatorio" else null

        if (businessNameError != null || titleError != null) {
            _uiState.update { it.copy(businessNameError = businessNameError, titleError = titleError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val offer = Offer(
                businessName = state.businessName.trim(),
                title = state.title.trim(),
                description = state.description.trim(),
                // TODO: usar la ubicación actual del dispositivo al crear la oferta.
                latitude = DEFAULT_LATITUDE,
                longitude = DEFAULT_LONGITUDE,
                radiusMeters = state.radius.toDoubleOrNull() ?: 150.0,
            )
            createOfferUseCase(offer)
                .onSuccess { _uiState.update { it.copy(isLoading = false, isCreated = true) } }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message ?: "Error") }
                }
        }
    }

    private companion object {
        const val DEFAULT_LATITUDE = 16.7516
        const val DEFAULT_LONGITUDE = -93.1029
    }
}

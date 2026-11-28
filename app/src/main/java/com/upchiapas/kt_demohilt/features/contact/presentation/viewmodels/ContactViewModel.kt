package com.upchiapas.kt_demohilt.features.contact.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kt_demohilt.features.contact.domain.entities.ContactMessage
import com.upchiapas.kt_demohilt.features.contact.domain.usecases.SendContactUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ContactUiState(
    val name: String = "",
    val email: String = "",
    val message: String = "",
    val isLoading: Boolean = false,
    val isSent: Boolean = false,
    val nameError: String? = null,
    val emailError: String? = null,
    val messageError: String? = null,
    val error: String? = null,
)

@HiltViewModel
class ContactViewModel @Inject constructor(
    private val sendContactUseCase: SendContactUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContactUiState())
    val uiState = _uiState.asStateFlow()

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value, nameError = null) }
    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, emailError = null) }
    fun onMessageChange(value: String) = _uiState.update { it.copy(message = value, messageError = null) }

    fun send() {
        val state = _uiState.value
        val nameError = if (state.name.isBlank()) "El nombre es obligatorio" else null
        val emailError = when {
            state.email.isBlank() -> "El correo es obligatorio"
            !state.email.contains("@") -> "Ingresa un correo válido"
            else -> null
        }
        val messageError = if (state.message.isBlank()) "Escribe tu mensaje" else null

        if (nameError != null || emailError != null || messageError != null) {
            _uiState.update {
                it.copy(nameError = nameError, emailError = emailError, messageError = messageError)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val message = ContactMessage(
                name = state.name.trim(),
                email = state.email.trim(),
                subject = "Contacto desde la app Andara",
                message = state.message.trim(),
            )
            sendContactUseCase(message)
                .onSuccess { _uiState.update { it.copy(isLoading = false, isSent = true) } }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message ?: "Error") }
                }
        }
    }
}

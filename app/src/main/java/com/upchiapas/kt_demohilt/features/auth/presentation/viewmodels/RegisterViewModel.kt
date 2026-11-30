package com.upchiapas.kt_demohilt.features.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kt_demohilt.core.session.UserRole
import com.upchiapas.kt_demohilt.features.auth.domain.usecases.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val role: UserRole = UserRole.EXPLORER,
    val isLoading: Boolean = false,
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val serverError: String? = null,
    val isRegistered: Boolean = false,
)

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState = _uiState.asStateFlow()

    fun onRoleChange(role: UserRole) = _uiState.update { it.copy(role = role, serverError = null) }

    fun onNameChange(value: String) =
        _uiState.update { it.copy(name = value, nameError = null, serverError = null) }

    fun onEmailChange(value: String) =
        _uiState.update { it.copy(email = value, emailError = null, serverError = null) }

    fun onPasswordChange(value: String) =
        _uiState.update { it.copy(password = value, passwordError = null, serverError = null) }

    fun onConfirmPasswordChange(value: String) =
        _uiState.update { it.copy(confirmPassword = value, confirmPasswordError = null, serverError = null) }

    fun register() {
        val state = _uiState.value
        val nameError = if (state.name.isBlank()) "El nombre es obligatorio" else null
        val emailError = when {
            state.email.isBlank() -> "El correo es obligatorio"
            !state.email.contains("@") -> "Ingresa un correo válido"
            else -> null
        }
        val passwordError = if (state.password.length < 6) {
            "La contraseña debe tener al menos 6 caracteres"
        } else null
        val confirmPasswordError = if (state.confirmPassword != state.password) {
            "Las contraseñas no coinciden"
        } else null

        if (nameError != null || emailError != null || passwordError != null || confirmPasswordError != null) {
            _uiState.update {
                it.copy(
                    nameError = nameError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmPasswordError,
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, serverError = null) }
            registerUseCase(state.name.trim(), state.email.trim(), state.password, state.role)
                .onSuccess { _uiState.update { it.copy(isLoading = false, isRegistered = true) } }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, serverError = e.toUserMessage()) }
                }
        }
    }
}

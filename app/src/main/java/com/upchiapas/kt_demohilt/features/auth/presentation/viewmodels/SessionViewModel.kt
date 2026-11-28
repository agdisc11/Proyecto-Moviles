package com.upchiapas.kt_demohilt.features.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kt_demohilt.core.session.UserSession
import com.upchiapas.kt_demohilt.features.auth.domain.usecases.LogoutUseCase
import com.upchiapas.kt_demohilt.features.auth.domain.usecases.ObserveSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Expone la sesión al nivel raíz (para redirección por logout / 401). */
@HiltViewModel
class SessionViewModel @Inject constructor(
    observeSession: ObserveSessionUseCase,
    private val logoutUseCase: LogoutUseCase,
) : ViewModel() {

    val session: StateFlow<UserSession?> = observeSession()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun logout() = viewModelScope.launch { logoutUseCase() }
}

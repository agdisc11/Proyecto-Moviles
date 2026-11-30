package com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kt_demohilt.core.settings.SettingsManager
import com.upchiapas.kt_demohilt.core.settings.ThemeMode
import com.upchiapas.kt_demohilt.core.settings.UserSettings
import com.upchiapas.kt_demohilt.features.auth.domain.usecases.LogoutUseCase
import com.upchiapas.kt_demohilt.features.auth.domain.usecases.ObserveSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val name: String = "",
    val email: String = "",
    val settings: UserSettings = UserSettings(),
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    observeSession: ObserveSessionUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val settingsManager: SettingsManager,
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = combine(
        observeSession(),
        settingsManager.settings,
    ) { session, settings ->
        ProfileUiState(
            name = session?.name.orEmpty(),
            email = session?.email.orEmpty(),
            settings = settings,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    fun changeStepGoal(delta: Int) {
        val value = (uiState.value.settings.stepGoal + delta).coerceIn(1_000, 30_000)
        viewModelScope.launch { settingsManager.setStepGoal(value) }
    }

    fun changeDistanceGoal(deltaKm: Float) {
        val value = (uiState.value.settings.distanceGoalKm + deltaKm).coerceIn(0.5f, 50f)
        viewModelScope.launch { settingsManager.setDistanceGoalKm(value) }
    }

    fun setGoalReachedAlert(enabled: Boolean) {
        viewModelScope.launch { settingsManager.setGoalReachedAlert(enabled) }
    }

    fun setWeeklySummary(enabled: Boolean) {
        viewModelScope.launch { settingsManager.setWeeklySummary(enabled) }
    }

    fun cycleTheme() {
        val modes = ThemeMode.entries
        val next = modes[(uiState.value.settings.themeMode.ordinal + 1) % modes.size]
        viewModelScope.launch { settingsManager.setThemeMode(next) }
    }

    fun logout() {
        viewModelScope.launch { logoutUseCase() }
    }
}
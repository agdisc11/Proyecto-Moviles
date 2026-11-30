package com.upchiapas.kt_demohilt.core.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode(val label: String) {
    SYSTEM("Sistema"),
    LIGHT("Claro"),
    DARK("Oscuro"),
}

data class UserSettings(
    val stepGoal: Int = 10_000,
    val distanceGoalKm: Float = 7.5f,
    val goalReachedAlert: Boolean = true,
    val weeklySummary: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
)

private val Context.andaraSettingsStore by preferencesDataStore(name = "andara_settings")

@Singleton
class SettingsManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val STEP_GOAL = intPreferencesKey("step_goal")
        val DISTANCE_GOAL = floatPreferencesKey("distance_goal_km")
        val GOAL_ALERT = booleanPreferencesKey("goal_reached_alert")
        val WEEKLY_SUMMARY = booleanPreferencesKey("weekly_summary")
        val THEME = stringPreferencesKey("theme_mode")
    }

    val settings: Flow<UserSettings> = context.andaraSettingsStore.data.map { prefs ->
        val defaults = UserSettings()
        UserSettings(
            stepGoal = prefs[Keys.STEP_GOAL] ?: defaults.stepGoal,
            distanceGoalKm = prefs[Keys.DISTANCE_GOAL] ?: defaults.distanceGoalKm,
            goalReachedAlert = prefs[Keys.GOAL_ALERT] ?: defaults.goalReachedAlert,
            weeklySummary = prefs[Keys.WEEKLY_SUMMARY] ?: defaults.weeklySummary,
            themeMode = prefs[Keys.THEME]
                ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: defaults.themeMode,
        )
    }

    suspend fun setStepGoal(value: Int) {
        context.andaraSettingsStore.edit { it[Keys.STEP_GOAL] = value }
    }

    suspend fun setDistanceGoalKm(value: Float) {
        context.andaraSettingsStore.edit { it[Keys.DISTANCE_GOAL] = value }
    }

    suspend fun setGoalReachedAlert(value: Boolean) {
        context.andaraSettingsStore.edit { it[Keys.GOAL_ALERT] = value }
    }

    suspend fun setWeeklySummary(value: Boolean) {
        context.andaraSettingsStore.edit { it[Keys.WEEKLY_SUMMARY] = value }
    }

    suspend fun setThemeMode(value: ThemeMode) {
        context.andaraSettingsStore.edit { it[Keys.THEME] = value.name }
    }
}
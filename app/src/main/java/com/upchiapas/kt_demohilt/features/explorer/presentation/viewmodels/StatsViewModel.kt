package com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Route
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.RouteStatus
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.ObserveRouteHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import com.upchiapas.kt_demohilt.core.settings.SettingsManager


private val LOCALE = Locale.forLanguageTag("es-MX")

enum class StatsPeriod(val label: String) {
    DAILY("Diario"),
    WEEKLY("Semanal"),
    MONTHLY("Mensual"),
}

/** Una barra del gráfico: un bloque de horas, un día o una semana del mes. */
data class StatsBucket(
    val label: String,
    val title: String,
    val steps: Int,
    val distanceMeters: Float,
    val durationSeconds: Long,
)

data class StatsUiState(
    val period: StatsPeriod = StatsPeriod.WEEKLY,
    val buckets: List<StatsBucket> = emptyList(),
    val selectedIndex: Int = 0,
    val goalSteps: Int? = null,
    val goalsMet: Int = 0,
    val averageDailySteps: Int? = null,
    val totalDistanceMeters: Float = 0f,
    val totalDurationSeconds: Long = 0L,
) {
    val selected: StatsBucket? get() = buckets.getOrNull(selectedIndex)
    val hasData: Boolean get() = buckets.any { it.steps > 0 || it.distanceMeters > 0f }
}

private class Built(
    val buckets: List<StatsBucket>,
    val currentIndex: Int,
    val goal: Int?,
    val elapsedDays: Int?,
)

private fun Route.startAt(): ZonedDateTime =
    Instant.ofEpochMilli(startTime).atZone(ZoneId.systemDefault())

private fun Route.durationSeconds(): Long =
    (((endTime ?: startTime) - startTime) / 1000L).coerceAtLeast(0L)

private fun bucketOf(label: String, title: String, routes: List<Route>) = StatsBucket(
    label = label,
    title = title,
    steps = routes.sumOf { it.totalSteps },
    distanceMeters = routes.sumOf { it.totalDistanceMeters.toDouble() }.toFloat(),
    durationSeconds = routes.sumOf { it.durationSeconds() },
)

private fun buildDaily(routes: List<Route>, now: ZonedDateTime): Built {
    val today = now.toLocalDate()
    val todays = routes.filter { it.startAt().toLocalDate() == today }
    val buckets = (0 until 6).map { i ->
        val from = i * 4
        bucketOf(
            label = "${from}h",
            title = String.format(Locale.US, "%02d:00 – %02d:00", from, from + 4),
            routes = todays.filter { it.startAt().hour in from until from + 4 },
        )
    }
    return Built(buckets, now.hour / 4, goal = null, elapsedDays = null)
}

private fun buildWeekly(routes: List<Route>, now: ZonedDateTime, goal: Int): Built {
    val today = now.toLocalDate()
    val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val labels = listOf("L", "M", "X", "J", "V", "S", "D")
    val buckets = (0 until 7).map { i ->
        val day = monday.plusDays(i.toLong())
        val dayName = day.dayOfWeek.getDisplayName(TextStyle.FULL, LOCALE).replaceFirstChar { it.uppercase() }
        val title = if (day == today) {
            "Hoy · $dayName"
        } else {
            "$dayName ${day.dayOfMonth} ${day.month.getDisplayName(TextStyle.SHORT, LOCALE)}"
        }
        bucketOf(labels[i], title, routes.filter { it.startAt().toLocalDate() == day })
    }
    return Built(buckets, today.dayOfWeek.value - 1, goal = goal, elapsedDays = today.dayOfWeek.value)
}

private fun buildMonthly(routes: List<Route>, now: ZonedDateTime): Built {
    val today = now.toLocalDate()
    val daysInMonth = today.lengthOfMonth()
    val buckets = (0 until 5).mapNotNull { i ->
        val from = i * 7 + 1
        val to = minOf(i * 7 + 7, daysInMonth)
        if (from > daysInMonth) {
            null
        } else {
            bucketOf(
                label = "S${i + 1}",
                title = "Días $from–$to",
                routes = routes.filter {
                    val d = it.startAt().toLocalDate()
                    d.year == today.year && d.month == today.month && d.dayOfMonth in from..to
                },
            )
        }
    }
    return Built(buckets, (today.dayOfMonth - 1) / 7, goal = null, elapsedDays = today.dayOfMonth)
}

@HiltViewModel
class StatsViewModel @Inject constructor(
    observeRouteHistory: ObserveRouteHistoryUseCase,
    settingsManager: SettingsManager,
    ) : ViewModel() {

    private val period = MutableStateFlow(StatsPeriod.WEEKLY)
    private val selected = MutableStateFlow<Int?>(null)

    val uiState: StateFlow<StatsUiState> = combine(
        observeRouteHistory(), period, selected, settingsManager.settings,
        ) { history, p, sel, settings ->
        val routes = history.filter { it.status == RouteStatus.COMPLETED }
        val now = ZonedDateTime.now()
        val built = when (p) {
            StatsPeriod.DAILY -> buildDaily(routes, now)
            StatsPeriod.WEEKLY -> buildWeekly(routes, now, settings.stepGoal,)
            StatsPeriod.MONTHLY -> buildMonthly(routes, now)
        }
        val totalSteps = built.buckets.sumOf { it.steps }
        StatsUiState(
            period = p,
            buckets = built.buckets,
            selectedIndex = (sel ?: built.currentIndex).coerceIn(0, (built.buckets.size - 1).coerceAtLeast(0)),
            goalSteps = built.goal,
            goalsMet = built.goal?.let { g -> built.buckets.count { it.steps >= g } } ?: 0,
            averageDailySteps = built.elapsedDays?.let { totalSteps / it.coerceAtLeast(1) },
            totalDistanceMeters = built.buckets.sumOf { it.distanceMeters.toDouble() }.toFloat(),
            totalDurationSeconds = built.buckets.sumOf { it.durationSeconds },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsUiState())

    fun onPeriodChange(value: StatsPeriod) {
        period.value = value
        selected.value = null
    }

    fun onSelect(index: Int) {
        selected.value = index
    }
}
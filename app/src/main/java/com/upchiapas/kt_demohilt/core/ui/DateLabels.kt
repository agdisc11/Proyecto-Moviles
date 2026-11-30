package com.upchiapas.kt_demohilt.core.ui

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ES_MX = Locale.forLanguageTag("es-MX")

/** "Hoy", "Ayer" o "27 nov". */
fun dayLabel(millis: Long): String {
    val date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
    val today = LocalDate.now()
    return when (date) {
        today -> "Hoy"
        today.minusDays(1) -> "Ayer"
        else -> date.format(DateTimeFormatter.ofPattern("d MMM", ES_MX))
    }
}

/** Título de un recorrido según la hora a la que empezó. */
fun walkTitle(startMillis: Long): String {
    val hour = Instant.ofEpochMilli(startMillis).atZone(ZoneId.systemDefault()).hour
    return when {
        hour < 12 -> "Paseo de la mañana"
        hour < 19 -> "Paseo de la tarde"
        else -> "Paseo de la noche"
    }
}
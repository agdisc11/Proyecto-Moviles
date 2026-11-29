package com.upchiapas.kt_demohilt.core.ui

import java.text.NumberFormat
import java.util.Locale

/** 8420 -> "8,420" */
fun formatSteps(steps: Int): String = NumberFormat.getIntegerInstance(Locale.US).format(steps)

/** 6400.0 m -> "6.4 km" */
fun formatKm(meters: Double): String = String.format(Locale.US, "%.1f km", meters / 1000.0)

/** 78 min -> "1 h 18 min"; 47 min -> "47 min" */
fun formatDuration(totalMinutes: Int): String {
    val h = totalMinutes / 60
    val m = totalMinutes % 60
    return if (h > 0) "$h h $m min" else "$m min"
}

/** 2054 s -> "34:18" (mm:ss) */
fun formatClock(totalSeconds: Int): String =
    String.format(Locale.US, "%02d:%02d", totalSeconds / 60, totalSeconds % 60)

/** 240f -> "240 m"; 1250f -> "1.3 km" */
fun formatDistance(meters: Float): String =
    if (meters < 1000f) "${meters.toInt()} m" else String.format(Locale.US, "%.1f km", meters / 1000f)

/** 3420.0 m -> "3.42 km" (dos decimales, como en el mapa en vivo y el resumen) */
fun formatKmPrecise(meters: Double): String = String.format(Locale.US, "%.2f km", meters / 1000.0)

/** Ritmo en min/km: 2820 s y 4850 m -> "9:41". Con menos de 50 m devuelve "--:--". */
fun formatPace(durationSeconds: Long, distanceMeters: Float): String {
    if (distanceMeters < 50f) return "--:--"
    val secondsPerKm = (durationSeconds / (distanceMeters / 1000f)).toInt()
    return String.format(Locale.US, "%d:%02d", secondsPerKm / 60, secondsPerKm % 60)
}
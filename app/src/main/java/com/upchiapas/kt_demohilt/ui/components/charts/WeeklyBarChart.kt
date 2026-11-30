package com.upchiapas.kt_demohilt.ui.components.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.upchiapas.kt_demohilt.ui.theme.PillShape

/**
 * Barras de pasos con línea punteada de meta (opcional). La barra seleccionada va en naranja,
 * el resto en lima olivo. Sirve para periodos de cualquier cantidad de barras.
 */
@Composable
fun WeeklyBarChart(
    values: List<Int>,
    labels: List<String>,
    goal: Int?,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    chartHeight: Dp = 150.dp,
) {
    val max = maxOf(values.maxOrNull() ?: 0, goal ?: 0).coerceAtLeast(1).toFloat()
    val goalColor = MaterialTheme.colorScheme.outline
    Column(modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(chartHeight)) {
            Canvas(Modifier.fillMaxSize()) {
                if (goal != null) {
                    val y = size.height * (1f - goal / max)
                    drawLine(
                        color = goalColor, start = Offset(0f, y), end = Offset(size.width, y), strokeWidth = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
                    )
                }
            }
            Row(
                Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                values.forEachIndexed { i, v ->
                    val barHeight = (chartHeight * (v / max)).coerceAtLeast(6.dp)
                    Box(
                        Modifier.width(26.dp).height(barHeight)
                            .clip(PillShape)
                            .background(if (i == selectedIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary)
                            .clickable { onSelect(i) },
                    )
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            labels.forEachIndexed { i, l ->
                Text(
                    l,
                    modifier = Modifier.width(26.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (i == selectedIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
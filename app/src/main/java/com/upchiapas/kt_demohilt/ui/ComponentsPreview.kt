package com.upchiapas.kt_demohilt.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraButton
import com.upchiapas.kt_demohilt.ui.components.buttons.AndaraButtonStyle
import com.upchiapas.kt_demohilt.ui.components.cards.AndaraCard
import com.upchiapas.kt_demohilt.ui.components.cards.OfferCard
import com.upchiapas.kt_demohilt.ui.components.cards.RouteCard
import com.upchiapas.kt_demohilt.ui.components.cards.StatTile
import com.upchiapas.kt_demohilt.ui.components.charts.WeeklyBarChart
import com.upchiapas.kt_demohilt.ui.components.chips.AndaraChip
import com.upchiapas.kt_demohilt.ui.components.inputs.AndaraTextField
import com.upchiapas.kt_demohilt.ui.components.navigation.AndaraBottomBar
import com.upchiapas.kt_demohilt.ui.components.navigation.AndaraSegmentedControl
import com.upchiapas.kt_demohilt.ui.components.navigation.AndaraTab
import com.upchiapas.kt_demohilt.ui.components.progress.StepsRing
import com.upchiapas.kt_demohilt.ui.theme.Kt_demohiltTheme

/** Catálogo para revisar los componentes en el panel de Preview (claro y oscuro). */
@Preview(showBackground = true, heightDp = 1500)
@Preview(showBackground = true, heightDp = 1500, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ComponentsCatalog() {
    Kt_demohiltTheme {
        Surface {
            var email by remember { mutableStateOf("sofia.mendoza@andara.app") }
            var seg by remember { mutableIntStateOf(0) }
            var day by remember { mutableIntStateOf(4) }
            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    StepsRing(steps = 8420, goal = 10000, icon = Icons.Outlined.DirectionsWalk)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    StatTile("312 kcal", "Calorías", icon = Icons.Outlined.LocalFireDepartment)
                    StatTile("6.4 km", "Distancia", icon = Icons.Outlined.DirectionsWalk)
                    StatTile("1 h 18 min", "Tiempo", icon = Icons.Outlined.DirectionsWalk)
                }
                AndaraButton("Iniciar recorrido", onClick = {}, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AndaraButton("Guardar", onClick = {}, style = AndaraButtonStyle.Secondary)
                    AndaraButton("Cancelar", onClick = {}, style = AndaraButtonStyle.Text)
                }
                AndaraTextField(email, { email = it }, "Correo electrónico", leadingIcon = Icons.Outlined.Email)
                AndaraTextField("secreto123", {}, "Contraseña", leadingIcon = Icons.Outlined.Lock, isPassword = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AndaraChip("Ofertas", selected = true, onClick = {})
                    AndaraChip("Cafés", selected = false, onClick = {})
                    AndaraChip("Comida", selected = false, onClick = {})
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OfferCard("Café Brisa", "240 m", "2x1 Café", null, {}, Modifier.weight(1f))
                    OfferCard("Taller Botánica", "480 m", "-15 %", null, {}, Modifier.weight(1f))
                }
                AndaraSegmentedControl(listOf("Lugares guardados", "Recorridos"), seg, { seg = it })
                RouteCard("Parque del Oeste", "4.85 km · 47 min · 6,180 pasos", "Hoy", {})
                AndaraCard(Modifier.fillMaxWidth()) {
                    WeeklyBarChart(
                        values = listOf(7200, 8100, 6400, 9800, 8420, 5000, 9200),
                        labels = listOf("L", "M", "X", "J", "V", "S", "D"),
                        goal = 10000, selectedIndex = day, onSelect = { day = it },
                    )
                }
                AndaraBottomBar(AndaraTab.Home, onTabSelected = {}, onRouteButtonClick = {})
            }
        }
    }
}

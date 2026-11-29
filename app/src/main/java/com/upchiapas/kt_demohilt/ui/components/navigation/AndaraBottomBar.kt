package com.upchiapas.kt_demohilt.ui.components.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.upchiapas.kt_demohilt.ui.theme.CoralInk
import com.upchiapas.kt_demohilt.ui.theme.PillShape
import com.upchiapas.kt_demohilt.ui.theme.RoundShape
import com.upchiapas.kt_demohilt.ui.theme.WarmSand

enum class AndaraTab(val icon: ImageVector, val label: String) {
    Home(Icons.Outlined.Home, "Inicio"),
    Discover(Icons.Outlined.Explore, "Descubrir"),
    Stats(Icons.Outlined.BarChart, "Estadísticas"),
    Profile(Icons.Outlined.Person, "Perfil"),
}

/**
 * Barra inferior flotante en píldora naranja con botón central ámbar (iniciar/pausar recorrido).
 * Deja `Spacing.bottomBarClearance` libre en el contenido de la pantalla.
 */
@Composable
fun AndaraBottomBar(
    selected: AndaraTab?,
    onTabSelected: (AndaraTab) -> Unit,
    onRouteButtonClick: () -> Unit,
    modifier: Modifier = Modifier,
    recording: Boolean = false,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 20.dp).height(64.dp)
            .shadow(10.dp, PillShape, ambientColor = MaterialTheme.colorScheme.primary, spotColor = MaterialTheme.colorScheme.primary)
            .clip(PillShape).background(MaterialTheme.colorScheme.primary),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TabItem(AndaraTab.Home, selected, onTabSelected)
        TabItem(AndaraTab.Discover, selected, onTabSelected)
        Box(
            modifier = Modifier.offset(y = (-6).dp).size(56.dp).shadow(6.dp, RoundShape)
                .clip(RoundShape).background(MaterialTheme.colorScheme.secondary)
                .clickable(role = Role.Button, onClick = onRouteButtonClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                if (recording) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = if (recording) "Pausar recorrido" else "Iniciar recorrido",
                tint = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier.size(28.dp),
            )
        }
        TabItem(AndaraTab.Stats, selected, onTabSelected)
        TabItem(AndaraTab.Profile, selected, onTabSelected)
    }
}

@Composable
private fun TabItem(tab: AndaraTab, selected: AndaraTab?, onSelected: (AndaraTab) -> Unit) {
    val active = tab == selected
    Box(
        modifier = Modifier.size(44.dp).clip(RoundShape)
            .background(if (active) WarmSand else androidx.compose.ui.graphics.Color.Transparent)
            .clickable(role = Role.Tab) { onSelected(tab) },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            tab.icon, contentDescription = tab.label,
            tint = if (active) CoralInk else MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(22.dp),
        )
    }
}

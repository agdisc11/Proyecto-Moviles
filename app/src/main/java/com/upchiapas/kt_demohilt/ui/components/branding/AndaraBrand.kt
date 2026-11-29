package com.upchiapas.kt_demohilt.ui.components.branding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Navigation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp

/** Logo cuadrado naranja + "Andara" + lema. Se usa en Login y Registro. */
@Composable
fun AndaraBrandHeader(modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(64.dp).clip(MaterialTheme.shapes.large).background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.Navigation, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(32.dp))
        }
        Spacer(Modifier.height(12.dp))
        Text("Andara", style = MaterialTheme.typography.displayLarge)
        Text(
            "Walk. Discover. Connect.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Fondo de las pantallas de acceso: lienzo marfil con dos manchas suaves (lima y coral). */
@Composable
fun AuthBackdrop(content: @Composable () -> Unit) {
    val blobA = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
    val blobB = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
    Box(
        Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .drawBehind {
                drawCircle(blobA, radius = size.width * 0.55f, center = Offset(size.width * 0.95f, size.height * 0.04f))
                drawCircle(blobB, radius = size.width * 0.35f, center = Offset(0f, size.height * 0.22f))
            },
    ) { content() }
}

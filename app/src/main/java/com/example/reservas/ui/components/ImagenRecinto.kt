// Imagen de cada recinto según su tipo de deporte: un ícono dentro de un círculo con los colores de la app.
// Así cada tarjeta se reconoce de un vistazo (fútbol, rugby, básquetbol, etc.).
package com.example.reservas.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Sports
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material.icons.filled.SportsMma
import androidx.compose.material.icons.filled.SportsRugby
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.material.icons.filled.SportsVolleyball
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Elige el ícono según el texto del tipo (sin importar mayúsculas)
fun iconoPorTipo(tipo: String): ImageVector {
    val t = tipo.lowercase()
    return when {
        "rugby" in t -> Icons.Default.SportsRugby
        "básquet" in t || "basquet" in t -> Icons.Default.SportsBasketball
        "vóle" in t || "vole" in t -> Icons.Default.SportsVolleyball
        "combate" in t || "marcial" in t -> Icons.Default.SportsMma
        "muscula" in t || "gimnasio" in t -> Icons.Default.FitnessCenter
        "tenis" in t -> Icons.Default.SportsTennis
        "fútbol" in t || "futbol" in t || "atletismo" in t -> Icons.Default.SportsSoccer
        else -> Icons.Default.Sports
    }
}

@Composable
fun ImagenRecinto(
    tipo: String,
    modifier: Modifier = Modifier,
    tamano: Dp = 48.dp
) {
    Box(
        modifier = modifier
            .size(tamano)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = iconoPorTipo(tipo),
            contentDescription = "Imagen de $tipo",
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(tamano * 0.6f)
        )
    }
}

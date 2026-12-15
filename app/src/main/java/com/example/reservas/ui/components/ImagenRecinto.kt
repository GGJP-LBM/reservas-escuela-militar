// Imagen de cada recinto según su tipo de deporte: un ícono sobre un fondo con el color de ese deporte.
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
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

// Colores del cuadro de cada deporte: fondo e ícono. Cambian con el tema para mantener el contraste.
data class ColoresDeporte(val fondo: Color, val icono: Color)

fun coloresPorTipo(tipo: String, oscuro: Boolean): ColoresDeporte {
    val t = tipo.lowercase()
    return when {
        "rugby" in t ->
            if (oscuro) ColoresDeporte(Color(0xFF4A3D12), Color(0xFFE3C55B)) else ColoresDeporte(Color(0xFFF1E7C2), Color(0xFF6B5510))
        "básquet" in t || "basquet" in t ->
            if (oscuro) ColoresDeporte(Color(0xFF4A2C17), Color(0xFFF0B27A)) else ColoresDeporte(Color(0xFFF6DFCB), Color(0xFF8A4A1C))
        "vóle" in t || "vole" in t ->
            if (oscuro) ColoresDeporte(Color(0xFF1F3350), Color(0xFFA9BEDD)) else ColoresDeporte(Color(0xFFDCE6F5), Color(0xFF24427A))
        "combate" in t || "marcial" in t ->
            if (oscuro) ColoresDeporte(Color(0xFF4A2020), Color(0xFFF0A9A0)) else ColoresDeporte(Color(0xFFF5DCD8), Color(0xFF8A2A20))
        "muscula" in t || "gimnasio" in t ->
            if (oscuro) ColoresDeporte(Color(0xFF33294A), Color(0xFFC5B5E6)) else ColoresDeporte(Color(0xFFE6DFF3), Color(0xFF4A3880))
        "fútbol" in t || "futbol" in t || "atletismo" in t ->
            if (oscuro) ColoresDeporte(Color(0xFF23482F), Color(0xFFB9C8B4)) else ColoresDeporte(Color(0xFFDDE7DA), Color(0xFF2F5A3C))
        else ->
            if (oscuro) ColoresDeporte(Color(0xFF2A342C), Color(0xFFC8D2C6)) else ColoresDeporte(Color(0xFFE4E9E2), Color(0xFF3A463C))
    }
}

@Composable
fun ImagenRecinto(
    tipo: String,
    modifier: Modifier = Modifier,
    tamano: Dp = 48.dp,
    // Círculo por defecto; la lista de recintos usa un cuadro redondeado
    forma: Shape = CircleShape
) {
    // El tema es oscuro si su color de fondo es oscuro
    val oscuro = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val colores = coloresPorTipo(tipo, oscuro)
    Box(
        modifier = modifier
            .size(tamano)
            .clip(forma)
            .background(colores.fondo),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = iconoPorTipo(tipo),
            contentDescription = "Imagen de $tipo",
            tint = colores.icono,
            modifier = Modifier.size(tamano * 0.55f)
        )
    }
}

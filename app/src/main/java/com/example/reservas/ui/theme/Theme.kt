// RESPONSABLE: Bastián Henríquez
// Tema Material 3 de la app: colores (claro y oscuro), formas redondeadas y tipografía.
// Se usa en MainActivity con ReservasTheme { ... }
package com.example.reservas.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// ---------- Colores de la identidad (iguales en los dos temas) ----------
// Cabecera verde oscuro con degradado: se usa en el inicio de sesión y en el inicio
val VerdeCabecera = Color(0xFF2E5339)
val VerdeCabeceraFin = Color(0xFF1B3A25)
val SobreCabecera = Color(0xFFF2F5F0)
val DegradadoCabecera = Brush.linearGradient(listOf(VerdeCabecera, VerdeCabeceraFin))

// Verde salvia (grisáceo): tarjeta destacada y avatar dentro de la cabecera
val Salvia = Color(0xFFB9C8B4)
val SobreSalvia = Color(0xFF14261A)

// Dorado: solo para la estrella de favorito
private val DoradoClaro = Color(0xFFC99A1A)
private val DoradoOscuro = Color(0xFFE3C55B)

private val EsquemaClaro = lightColorScheme(
    primary = Color(0xFF2F5A3C),
    onPrimary = Color.White,
    // La barra superior usa primaryContainer: en claro también es verde oscuro con texto blanco
    primaryContainer = VerdeCabecera,
    onPrimaryContainer = SobreCabecera,
    secondary = DoradoClaro,
    onSecondary = Color.White,
    // Filtro seleccionado y pestaña activa de la barra inferior
    secondaryContainer = Color(0xFF2F5A3C),
    onSecondaryContainer = Color.White,
    // Estado "Pendiente" de una reserva (ámbar suave)
    tertiaryContainer = Color(0xFFF1E7C2),
    onTertiaryContainer = Color(0xFF4A3A05),
    background = Color(0xFFF3F5F1),
    onBackground = Color(0xFF18201B),
    surface = Color(0xFFF3F5F1),
    onSurface = Color(0xFF18201B),
    surfaceVariant = Color(0xFFE4E9E2),
    onSurfaceVariant = Color(0xFF55615A),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color(0xFFF5F7F3),
    surfaceContainerHighest = Color(0xFFECF0EA),
    outline = Color(0xFFAEB9AD),
    outlineVariant = Color(0xFFDDE3DA)
)

private val EsquemaOscuro = darkColorScheme(
    primary = Salvia,
    onPrimary = SobreSalvia,
    primaryContainer = VerdeCabecera,
    onPrimaryContainer = SobreCabecera,
    secondary = DoradoOscuro,
    onSecondary = Color(0xFF2A1F00),
    secondaryContainer = Salvia,
    onSecondaryContainer = SobreSalvia,
    tertiaryContainer = Color(0xFF4A3D12),
    onTertiaryContainer = Color(0xFFF0DFA0),
    background = Color(0xFF101411),
    onBackground = Color(0xFFE8ECE6),
    surface = Color(0xFF101411),
    onSurface = Color(0xFFE8ECE6),
    surfaceVariant = Color(0xFF232C25),
    onSurfaceVariant = Color(0xFFA9B3A8),
    surfaceContainerLowest = Color(0xFF0C0F0D),
    surfaceContainerLow = Color(0xFF1A211C),
    surfaceContainer = Color(0xFF1A211C),
    surfaceContainerHigh = Color(0xFF232C25),
    surfaceContainerHighest = Color(0xFF2A342C),
    outline = Color(0xFF4A5A4C),
    outlineVariant = Color(0xFF2A342C)
)

// Esquinas más redondeadas que las de Material por defecto
private val Formas = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

// Misma tipografía de Material, con los títulos en negrita para marcar mejor la jerarquía
private val Tipografia = Typography().let { base ->
    base.copy(
        headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.Bold),
        headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.Bold),
        titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Bold),
        titleMedium = base.titleMedium.copy(fontWeight = FontWeight.Bold),
        labelLarge = base.labelLarge.copy(fontWeight = FontWeight.Bold)
    )
}

@Composable
fun ReservasTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) EsquemaOscuro else EsquemaClaro,
        shapes = Formas,
        typography = Tipografia,
        content = content
    )
}

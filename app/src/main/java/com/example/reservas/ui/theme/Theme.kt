// RESPONSABLE: Bastián Henríquez
// Tema Material 3 de la app (colores). Se usa en MainActivity con ReservasTheme { ... }
package com.example.reservas.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EsquemaClaro = lightColorScheme(
    primary = Color(0xFF2E5339),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC8E6C9),
    onPrimaryContainer = Color(0xFF0B2A14),
    background = Color(0xFFF8FAF7),
    surface = Color(0xFFF8FAF7)
)

private val EsquemaOscuro = darkColorScheme(
    primary = Color(0xFF9FD3A7),
    onPrimary = Color(0xFF0B2A14),
    primaryContainer = Color(0xFF1F3D28),
    onPrimaryContainer = Color(0xFFC8E6C9)
)

@Composable
fun ReservasTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) EsquemaOscuro else EsquemaClaro,
        content = content
    )
}

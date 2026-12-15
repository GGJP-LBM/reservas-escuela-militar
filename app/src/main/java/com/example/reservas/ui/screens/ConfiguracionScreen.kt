// Menú de configuración: una fila por sección. Antes todo estaba junto en "Mi perfil".
package com.example.reservas.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.reservas.BuildConfig
import com.example.reservas.navigation.SeccionConfiguracion
import com.example.reservas.ui.components.BarraSuperior

@Composable
fun ConfiguracionScreen(
    onSeccion: (SeccionConfiguracion) -> Unit,
    onVolver: () -> Unit
) {
    Scaffold(
        topBar = { BarraSuperior(titulo = "Configuración", alVolver = onVolver) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            SeccionConfiguracion.entries.forEach { seccion ->
                ListItem(
                    headlineContent = { Text(seccion.titulo) },
                    supportingContent = { Text(seccion.descripcion) },
                    leadingContent = {
                        Icon(
                            imageVector = iconoDe(seccion),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingContent = {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                    },
                    // onClickLabel: el lector de pantalla dice "Abrir Apariencia"
                    modifier = Modifier.clickable(onClickLabel = "Abrir ${seccion.titulo}") { onSeccion(seccion) }
                )
                HorizontalDivider()
            }
            Text(
                text = "Reservas Escuela Militar · versión ${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

// when sin "else": si se agrega una sección al enum, el compilador obliga a darle un ícono
private fun iconoDe(seccion: SeccionConfiguracion): ImageVector = when (seccion) {
    SeccionConfiguracion.APARIENCIA -> Icons.Default.Palette
    SeccionConfiguracion.SEGURIDAD -> Icons.Default.Lock
    SeccionConfiguracion.CUENTA -> Icons.Default.AccountCircle
}

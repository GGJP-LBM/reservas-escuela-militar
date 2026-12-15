// Barra de navegación inferior (Material 3) con las tres secciones principales de la app.
// Está al alcance del pulgar y muestra siempre en qué sección está el usuario.
package com.example.reservas.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.reservas.navigation.Pestana

@Composable
fun BarraInferior(
    actual: Pestana,
    alElegir: (Pestana) -> Unit
) {
    NavigationBar {
        Pestana.entries.forEach { pestana ->
            NavigationBarItem(
                selected = pestana == actual,
                // Tocar la pestaña en la que ya se está no vuelve a navegar
                onClick = { if (pestana != actual) alElegir(pestana) },
                // El ícono no lleva descripción porque la etiqueta de texto ya dice lo mismo
                icon = {
                    Icon(
                        imageVector = when (pestana) {
                            Pestana.RECINTOS -> Icons.Default.Home
                            Pestana.MIS_RESERVAS -> Icons.Default.DateRange
                            Pestana.PERFIL -> Icons.Default.Person
                        },
                        contentDescription = null
                    )
                },
                label = { Text(pestana.etiqueta) }
            )
        }
    }
}

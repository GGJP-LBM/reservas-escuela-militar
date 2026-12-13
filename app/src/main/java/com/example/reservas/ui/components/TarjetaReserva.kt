// RESPONSABLE: Martín Valdés
// Tarjeta que muestra una reserva. El color del estado cambia con una animación.
package com.example.reservas.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.reservas.model.Reserva
import com.example.reservas.model.Rol

@Composable
fun TarjetaReserva(
    reserva: Reserva,
    acciones: @Composable ColumnScope.() -> Unit = {}
) {
    val colorObjetivo = when (reserva.estado) {
        "APROBADA" -> Color(0xFF2E7D32)
        "RECHAZADA" -> MaterialTheme.colorScheme.error
        else -> Color(0xFFF9A825)
    }
    // Animación: el color cambia suavemente cuando el administrador aprueba o rechaza
    val colorEstado by animateColorAsState(targetValue = colorObjetivo, label = "colorEstado")

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(reserva.recintoNombre, style = MaterialTheme.typography.titleMedium)
            Text("${reserva.fecha}  ·  ${reserva.bloque}")
            Text("${reserva.personas} personas  ·  ${reserva.motivo}")
            // Quién la pidió (sirve en el panel del administrador y en la agenda)
            if (reserva.usuarioNombre.isNotBlank()) {
                val rol = if (reserva.rolUsuario.isNotBlank()) " (${Rol.desde(reserva.rolUsuario).etiqueta})" else ""
                Text(
                    "Solicitado por: ${reserva.usuarioNombre}$rol",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(reserva.estado, color = colorEstado, fontWeight = FontWeight.Bold)
            acciones()
        }
    }
}

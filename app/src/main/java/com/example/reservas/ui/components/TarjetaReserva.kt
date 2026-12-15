// RESPONSABLE: Martín Valdés
// Tarjeta que muestra una reserva. El color del estado cambia con una animación.
// Accesibilidad: el estado se muestra con ícono + texto (no solo con color), usando colores del tema
// con buen contraste en claro y en oscuro, y el lector de pantalla lo anuncia como "Estado: Aprobada".
package com.example.reservas.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.reservas.model.EstadoReserva
import com.example.reservas.model.Reserva
import com.example.reservas.model.Rol

@Composable
fun TarjetaReserva(
    reserva: Reserva,
    acciones: @Composable ColumnScope.() -> Unit = {}
) {
    val estado = EstadoReserva.desde(reserva.estado)

    // Cada estado usa un par de colores del tema (fondo y texto) pensados para leerse bien juntos
    val esquema = MaterialTheme.colorScheme
    val fondoObjetivo = when (estado) {
        EstadoReserva.APROBADA -> esquema.primaryContainer
        EstadoReserva.RECHAZADA -> esquema.errorContainer
        EstadoReserva.PENDIENTE -> esquema.secondaryContainer
    }
    val colorTexto = when (estado) {
        EstadoReserva.APROBADA -> esquema.onPrimaryContainer
        EstadoReserva.RECHAZADA -> esquema.onErrorContainer
        EstadoReserva.PENDIENTE -> esquema.onSecondaryContainer
    }
    val icono = when (estado) {
        EstadoReserva.APROBADA -> Icons.Default.CheckCircle
        EstadoReserva.RECHAZADA -> Icons.Default.Cancel
        EstadoReserva.PENDIENTE -> Icons.Default.Schedule
    }
    // Animación: el color cambia suavemente cuando el administrador aprueba o rechaza
    val colorFondo by animateColorAsState(targetValue = fondoObjetivo, label = "colorEstado")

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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(colorFondo, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    // El lector de pantalla lee una sola frase en vez del ícono y el texto por separado
                    .semantics(mergeDescendants = true) {
                        contentDescription = "Estado: ${estado.etiqueta}. ${estado.descripcion}"
                    }
            ) {
                Icon(icono, contentDescription = null, tint = colorTexto, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(estado.etiqueta, color = colorTexto, fontWeight = FontWeight.Bold)
            }
            acciones()
        }
    }
}

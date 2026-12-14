// RESPONSABLE: Martín Valdés
// Formulario de nueva reserva (formulario validado + retroalimentación visual).
// Si llega un reservaId, la misma pantalla sirve para editar una reserva pendiente (PUT).
package com.example.reservas.ui.screens

import android.widget.Toast
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.reservas.model.rolActual
import com.example.reservas.ui.components.BarraSuperior
import com.example.reservas.ui.components.CampoFecha
import com.example.reservas.ui.components.CampoTexto
import com.example.reservas.ui.components.CargandoOError
import com.example.reservas.viewmodel.AuthViewModel
import com.example.reservas.viewmodel.RecintoViewModel
import com.example.reservas.viewmodel.ReservaViewModel

@Composable
fun NuevaReservaScreen(
    authVm: AuthViewModel,
    recintoId: Int,
    onVolver: () -> Unit,
    reservaId: Int? = null,     // null = reserva nueva; con valor = editar esa reserva
    reservaVm: ReservaViewModel = viewModel(),
    recintoVm: RecintoViewModel = viewModel()
) {
    val estado by reservaVm.estado.collectAsState()
    val recintos by recintoVm.recintos.collectAsState()
    val estadoRecintos by recintoVm.estado.collectAsState()
    val usuario by authVm.usuarioActual.collectAsState()
    val contexto = LocalContext.current

    val recinto = recintos.find { it.id == recintoId }
    val editando = reservaId != null

    // Al entrar: formulario vacío (nueva) o cargado con los datos de la reserva (edición)
    LaunchedEffect(reservaId) {
        if (reservaId == null) reservaVm.limpiar() else reservaVm.cargarParaEditar(reservaId)
    }

    // Cuando se guarda correctamente, avisamos y volvemos
    LaunchedEffect(estado.guardada) {
        if (estado.guardada) {
            val texto = if (editando) "Reserva actualizada" else "Reserva enviada, queda pendiente de aprobación"
            Toast.makeText(contexto, texto, Toast.LENGTH_LONG).show()
            reservaVm.limpiar()
            onVolver()
        }
    }

    Scaffold(
        topBar = { BarraSuperior(titulo = if (editando) "Editar reserva" else "Nueva reserva", alVolver = onVolver) }
    ) { padding ->
        // Sin recinto: cargando, error con Reintentar, o "ya no existe"
        if (recinto == null) {
            CargandoOError(
                estado = estadoRecintos,
                onReintentar = recintoVm::reintentar,
                modifier = Modifier.padding(padding)
            )
            return@Scaffold
        }
        // Editando: se espera a que llegue la reserva desde el servidor
        if (estado.cargandoEdicion) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        // Límite de personas según el rol de quien reserva
        val limite = usuario?.rolActual()?.limitePersonas(recinto.capacidad) ?: recinto.capacidad

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(recinto.nombre, style = MaterialTheme.typography.titleLarge)
            Text("Capacidad máxima: ${recinto.capacidad} personas")
            Text(
                "Tu límite: $limite personas",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(16.dp))

            // La fecha se elige con un calendario (no se pueden elegir días pasados)
            CampoFecha(
                valor = estado.fecha,
                alCambiar = reservaVm::onFechaChange,
                etiqueta = "Fecha de la reserva",
                error = estado.errorFecha,
                modifier = Modifier.fillMaxWidth()
            )
            CampoTexto(
                valor = estado.personas,
                alCambiar = reservaVm::onPersonasChange,
                etiqueta = "Cantidad de personas",
                error = estado.errorPersonas,
                modifier = Modifier.fillMaxWidth(),
                teclado = KeyboardType.Number
            )
            CampoTexto(
                valor = estado.motivo,
                alCambiar = reservaVm::onMotivoChange,
                etiqueta = "Motivo de la reserva",
                error = estado.errorMotivo,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Bloque horario", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                reservaVm.bloques.forEach { bloque ->
                    FilterChip(
                        selected = estado.bloque == bloque,
                        onClick = { reservaVm.onBloqueChange(bloque) },
                        label = { Text(bloque) }
                    )
                }
            }
            if (estado.errorBloque != null) {
                Text(estado.errorBloque!!, color = MaterialTheme.colorScheme.error)
            }

            if (estado.errorGeneral != null) {
                Spacer(Modifier.height(12.dp))
                Text(estado.errorGeneral!!, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    val u = usuario
                    if (u != null) reservaVm.guardar(u, recinto)
                },
                enabled = !estado.guardando,   // deshabilitado mientras el microservicio responde
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    when {
                        estado.guardando -> "Enviando..."
                        editando -> "Guardar cambios"
                        else -> "Enviar solicitud"
                    }
                )
            }
        }
    }
}

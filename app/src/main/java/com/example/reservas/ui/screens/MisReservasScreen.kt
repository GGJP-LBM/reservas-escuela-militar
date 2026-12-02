// RESPONSABLE: Martín Valdés
// Lista de reservas del usuario. Las aprobadas se pueden agregar al calendario del teléfono.
package com.example.reservas.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.reservas.model.Reserva
import com.example.reservas.ui.components.BarraSuperior
import com.example.reservas.ui.components.TarjetaReserva
import com.example.reservas.util.agregarAlCalendario
import com.example.reservas.viewmodel.AuthViewModel
import com.example.reservas.viewmodel.ReservaViewModel

@Composable
fun MisReservasScreen(
    authVm: AuthViewModel,
    onVolver: () -> Unit,
    reservaVm: ReservaViewModel = viewModel()
) {
    val usuario by authVm.usuarioActual.collectAsState()
    val contexto = LocalContext.current
    val usuarioId = usuario?.id ?: -1

    val flujo = remember(usuarioId) { reservaVm.reservasDe(usuarioId) }
    val reservas by flujo.collectAsState(initial = emptyList<Reserva>())

    Scaffold(
        topBar = { BarraSuperior(titulo = "Mis reservas", alVolver = onVolver) }
    ) { padding ->
        if (reservas.isEmpty()) {
            Text("Aún no tienes reservas", modifier = Modifier.padding(padding).padding(24.dp))
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(reservas, key = { it.id }) { reserva ->
                    TarjetaReserva(reserva) {
                        if (reserva.estado == "APROBADA") {
                            OutlinedButton(onClick = { agregarAlCalendario(contexto, reserva) }) {
                                Text("Agregar al calendario")
                            }
                        }
                        if (reserva.estado == "PENDIENTE") {
                            OutlinedButton(onClick = { reservaVm.eliminar(reserva.id) }) {
                                Text("Cancelar solicitud")
                            }
                        }
                    }
                }
            }
        }
    }
}

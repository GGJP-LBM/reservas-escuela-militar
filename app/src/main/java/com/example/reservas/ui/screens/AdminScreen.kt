// RESPONSABLE: Martín Valdés
// Panel del administrador: aprobar o rechazar las solicitudes pendientes.
// La misma pantalla sirve como "Agenda" de solo lectura para el encargado de rama (soloLectura = true).
package com.example.reservas.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.reservas.ui.components.BarraSuperior
import com.example.reservas.ui.components.TarjetaReserva
import com.example.reservas.viewmodel.ReservaViewModel

@Composable
fun AdminScreen(
    onVolver: () -> Unit,
    soloLectura: Boolean = false,
    reservaVm: ReservaViewModel = viewModel()
) {
    val reservas by reservaVm.todas.collectAsState()
    val error by reservaVm.error.collectAsState()
    val cargando by reservaVm.cargando.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Cada vez que se entra a la pantalla se pide la lista actualizada
    LaunchedEffect(Unit) { reservaVm.refrescar() }

    // Muestra el error del servidor (por ejemplo el 409) y luego lo limpia
    LaunchedEffect(error) {
        error?.let {
            snackbarHostState.showSnackbar(it)
            reservaVm.limpiarError()
        }
    }

    val titulo = if (soloLectura) "Agenda de recintos" else "Panel de administrador"

    Scaffold(
        topBar = { BarraSuperior(titulo = titulo, alVolver = onVolver) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (cargando && reservas.isEmpty()) {
            // Estado de carga: antes se mostraba el texto de "lista vacía" mientras aún se esperaba al servidor
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (reservas.isEmpty()) {
            Text("No hay solicitudes", modifier = Modifier.padding(padding).padding(24.dp))
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(reservas, key = { it.id }) { reserva ->
                    TarjetaReserva(reserva) {
                        // Solo el administrador ve los botones; el encargado de rama solo mira
                        if (!soloLectura && reserva.estado == "PENDIENTE") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { reservaVm.cambiarEstado(reserva.id, "APROBADA") }) {
                                    Text("Aprobar")
                                }
                                OutlinedButton(onClick = { reservaVm.cambiarEstado(reserva.id, "RECHAZADA") }) {
                                    Text("Rechazar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// RESPONSABLE: Martín Valdés
// Lista de reservas del usuario. Las aprobadas se pueden agregar al calendario del teléfono
// y las pendientes se pueden editar o cancelar.
package com.example.reservas.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.reservas.model.Reserva
import com.example.reservas.navigation.Pestana
import com.example.reservas.ui.components.BarraInferior
import com.example.reservas.ui.components.BarraSuperior
import com.example.reservas.ui.components.TarjetaReserva
import com.example.reservas.util.agregarAlCalendario
import com.example.reservas.viewmodel.AuthViewModel
import com.example.reservas.viewmodel.ReservaViewModel

@Composable
fun MisReservasScreen(
    authVm: AuthViewModel,
    onEditar: (reservaId: Int, recintoId: Int) -> Unit,
    alCambiarPestana: (Pestana) -> Unit,
    reservaVm: ReservaViewModel = viewModel()
) {
    val usuario by authVm.usuarioActual.collectAsState()
    val error by reservaVm.error.collectAsState()
    val cargando by reservaVm.cargando.collectAsState()
    val contexto = LocalContext.current
    val usuarioId = usuario?.id ?: -1
    val snackbarHostState = remember { SnackbarHostState() }
    // Solicitud que el usuario quiere cancelar (se pide confirmación antes de eliminarla)
    var porCancelar by remember { mutableStateOf<Reserva?>(null) }

    val flujo = remember(usuarioId) { reservaVm.reservasDe(usuarioId) }
    val reservas by flujo.collectAsState(initial = emptyList<Reserva>())

    // Al volver a esta pantalla (por ejemplo después de editar) se pide la lista actualizada
    LaunchedEffect(Unit) { reservaVm.refrescar() }

    // Si el servidor no responde, se avisa en vez de mostrar la lista vacía sin explicación
    LaunchedEffect(error) {
        error?.let {
            snackbarHostState.showSnackbar(it)
            reservaVm.limpiarError()
        }
    }

    Scaffold(
        topBar = { BarraSuperior(titulo = "Mis reservas") },
        bottomBar = { BarraInferior(actual = Pestana.MIS_RESERVAS, alElegir = alCambiarPestana) },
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
            Text("Aún no tienes reservas", modifier = Modifier.padding(padding).padding(24.dp))
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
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
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { onEditar(reserva.id, reserva.recintoId) }) {
                                    Text("Editar")
                                }
                                OutlinedButton(onClick = { porCancelar = reserva }) {
                                    Text("Cancelar solicitud")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirmación antes de cancelar: evita perder una solicitud por un toque accidental
    porCancelar?.let { reserva ->
        AlertDialog(
            onDismissRequest = { porCancelar = null },
            title = { Text("Cancelar solicitud") },
            text = {
                Text("¿Seguro que quieres cancelar tu solicitud de ${reserva.recintoNombre} para el ${reserva.fecha}, ${reserva.bloque}?")
            },
            confirmButton = {
                TextButton(onClick = {
                    reservaVm.eliminar(reserva.id)
                    porCancelar = null
                }) { Text("Sí, cancelar") }
            },
            dismissButton = {
                TextButton(onClick = { porCancelar = null }) { Text("No") }
            }
        )
    }
}

// Pantalla principal: lista de recintos deportivos. Desde aquí se navega a las demás pantallas.
package com.example.reservas.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.reservas.model.Recinto
import com.example.reservas.model.rolActual
import com.example.reservas.ui.components.BarraSuperior
import com.example.reservas.ui.components.ImagenRecinto
import com.example.reservas.viewmodel.AuthViewModel
import com.example.reservas.viewmodel.RecintoViewModel
import com.example.reservas.viewmodel.RecintosUiState

@Composable
fun RecintosScreen(
    authVm: AuthViewModel,
    onDetalle: (Int) -> Unit,
    onMisReservas: () -> Unit,
    onPerfil: () -> Unit,
    onAdmin: () -> Unit,
    onGestionRecintos: () -> Unit,
    onAgenda: () -> Unit,
    onSalir: () -> Unit,
    recintoVm: RecintoViewModel = viewModel()
) {
    val recintos by recintoVm.recintos.collectAsState()
    val estado by recintoVm.estado.collectAsState()
    val usuario by authVm.usuarioActual.collectAsState()
    val rol = usuario?.rolActual()

    // Al volver a esta pantalla se actualiza la lista (por si el administrador cambió algún recinto)
    LaunchedEffect(Unit) { recintoVm.refrescarEnSilencio() }

    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = "Recintos",
                acciones = {
                    IconButton(onClick = onPerfil) {
                        Icon(Icons.Default.Person, contentDescription = "Perfil")
                    }
                    IconButton(onClick = onMisReservas) {
                        Icon(Icons.Default.DateRange, contentDescription = "Mis reservas")
                    }
                    IconButton(onClick = onSalir) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar sesión")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Text(
                text = "Hola, ${usuario?.nombre ?: ""}",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp)
            )
            // Rol del usuario y su límite, para que sepa qué puede hacer
            if (rol != null) {
                Text(
                    text = rol.etiqueta + (rol.maxPersonas?.let { " · hasta $it personas por reserva" } ?: ""),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 4.dp)
                )
            }
            // Accesos que dependen del rol: cada rol ve solo lo que puede hacer
            if (rol != null && (rol.puedeResolverSolicitudes || rol.puedeVerAgenda || rol.puedeGestionarRecintos)) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (rol.puedeResolverSolicitudes) {
                        AssistChip(
                            onClick = onAdmin,
                            label = { Text("Solicitudes") },
                            leadingIcon = { Icon(Icons.Default.Settings, null, Modifier.size(AssistChipDefaults.IconSize)) }
                        )
                    } else if (rol.puedeVerAgenda) {
                        AssistChip(
                            onClick = onAgenda,
                            label = { Text("Agenda") },
                            leadingIcon = { Icon(Icons.Default.Event, null, Modifier.size(AssistChipDefaults.IconSize)) }
                        )
                    }
                    if (rol.puedeGestionarRecintos) {
                        AssistChip(
                            onClick = onGestionRecintos,
                            label = { Text("Gestionar recintos") },
                            leadingIcon = { Icon(Icons.Default.Place, null, Modifier.size(AssistChipDefaults.IconSize)) }
                        )
                    }
                }
            }
            // Se dibuja distinto según el estado de la consulta al microservicio
            when (val e = estado) {
                RecintosUiState.Cargando -> Column(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                }

                is RecintosUiState.Error -> Column(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(e.mensaje, color = MaterialTheme.colorScheme.error)
                    Button(
                        onClick = { recintoVm.reintentar() },
                        modifier = Modifier.padding(top = 12.dp)
                    ) {
                        Text("Reintentar")
                    }
                }

                RecintosUiState.Listo -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recintos, key = { it.id }) { recinto ->
                        TarjetaRecinto(recinto = recinto, alClick = { onDetalle(recinto.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaRecinto(recinto: Recinto, alClick: () -> Unit) {
    // Animación: cada tarjeta aparece con un fundido y se expande al cargarse
    val visible = remember { MutableTransitionState(false).apply { targetState = true } }

    AnimatedVisibility(
        visibleState = visible,
        enter = fadeIn() + expandVertically()
    ) {
        // onClickLabel: el lector de pantalla dice "Ver detalle de Estadio" en vez de solo "activar"
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClickLabel = "Ver detalle de ${recinto.nombre}") { alClick() }
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Imagen según el deporte del recinto
                ImagenRecinto(tipo = recinto.tipo)
                Column(modifier = Modifier.padding(start = 16.dp)) {
                    Text(recinto.nombre, style = MaterialTheme.typography.titleMedium)
                    Text(recinto.tipo, style = MaterialTheme.typography.bodyMedium)
                    Text("Capacidad: ${recinto.capacidad} personas", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
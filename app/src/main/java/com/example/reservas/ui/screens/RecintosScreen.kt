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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.reservas.model.FiltroRecintos
import com.example.reservas.model.Recinto
import com.example.reservas.model.Reserva
import com.example.reservas.model.ResumenReservas
import com.example.reservas.model.rolActual
import com.example.reservas.navigation.Pestana
import com.example.reservas.ui.components.BarraInferior
import com.example.reservas.ui.components.BarraSuperior
import com.example.reservas.ui.components.ImagenRecinto
import com.example.reservas.viewmodel.AuthViewModel
import com.example.reservas.viewmodel.FavoritosViewModel
import com.example.reservas.viewmodel.ReservaViewModel
import com.example.reservas.viewmodel.RecintoViewModel
import com.example.reservas.viewmodel.RecintosUiState

@Composable
fun RecintosScreen(
    authVm: AuthViewModel,
    // Preferencia de Apariencia: true = las tarjetas aparecen sin animación
    sinAnimaciones: Boolean = false,
    onDetalle: (Int) -> Unit,
    alCambiarPestana: (Pestana) -> Unit,
    onAdmin: () -> Unit,
    onGestionRecintos: () -> Unit,
    onAgenda: () -> Unit,
    onSalir: () -> Unit,
    recintoVm: RecintoViewModel = viewModel(),
    reservaVm: ReservaViewModel = viewModel(),
    favoritosVm: FavoritosViewModel = viewModel()
) {
    val recintos by recintoVm.recintos.collectAsState()
    val estado by recintoVm.estado.collectAsState()
    val usuario by authVm.usuarioActual.collectAsState()
    val rol = usuario?.rolActual()

    // Buscador y filtro por deporte. rememberSaveable: no se pierden al girar el teléfono
    var busqueda by rememberSaveable { mutableStateOf("") }
    var categoria by rememberSaveable { mutableStateOf<String?>(null) }
    val categorias = remember(recintos) { FiltroRecintos.categorias(recintos) }
    var soloFavoritos by rememberSaveable { mutableStateOf(false) }

    // Favoritos del usuario conectado (se guardan en el teléfono)
    val usuarioId = usuario?.id ?: -1
    val favoritos by favoritosVm.favoritos.collectAsState()
    LaunchedEffect(usuarioId) { if (usuarioId != -1) favoritosVm.cargar(usuarioId) }

    val visibles = remember(recintos, categoria, busqueda, soloFavoritos, favoritos) {
        FiltroRecintos.aplicar(recintos, categoria, busqueda)
            .filter { !soloFavoritos || it.id in favoritos }
    }

    // Panel de resumen: próxima reserva aprobada y cantidades por estado
    val flujoReservas = remember(usuarioId) { reservaVm.reservasDe(usuarioId) }
    val misReservas by flujoReservas.collectAsState(initial = emptyList<Reserva>())
    val resumen = remember(misReservas) { ResumenReservas.de(misReservas) }

    // Al volver a esta pantalla se actualiza la lista (por si el administrador cambió algún recinto)
    LaunchedEffect(Unit) {
        recintoVm.refrescarEnSilencio()
        reservaVm.refrescar()
    }

    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = "Recintos",
                acciones = {
                    IconButton(onClick = onSalir) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar sesión")
                    }
                }
            )
        },
        // Perfil y Mis reservas pasaron de la barra superior a la barra inferior
        bottomBar = { BarraInferior(actual = Pestana.RECINTOS, alElegir = alCambiarPestana) }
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

                RecintosUiState.Listo -> {
                    PanelResumen(
                        resumen = resumen,
                        alClick = { alCambiarPestana(Pestana.MIS_RESERVAS) }
                    )
                    OutlinedTextField(
                        value = busqueda,
                        onValueChange = { busqueda = it },
                        label = { Text("Buscar recinto") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (busqueda.isNotEmpty()) {
                                IconButton(onClick = { busqueda = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Borrar búsqueda")
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, top = 8.dp, end = 16.dp)
                    )
                    // Un chip por deporte; se desplazan hacia el lado si no caben
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        item(key = "todos") {
                            FilterChip(
                                selected = categoria == null,
                                onClick = { categoria = null },
                                label = { Text("Todos") }
                            )
                        }
                        item(key = "favoritos") {
                            FilterChip(
                                selected = soloFavoritos,
                                onClick = { soloFavoritos = !soloFavoritos },
                                label = { Text("Favoritos") },
                                leadingIcon = {
                                    Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                            )
                        }
                        items(categorias, key = { it }) { nombre ->
                            FilterChip(
                                selected = categoria == nombre,
                                onClick = { categoria = nombre },
                                label = { Text(nombre) }
                            )
                        }
                    }
                    if (visibles.isEmpty()) {
                        Text(
                            text = if (soloFavoritos && favoritos.isEmpty()) {
                                "Aún no tienes favoritos. Toca la estrella de un recinto para guardarlo."
                            } else {
                                "Ningún recinto coincide con la búsqueda"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(24.dp)
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(visibles, key = { it.id }) { recinto ->
                                TarjetaRecinto(
                                    recinto = recinto,
                                    sinAnimaciones = sinAnimaciones,
                                    esFavorito = recinto.id in favoritos,
                                    alCambiarFavorito = { favoritosVm.alternar(recinto.id) },
                                    alClick = { onDetalle(recinto.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaRecinto(
    recinto: Recinto,
    sinAnimaciones: Boolean,
    esFavorito: Boolean,
    alCambiarFavorito: () -> Unit,
    alClick: () -> Unit
) {
    // Animación: cada tarjeta aparece con un fundido y se expande al cargarse.
    // Si el usuario pidió menos animaciones, parte ya visible y no se anima.
    val visible = remember { MutableTransitionState(sinAnimaciones).apply { targetState = true } }

    AnimatedVisibility(
        visibleState = visible,
        enter = fadeIn() + expandVertically()
    ) {
        // onClickLabel: el lector de pantalla dice "Ver detalle de Estadio" en vez de solo "activar"
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClickLabel = "Ver detalle de ${recinto.nombre}") { alClick() }
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Imagen según el deporte del recinto
                ImagenRecinto(tipo = recinto.tipo, tamano = 56.dp)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp)
                ) {
                    Text(recinto.nombre, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${recinto.tipo} · ${recinto.capacidad} personas",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                // Estrella de favorito: el texto para el lector de pantalla dice qué hará el botón
                IconButton(onClick = alCambiarFavorito) {
                    Icon(
                        imageVector = if (esFavorito) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = if (esFavorito) {
                            "Quitar ${recinto.nombre} de favoritos"
                        } else {
                            "Agregar ${recinto.nombre} a favoritos"
                        },
                        tint = if (esFavorito) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                // La flecha indica que la tarjeta lleva al detalle (el lector de pantalla ya lo dice con onClickLabel)
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// Panel del inicio: muestra la próxima reserva aprobada y cuántas hay pendientes y aprobadas.
// Al tocarlo lleva a "Mis reservas".
@Composable
private fun PanelResumen(resumen: ResumenReservas, alClick: () -> Unit) {
    val proxima = resumen.proxima
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = 12.dp, end = 16.dp)
            .clickable(onClickLabel = "Ver mis reservas") { alClick() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Event, contentDescription = null)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            ) {
                Text("Tu próxima reserva", style = MaterialTheme.typography.labelLarge)
                if (proxima != null) {
                    Text(proxima.recintoNombre, style = MaterialTheme.typography.titleMedium)
                    Text("${proxima.fecha} · ${proxima.bloque}", style = MaterialTheme.typography.bodyMedium)
                } else {
                    Text("No tienes reservas aprobadas próximas", style = MaterialTheme.typography.bodyMedium)
                }
                Text(
                    text = "Pendientes: ${resumen.pendientes} · Aprobadas: ${resumen.aprobadas}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}

// Pantalla principal: lista de recintos deportivos. Desde aquí se navega a las demás pantallas.
package com.example.reservas.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.reservas.model.FiltroRecintos
import com.example.reservas.model.Recinto
import com.example.reservas.model.Reserva
import com.example.reservas.model.ResumenReservas
import com.example.reservas.model.inicialesDe
import com.example.reservas.model.rolActual
import com.example.reservas.navigation.Pestana
import com.example.reservas.ui.components.BarraInferior
import com.example.reservas.ui.components.ImagenRecinto
import com.example.reservas.ui.theme.DegradadoCabecera
import com.example.reservas.ui.theme.Salvia
import com.example.reservas.ui.theme.SobreCabecera
import com.example.reservas.ui.theme.SobreSalvia
import com.example.reservas.viewmodel.AuthViewModel
import com.example.reservas.viewmodel.FavoritosViewModel
import com.example.reservas.viewmodel.ReservaViewModel
import com.example.reservas.viewmodel.RecintoViewModel
import com.example.reservas.viewmodel.RecintosUiState
import java.io.File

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
        // La cabecera propia reemplaza a la barra superior. Perfil y Mis reservas están en la barra inferior
        bottomBar = { BarraInferior(actual = Pestana.RECINTOS, alElegir = alCambiarPestana) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = padding.calculateBottomPadding())
        ) {
            CabeceraInicio(
                nombre = usuario?.nombre ?: "",
                fotoPath = usuario?.fotoPath,
                textoRol = rol?.let { it.etiqueta + (it.maxPersonas?.let { max -> " · hasta $max personas por reserva" } ?: "") },
                resumen = resumen,
                margenSuperior = padding.calculateTopPadding(),
                alVerReservas = { alCambiarPestana(Pestana.MIS_RESERVAS) },
                onSalir = onSalir
            )
            // Accesos que dependen del rol: cada rol ve solo lo que puede hacer
            if (rol != null && (rol.puedeResolverSolicitudes || rol.puedeVerAgenda || rol.puedeGestionarRecintos)) {
                Row(
                    modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 16.dp),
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
                    OutlinedTextField(
                        value = busqueda,
                        onValueChange = { busqueda = it },
                        label = { Text("Buscar recinto") },
                        singleLine = true,
                        shape = CircleShape,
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
                    Text(
                        text = "Recintos · ${visibles.size}",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 16.dp)
                    )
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
                            contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Cuadro redondeado con el color del deporte
                ImagenRecinto(tipo = recinto.tipo, tamano = 60.dp, forma = MaterialTheme.shapes.medium)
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
                        tint = if (esFavorito) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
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

// Cabecera del inicio: franja verde con degradado, saludo, rol y la tarjeta de la próxima reserva.
// Usa los mismos colores en tema claro y oscuro, así la app se reconoce igual en los dos.
@Composable
private fun CabeceraInicio(
    nombre: String,
    fotoPath: String?,
    textoRol: String?,
    resumen: ResumenReservas,
    margenSuperior: Dp,
    alVerReservas: () -> Unit,
    onSalir: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(DegradadoCabecera)
            // margenSuperior: deja libre la barra de estado del teléfono
            .padding(start = 16.dp, top = margenSuperior + 16.dp, end = 16.dp, bottom = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Avatar: la foto de perfil si existe; si no, las iniciales
            if (fotoPath != null) {
                AsyncImage(
                    model = File(fotoPath),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(48.dp).clip(CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier.size(48.dp).clip(CircleShape).background(Salvia),
                    contentAlignment = Alignment.Center
                ) {
                    Text(inicialesDe(nombre), color = SobreSalvia, style = MaterialTheme.typography.titleMedium)
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text("Hola de nuevo", color = SobreCabecera, style = MaterialTheme.typography.bodySmall)
                Text(
                    text = nombre,
                    color = SobreCabecera,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.semantics { heading() }
                )
            }
            IconButton(onClick = onSalir) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar sesión", tint = SobreCabecera)
            }
        }
        // Rol del usuario y su límite, para que sepa qué puede hacer
        if (textoRol != null) {
            Text(
                text = textoRol,
                color = SobreCabecera,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .padding(top = 12.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(SobreCabecera.copy(alpha = 0.14f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
        TarjetaProximaReserva(resumen = resumen, alClick = alVerReservas)
    }
}

// Tarjeta destacada: próxima reserva aprobada (con la fecha en un bloque) y cantidades por estado.
// Al tocarla lleva a "Mis reservas".
@Composable
private fun TarjetaProximaReserva(resumen: ResumenReservas, alClick: () -> Unit) {
    val proxima = resumen.proxima
    val diaYMes = proxima?.let { ResumenReservas.diaYMes(it.fecha) }
    Card(
        colors = CardDefaults.cardColors(containerColor = Salvia, contentColor = SobreSalvia),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp)
            .clickable(onClickLabel = "Ver mis reservas") { alClick() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Bloque de fecha: día grande y mes abreviado
                if (diaYMes != null) {
                    Column(
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.medium)
                            .background(SobreSalvia)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(diaYMes.first, color = Salvia, style = MaterialTheme.typography.titleLarge)
                        Text(diaYMes.second, color = Salvia, style = MaterialTheme.typography.labelSmall)
                    }
                } else {
                    Icon(Icons.Default.Event, contentDescription = null)
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                ) {
                    Text("Tu próxima reserva", style = MaterialTheme.typography.labelMedium)
                    if (proxima != null) {
                        Text(proxima.recintoNombre, style = MaterialTheme.typography.titleMedium)
                        Text(proxima.bloque, style = MaterialTheme.typography.bodyMedium)
                    } else {
                        Text("No tienes reservas aprobadas próximas", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
            }
            Row(
                modifier = Modifier.padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DatoResumen(resumen.pendientes, "Pendientes", Modifier.weight(1f))
                DatoResumen(resumen.aprobadas, "Aprobadas", Modifier.weight(1f))
                DatoResumen(resumen.rechazadas, "Rechazadas", Modifier.weight(1f))
            }
        }
    }
}

// Un número con su etiqueta. mergeDescendants: el lector de pantalla lo lee junto ("1 Aprobadas")
@Composable
private fun DatoResumen(cantidad: Int, etiqueta: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(SobreSalvia.copy(alpha = 0.10f))
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(cantidad.toString(), style = MaterialTheme.typography.titleLarge)
        Text(etiqueta, style = MaterialTheme.typography.labelSmall, maxLines = 1)
    }
}

// RESPONSABLE: Bastián Henríquez
// Detalle de un recinto, con el clima actual (API externa Open-Meteo) y botón para reservar.
package com.example.reservas.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.reservas.R
import com.example.reservas.ui.components.BarraSuperior
import com.example.reservas.ui.components.CargandoOError
import com.example.reservas.ui.components.ImagenRecinto
import com.example.reservas.viewmodel.ClimaUiState
import com.example.reservas.viewmodel.ClimaViewModel
import com.example.reservas.viewmodel.RecintoViewModel

// Coordenadas aproximadas de la Escuela Militar (Las Condes, Santiago). Se pueden ajustar.
private const val LATITUD_ESCUELA = -33.4064
private const val LONGITUD_ESCUELA = -70.5835

@Composable
fun DetalleRecintoScreen(
    recintoId: Int,
    onReservar: () -> Unit,
    onVolver: () -> Unit,
    recintoVm: RecintoViewModel = viewModel(),
    climaVm: ClimaViewModel = viewModel()
) {
    val recintos by recintoVm.recintos.collectAsState()
    val estadoRecintos by recintoVm.estado.collectAsState()
    val recinto = recintos.find { it.id == recintoId }
    val clima by climaVm.estado.collectAsState()

    // Pide el clima una sola vez, al abrir la pantalla
    LaunchedEffect(Unit) {
        climaVm.cargarClima(LATITUD_ESCUELA, LONGITUD_ESCUELA)
    }

    Scaffold(
        topBar = { BarraSuperior(titulo = "Detalle del recinto", alVolver = onVolver) }
    ) { padding ->
        // Mientras no hay recinto: cargando, error con Reintentar, o "ya no existe"
        if (recinto == null) {
            CargandoOError(
                estado = estadoRecintos,
                onReintentar = recintoVm::reintentar,
                modifier = Modifier.padding(padding)
            )
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Imagen de cabecera (ilustración propia) con el ícono del deporte encima
            Box(contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(id = R.drawable.ilustracion_cancha),
                    contentDescription = "Ilustración de una cancha",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                ImagenRecinto(tipo = recinto.tipo, tamano = 64.dp)
            }
            Spacer(Modifier.height(16.dp))
            Text(recinto.nombre, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            Text("Tipo: ${recinto.tipo}", style = MaterialTheme.typography.bodyLarge)
            Text("Capacidad máxima: ${recinto.capacidad} personas", style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(16.dp))
            Text("Bloques horarios disponibles cada día:", style = MaterialTheme.typography.titleSmall)
            Text("08:00 a 18:00, en bloques de 2 horas", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(16.dp))

            // Tarjeta con el clima (viene de la API externa)
            TarjetaClima(
                estado = clima,
                onReintentar = { climaVm.cargarClima(LATITUD_ESCUELA, LONGITUD_ESCUELA) }
            )

            Spacer(Modifier.height(24.dp))
            Button(onClick = onReservar, modifier = Modifier.fillMaxWidth()) {
                Text("Reservar este recinto")
            }
        }
    }
}

// Dibuja uno de los 3 estados: cargando, éxito o error
@Composable
private fun TarjetaClima(estado: ClimaUiState, onReintentar: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Clima actual en la Escuela Militar", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            when (estado) {
                is ClimaUiState.Cargando -> CircularProgressIndicator()
                is ClimaUiState.Exito -> {
                    val c = estado.clima
                    Text(
                        "${c.temperatura ?: "--"} °C · ${descripcionClima(c.codigoClima)}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text("Viento: ${c.vientoKmh ?: "--"} km/h", style = MaterialTheme.typography.bodyMedium)
                }
                is ClimaUiState.Error -> {
                    Text(estado.mensaje, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = onReintentar) { Text("Reintentar") }
                }
            }
        }
    }
}

// Traduce el código numérico del clima (estándar WMO) a un texto
private fun descripcionClima(codigo: Int?): String = when (codigo) {
    null -> "Sin datos"
    0 -> "Despejado"
    1, 2 -> "Parcialmente nublado"
    3 -> "Nublado"
    45, 48 -> "Niebla"
    in 51..57 -> "Llovizna"
    in 61..67 -> "Lluvia"
    in 71..77 -> "Nieve"
    in 80..82 -> "Chubascos"
    in 85..86 -> "Chubascos de nieve"
    in 95..99 -> "Tormenta"
    else -> "Condición desconocida"
}
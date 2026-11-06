// RESPONSABLE: Bastián Henríquez
// Detalle de un recinto, con botón para reservar.
package com.example.reservas.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.reservas.ui.components.BarraSuperior
import com.example.reservas.viewmodel.RecintoViewModel

@Composable
fun DetalleRecintoScreen(
    recintoId: Int,
    onReservar: () -> Unit,
    onVolver: () -> Unit,
    recintoVm: RecintoViewModel = viewModel()
) {
    val recintos by recintoVm.recintos.collectAsState()
    val recinto = recintos.find { it.id == recintoId }

    Scaffold(
        topBar = { BarraSuperior(titulo = "Detalle del recinto", alVolver = onVolver) }
    ) { padding ->
        if (recinto == null) {
            Text("Cargando...", modifier = Modifier.padding(padding).padding(24.dp))
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
        ) {
            Text(recinto.nombre, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            Text("Tipo: ${recinto.tipo}", style = MaterialTheme.typography.bodyLarge)
            Text("Capacidad máxima: ${recinto.capacidad} personas", style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(16.dp))
            Text("Bloques horarios disponibles cada día:", style = MaterialTheme.typography.titleSmall)
            Text("08:00 a 18:00, en bloques de 2 horas", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(24.dp))
            Button(onClick = onReservar, modifier = Modifier.fillMaxWidth()) {
                Text("Reservar este recinto")
            }
        }
    }
}

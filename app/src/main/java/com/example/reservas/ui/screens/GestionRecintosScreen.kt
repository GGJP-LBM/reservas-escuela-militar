// Pantalla "Gestionar recintos" (solo administrador): lista de recintos con opciones para
// agregar (POST), editar (PUT) y eliminar (DELETE) en el microservicio.
package com.example.reservas.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.reservas.model.Recinto
import com.example.reservas.ui.components.BarraSuperior
import com.example.reservas.ui.components.CampoTexto
import com.example.reservas.viewmodel.GestionRecintosViewModel
import com.example.reservas.viewmodel.RecintoFormState
import com.example.reservas.viewmodel.RecintosUiState

@Composable
fun GestionRecintosScreen(
    onVolver: () -> Unit,
    vm: GestionRecintosViewModel = viewModel()
) {
    val recintos by vm.recintos.collectAsState()
    val estado by vm.estado.collectAsState()
    val formulario by vm.formulario.collectAsState()
    val mensaje by vm.mensaje.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Recinto que el usuario quiere eliminar (se pide confirmación antes de borrarlo)
    var porEliminar by remember { mutableStateOf<Recinto?>(null) }

    // Muestra "Recinto creado", "Recinto eliminado" o el error del servidor
    LaunchedEffect(mensaje) {
        mensaje?.let {
            snackbarHostState.showSnackbar(it)
            vm.limpiarMensaje()
        }
    }

    Scaffold(
        topBar = { BarraSuperior(titulo = "Gestionar recintos", alVolver = onVolver) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = vm::nuevo) {
                Icon(Icons.Default.Add, contentDescription = "Agregar recinto")
            }
        }
    ) { padding ->
        when (val e = estado) {
            RecintosUiState.Cargando -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            is RecintosUiState.Error -> Column(
                modifier = Modifier.fillMaxWidth().padding(padding).padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(e.mensaje, color = MaterialTheme.colorScheme.error)
                Button(onClick = vm::cargar, modifier = Modifier.padding(top = 12.dp)) {
                    Text("Reintentar")
                }
            }

            RecintosUiState.Listo -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(recintos, key = { it.id }) { recinto ->
                    FilaRecinto(
                        recinto = recinto,
                        alEditar = { vm.editar(recinto) },
                        alEliminar = { porEliminar = recinto }
                    )
                }
            }
        }
    }

    // Diálogo para crear o editar
    if (formulario.visible) {
        FormularioRecinto(
            formulario = formulario,
            onNombre = vm::onNombreChange,
            onTipo = vm::onTipoChange,
            onCapacidad = vm::onCapacidadChange,
            onGuardar = vm::guardar,
            onCancelar = vm::cerrarFormulario
        )
    }

    // Confirmación antes de eliminar
    porEliminar?.let { recinto ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("Eliminar recinto") },
            text = { Text("¿Seguro que quieres eliminar ${recinto.nombre}?") },
            confirmButton = {
                TextButton(onClick = {
                    vm.eliminar(recinto)
                    porEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { porEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun FilaRecinto(recinto: Recinto, alEditar: () -> Unit, alEliminar: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(recinto.nombre, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${recinto.tipo} · ${recinto.capacidad} personas",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            IconButton(onClick = alEditar) {
                Icon(Icons.Default.Edit, contentDescription = "Editar ${recinto.nombre}")
            }
            IconButton(onClick = alEliminar) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Eliminar ${recinto.nombre}",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun FormularioRecinto(
    formulario: RecintoFormState,
    onNombre: (String) -> Unit,
    onTipo: (String) -> Unit,
    onCapacidad: (String) -> Unit,
    onGuardar: () -> Unit,
    onCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(if (formulario.id == null) "Nuevo recinto" else "Editar recinto") },
        text = {
            Column {
                CampoTexto(
                    valor = formulario.nombre,
                    alCambiar = onNombre,
                    etiqueta = "Nombre",
                    error = formulario.errorNombre,
                    modifier = Modifier.fillMaxWidth()
                )
                CampoTexto(
                    valor = formulario.tipo,
                    alCambiar = onTipo,
                    etiqueta = "Tipo (ej. Fútbol, Básquetbol)",
                    error = formulario.errorTipo,
                    modifier = Modifier.fillMaxWidth()
                )
                CampoTexto(
                    valor = formulario.capacidad,
                    alCambiar = onCapacidad,
                    etiqueta = "Capacidad (personas)",
                    error = formulario.errorCapacidad,
                    modifier = Modifier.fillMaxWidth(),
                    teclado = KeyboardType.Number
                )
                if (formulario.errorGeneral != null) {
                    Text(formulario.errorGeneral, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onGuardar, enabled = !formulario.guardando) {
                Text(if (formulario.id == null) "Crear" else "Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text("Cancelar") }
        }
    )
}

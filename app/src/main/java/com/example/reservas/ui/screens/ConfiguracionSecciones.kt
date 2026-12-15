// Las tres secciones de la configuración: Apariencia, Seguridad y Cuenta.
// El selector de tema y el interruptor de la huella estaban antes en "Mi perfil".
package com.example.reservas.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.reservas.model.ModoTema
import com.example.reservas.model.TamanoTexto
import com.example.reservas.model.rolActual
import com.example.reservas.ui.components.BarraSuperior
import com.example.reservas.util.EstadoHuella
import com.example.reservas.util.buscarActivity
import com.example.reservas.util.estadoHuella
import com.example.reservas.util.pedirHuella
import com.example.reservas.viewmodel.AuthViewModel
import com.example.reservas.viewmodel.TemaViewModel

// ---------- Apariencia ----------
@Composable
fun ConfigAparienciaScreen(temaVm: TemaViewModel, onVolver: () -> Unit) {
    val modoTema by temaVm.modo.collectAsState()
    val tamanoTexto by temaVm.tamano.collectAsState()
    val animacionesReducidas by temaVm.animacionesReducidas.collectAsState()

    Scaffold(
        topBar = { BarraSuperior(titulo = "Apariencia", alVolver = onVolver) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Text("Tema", style = MaterialTheme.typography.titleMedium)
            Text(
                "Se guarda en el teléfono y se aplica al instante en todas las pantallas.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ModoTema.entries.forEach { modo ->
                    FilterChip(
                        selected = modo == modoTema,
                        onClick = { temaVm.elegir(modo) },
                        label = { Text(modo.etiqueta) }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            Text("Tamaño del texto", style = MaterialTheme.typography.titleMedium)
            Text(
                "Agranda la letra en toda la app. Se suma al tamaño de letra del teléfono.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TamanoTexto.entries.forEach { tamano ->
                    FilterChip(
                        selected = tamano == tamanoTexto,
                        onClick = { temaVm.elegirTamano(tamano) },
                        label = { Text(tamano.etiqueta) }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            Text("Movimiento", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Reducir animaciones")
                    Text(
                        "Las pantallas y las tarjetas aparecen sin deslizarse.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = animacionesReducidas,
                    onCheckedChange = { temaVm.cambiarAnimacionesReducidas(it) }
                )
            }
        }
    }
}

// ---------- Seguridad ----------
@Composable
fun ConfigSeguridadScreen(
    authVm: AuthViewModel,
    onCambiarClave: () -> Unit,
    onVolver: () -> Unit
) {
    val contexto = LocalContext.current
    val usuario by authVm.usuarioActual.collectAsState()
    var mensaje by remember { mutableStateOf<String?>(null) }

    // Huella: el interruptor solo se muestra si el teléfono tiene huella configurada
    val correoHuella by authVm.correoHuella.collectAsState()
    val disponibilidadHuella = remember { estadoHuella(contexto) }
    val huellaActiva = usuario != null && correoHuella == usuario?.correo

    Scaffold(
        topBar = { BarraSuperior(titulo = "Seguridad", alVolver = onVolver) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Text("Huella digital", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            if (disponibilidadHuella == EstadoHuella.DISPONIBLE) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Fingerprint, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Entrar con huella", modifier = Modifier.weight(1f))
                    Switch(
                        checked = huellaActiva,
                        onCheckedChange = { quiereActivar ->
                            if (quiereActivar) {
                                // Para activarla, primero hay que demostrar que la huella es tuya
                                val activity = contexto.buscarActivity()
                                if (activity != null) {
                                    pedirHuella(
                                        activity = activity,
                                        titulo = "Activar huella",
                                        subtitulo = "Confirma tu huella para activarla",
                                        alExito = {
                                            authVm.activarHuella()
                                            mensaje = "Huella activada"
                                        },
                                        alError = { mensaje = it }
                                    )
                                }
                            } else {
                                authVm.desactivarHuella()
                                mensaje = "Huella desactivada"
                            }
                        }
                    )
                }
            } else {
                Text(
                    "Para usar huella, configura una en los ajustes del teléfono",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (mensaje != null) {
                Spacer(Modifier.height(8.dp))
                Text(mensaje!!, color = MaterialTheme.colorScheme.primary)
            }

            Spacer(Modifier.height(24.dp))
            Text("Contraseña", style = MaterialTheme.typography.titleMedium)
            Text(
                "Se cambia desde la pantalla de tus datos, con tu contraseña actual.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onCambiarClave) {
                Text("Cambiar contraseña")
            }
        }
    }
}

// ---------- Cuenta ----------
@Composable
fun ConfigCuentaScreen(
    authVm: AuthViewModel,
    onEditar: () -> Unit,
    onSalir: () -> Unit,
    onVolver: () -> Unit
) {
    val usuario by authVm.usuarioActual.collectAsState()
    val rol = usuario?.rolActual()
    // true mientras se muestra el diálogo que confirma cerrar la sesión
    var confirmarSalir by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { BarraSuperior(titulo = "Cuenta", alVolver = onVolver) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Text("Tus datos", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Text(usuario?.nombre ?: "", style = MaterialTheme.typography.bodyLarge)
            Text(
                usuario?.correo ?: "",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onEditar) {
                Text("Editar mis datos")
            }

            // El rol es solo informativo: lo asigna el backend y no se cambia desde la app
            if (rol != null) {
                Spacer(Modifier.height(24.dp))
                Text("Tu rol", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text(rol.etiqueta, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
                Text(
                    rol.descripcion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(32.dp))
            Button(onClick = { confirmarSalir = true }) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Cerrar sesión")
            }
        }
    }

    if (confirmarSalir) {
        AlertDialog(
            onDismissRequest = { confirmarSalir = false },
            title = { Text("Cerrar sesión") },
            text = { Text("Tendrás que ingresar de nuevo para usar la app.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarSalir = false
                    onSalir()
                }) { Text("Cerrar sesión") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarSalir = false }) { Text("Volver") }
            }
        )
    }
}

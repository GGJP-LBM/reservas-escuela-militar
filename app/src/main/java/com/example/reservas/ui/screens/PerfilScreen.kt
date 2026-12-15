// RESPONSABLE: Bastián Henríquez
// Perfil del usuario con foto tomada con la CÁMARA (recurso nativo 1).
// Muestra cómo se pide el permiso en tiempo de ejecución y cómo se guarda la foto.
package com.example.reservas.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.reservas.model.ModoTema
import com.example.reservas.model.rolActual
import com.example.reservas.navigation.Pestana
import com.example.reservas.ui.components.BarraInferior
import com.example.reservas.ui.components.BarraSuperior
import com.example.reservas.util.EstadoHuella
import com.example.reservas.util.buscarActivity
import com.example.reservas.util.estadoHuella
import com.example.reservas.util.pedirHuella
import com.example.reservas.viewmodel.AuthViewModel
import com.example.reservas.viewmodel.TemaViewModel
import java.io.File
import java.io.FileOutputStream

@Composable
fun PerfilScreen(
    authVm: AuthViewModel,
    temaVm: TemaViewModel,
    onEditar: () -> Unit,
    alCambiarPestana: (Pestana) -> Unit
) {
    val contexto = LocalContext.current
    val usuario by authVm.usuarioActual.collectAsState()
    var mensaje by remember { mutableStateOf<String?>(null) }
    // true mientras se muestra el diálogo que confirma quitar la foto
    var confirmarQuitarFoto by remember { mutableStateOf(false) }
    val modoTema by temaVm.modo.collectAsState()

    // Huella: el interruptor solo se muestra si el teléfono tiene huella configurada
    val correoHuella by authVm.correoHuella.collectAsState()
    val disponibilidadHuella = remember { estadoHuella(contexto) }
    val huellaActiva = usuario != null && correoHuella == usuario?.correo

    // 1) Lanzador de la cámara: devuelve la foto como Bitmap
    val camaraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        val u = usuario
        if (bitmap != null && u != null) {
            // Guardamos la foto en el almacenamiento interno de la app
            val archivo = File(contexto.filesDir, "perfil_${u.id}_${System.currentTimeMillis()}.jpg")
            FileOutputStream(archivo).use { salida ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, salida)
            }
            authVm.actualizarFoto(archivo.absolutePath)
            mensaje = "Foto actualizada"
        }
    }

    // 2) Lanzador del permiso de cámara
    val permisoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            camaraLauncher.launch(null)
        } else {
            mensaje = "Sin permiso de cámara no se puede tomar la foto"
        }
    }

    Scaffold(
        topBar = { BarraSuperior(titulo = "Mi perfil") },
        bottomBar = { BarraInferior(actual = Pestana.PERFIL, alElegir = alCambiarPestana) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                // Con el selector de tema el contenido puede no caber en pantallas pequeñas: se permite desplazar
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            val ruta = usuario?.fotoPath
            if (ruta != null) {
                // Foto con borde redondeado (círculo) y recortada para llenar el espacio
                AsyncImage(
                    model = File(ruta),
                    contentDescription = "Foto de perfil",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(140.dp).clip(CircleShape)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = "Sin foto",
                    modifier = Modifier.size(140.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(Modifier.height(16.dp))
            Text(usuario?.nombre ?: "", style = MaterialTheme.typography.titleLarge)
            Text(usuario?.correo ?: "", style = MaterialTheme.typography.bodyMedium)
            Text(
                "Rol: ${usuario?.rolActual()?.etiqueta ?: ""}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(24.dp))

            Button(onClick = {
                val tienePermiso = ContextCompat.checkSelfPermission(
                    contexto, Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED

                if (tienePermiso) camaraLauncher.launch(null)
                else permisoLauncher.launch(Manifest.permission.CAMERA)
            }) {
                Icon(Icons.Default.CameraAlt, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Tomar foto")
            }

            // Solo aparece si hay una foto que quitar
            if (ruta != null) {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { confirmarQuitarFoto = true }) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Quitar foto")
                }
            }

            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onEditar) {
                Text("Editar mis datos")
            }

            // Tema de la app: se guarda en el teléfono y se aplica al instante en todas las pantallas
            Spacer(Modifier.height(20.dp))
            Text(
                "Tema",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.fillMaxWidth()
            )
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

            Spacer(Modifier.height(16.dp))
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
                Spacer(Modifier.height(12.dp))
                Text(mensaje!!, color = MaterialTheme.colorScheme.primary)
            }
        }
    }

    // Se confirma antes de quitar la foto, igual que al cancelar una solicitud
    if (confirmarQuitarFoto) {
        AlertDialog(
            onDismissRequest = { confirmarQuitarFoto = false },
            title = { Text("Quitar foto de perfil") },
            text = { Text("Tu perfil quedará sin foto. Puedes tomar otra cuando quieras.") },
            confirmButton = {
                TextButton(onClick = {
                    // Se borra también el archivo guardado en el teléfono
                    usuario?.fotoPath?.let { File(it).delete() }
                    authVm.quitarFoto()
                    mensaje = "Foto eliminada"
                    confirmarQuitarFoto = false
                }) { Text("Quitar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarQuitarFoto = false }) { Text("Volver") }
            }
        )
    }
}

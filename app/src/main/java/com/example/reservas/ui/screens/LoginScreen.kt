// RESPONSABLE: Luis Romero
// Pantalla de inicio de sesión.
package com.example.reservas.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.reservas.R
import com.example.reservas.ui.components.CampoTexto
import com.example.reservas.ui.theme.DegradadoCabecera
import com.example.reservas.ui.theme.SobreCabecera
import com.example.reservas.util.EstadoHuella
import com.example.reservas.util.buscarActivity
import com.example.reservas.util.estadoHuella
import com.example.reservas.util.pedirHuella
import com.example.reservas.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    authVm: AuthViewModel,
    onRegistro: () -> Unit,
    onRecuperar: () -> Unit,
    onLoginOk: () -> Unit
) {
    val estado by authVm.login.collectAsState()
    val usuario by authVm.usuarioActual.collectAsState()

    // Huella: el botón solo aparece si el teléfono tiene huella configurada Y alguien la activó en su perfil
    val contexto = LocalContext.current
    val correoHuella by authVm.correoHuella.collectAsState()
    val huellaDisponible = remember { estadoHuella(contexto) == EstadoHuella.DISPONIBLE }

    // Muestra el diálogo del sistema para leer la huella (lo usan el botón y el arranque automático)
    fun lanzarHuella() {
        val activity = contexto.buscarActivity() ?: return
        pedirHuella(
            activity = activity,
            titulo = "Iniciar sesión con huella",
            subtitulo = "Cuenta: $correoHuella",
            alExito = authVm::ingresarConHuella,
            alError = authVm::mostrarErrorHuella
        )
    }

    // POR DEFECTO: al abrir el login, si la huella está activada, el diálogo sale solo.
    // rememberSaveable evita que se repita al girar la pantalla; si cancelas, queda el botón para reintentar.
    var yaPidioHuella by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (huellaDisponible && correoHuella != null && usuario == null && !yaPidioHuella) {
            yaPidioHuella = true
            lanzarHuella()
        }
    }

    // Cuando el ViewModel guarda un usuario, navegamos a la pantalla principal
    LaunchedEffect(usuario) {
        if (usuario != null) onLoginOk()
    }

    Scaffold { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            // Franja verde con degradado detrás del logo y del título (llega hasta el borde superior)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(DegradadoCabecera)
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    // Con letra grande o teclado abierto el contenido puede no caber: se permite desplazar
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(40.dp))
                // Logo propio de la app (res/drawable/logo_reservas.xml)
                Image(
                    painter = painterResource(id = R.drawable.logo_reservas),
                    contentDescription = "Logo Reservas Escuela Militar",
                    modifier = Modifier.size(104.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "Reservas\nEscuela Militar",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SobreCabecera,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Reserva canchas y recintos deportivos",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SobreCabecera,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(24.dp))

                // El formulario va dentro de una tarjeta que se monta sobre la franja verde
                ElevatedCard(
                    shape = MaterialTheme.shapes.extraLarge,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Inicia sesión", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(12.dp))

                        CampoTexto(
                            valor = estado.correo,
                            alCambiar = authVm::onCorreoLoginChange,
                            etiqueta = "Correo",
                            error = estado.errorCorreo,
                            modifier = Modifier.fillMaxWidth(),
                            teclado = KeyboardType.Email,
                            icono = Icons.Default.Email
                        )
                        CampoTexto(
                            valor = estado.clave,
                            alCambiar = authVm::onClaveLoginChange,
                            etiqueta = "Clave",
                            error = estado.errorClave,
                            modifier = Modifier.fillMaxWidth(),
                            esClave = true,
                            icono = Icons.Default.Lock
                        )

                        if (estado.errorGeneral != null) {
                            Text(estado.errorGeneral!!, color = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.height(8.dp))
                        }

                        // Mientras el backend responde el botón queda deshabilitado (evita enviar dos veces)
                        Button(
                            onClick = authVm::ingresar,
                            enabled = !estado.cargando,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                        ) {
                            Text(if (estado.cargando) "Ingresando..." else "Ingresar")
                        }
                        if (huellaDisponible && correoHuella != null) {
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { lanzarHuella() },
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                            ) {
                                Icon(Icons.Default.Fingerprint, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Entrar con huella")
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                TextButton(onClick = onRegistro) {
                    Text("¿No tienes cuenta? Regístrate")
                }
                TextButton(onClick = onRecuperar) {
                    Text("¿Olvidaste tu clave?")
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

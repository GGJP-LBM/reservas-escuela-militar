// RESPONSABLE: Luis Romero
// Pantalla de inicio de sesión.
package com.example.reservas.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.reservas.R
import com.example.reservas.ui.components.CampoTexto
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Logo propio de la app (res/drawable/logo_reservas.xml)
            Image(
                painter = painterResource(id = R.drawable.logo_reservas),
                contentDescription = "Logo Reservas Escuela Militar",
                modifier = Modifier.size(112.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "Reservas Escuela Militar",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(4.dp))
            Text("Inicia sesión para reservar recintos", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(24.dp))

            CampoTexto(
                valor = estado.correo,
                alCambiar = authVm::onCorreoLoginChange,
                etiqueta = "Correo",
                error = estado.errorCorreo,
                modifier = Modifier.fillMaxWidth(),
                teclado = KeyboardType.Email
            )
            CampoTexto(
                valor = estado.clave,
                alCambiar = authVm::onClaveLoginChange,
                etiqueta = "Clave",
                error = estado.errorClave,
                modifier = Modifier.fillMaxWidth(),
                esClave = true
            )

            if (estado.errorGeneral != null) {
                Text(estado.errorGeneral!!, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(8.dp))
            }

            // Mientras el backend responde el botón queda deshabilitado (evita enviar dos veces)
            Button(
                onClick = authVm::ingresar,
                enabled = !estado.cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (estado.cargando) "Ingresando..." else "Ingresar")
            }
            if (huellaDisponible && correoHuella != null) {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { lanzarHuella() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Fingerprint, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Entrar con huella")
                }
            }
            TextButton(onClick = onRegistro) {
                Text("¿No tienes cuenta? Regístrate")
            }
            TextButton(onClick = onRecuperar) {
                Text("¿Olvidaste tu clave?")
            }
        }
    }
}

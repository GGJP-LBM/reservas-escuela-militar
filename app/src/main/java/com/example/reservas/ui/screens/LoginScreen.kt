// RESPONSABLE: Luis Romero
// Pantalla de inicio de sesión.
package com.example.reservas.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.reservas.ui.components.CampoTexto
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
            Text("Reservas Escuela Militar", style = MaterialTheme.typography.headlineMedium)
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

            Button(onClick = authVm::ingresar, modifier = Modifier.fillMaxWidth()) {
                Text("Ingresar")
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

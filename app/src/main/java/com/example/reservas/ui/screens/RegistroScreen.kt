// RESPONSABLE: Luis Romero
// Pantalla de creación de usuario (formulario validado).
package com.example.reservas.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.reservas.ui.components.BarraSuperior
import com.example.reservas.ui.components.CampoTexto
import com.example.reservas.viewmodel.AuthViewModel

@Composable
fun RegistroScreen(
    authVm: AuthViewModel,
    onVolver: () -> Unit
) {
    val estado by authVm.registro.collectAsState()
    val contexto = LocalContext.current

    // Al entrar, limpiamos el formulario
    LaunchedEffect(Unit) { authVm.limpiarRegistro() }

    // Si el registro fue exitoso, avisamos y volvemos al login
    LaunchedEffect(estado.registrado) {
        if (estado.registrado) {
            Toast.makeText(contexto, "Usuario creado, ya puedes ingresar", Toast.LENGTH_SHORT).show()
            authVm.limpiarRegistro()
            onVolver()
        }
    }

    Scaffold(
        topBar = { BarraSuperior(titulo = "Crear cuenta", alVolver = onVolver) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
        ) {
            CampoTexto(
                valor = estado.nombre,
                alCambiar = authVm::onNombreChange,
                etiqueta = "Nombre completo",
                error = estado.errorNombre,
                modifier = Modifier.fillMaxWidth()
            )
            CampoTexto(
                valor = estado.correo,
                alCambiar = authVm::onCorreoRegistroChange,
                etiqueta = "Correo",
                error = estado.errorCorreo,
                modifier = Modifier.fillMaxWidth(),
                teclado = KeyboardType.Email
            )
            CampoTexto(
                valor = estado.clave,
                alCambiar = authVm::onClaveRegistroChange,
                etiqueta = "Clave (mínimo 6, con un número)",
                error = estado.errorClave,
                modifier = Modifier.fillMaxWidth(),
                esClave = true
            )
            Button(onClick = authVm::registrar, modifier = Modifier.fillMaxWidth()) {
                Text("Crear cuenta")
            }
        }
    }
}

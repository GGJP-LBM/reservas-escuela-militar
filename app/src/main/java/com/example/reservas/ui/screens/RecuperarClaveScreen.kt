// Pantalla "¿Olvidaste tu clave?". El usuario confirma su correo y su palabra secreta
// (la que eligió al registrarse) y define una clave nueva.
package com.example.reservas.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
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
fun RecuperarClaveScreen(
    authVm: AuthViewModel,
    onVolver: () -> Unit
) {
    val estado by authVm.recuperar.collectAsState()
    val contexto = LocalContext.current

    LaunchedEffect(Unit) { authVm.limpiarRecuperar() }

    // Cuando la clave se cambió bien, avisamos y volvemos al login
    LaunchedEffect(estado.listo) {
        if (estado.listo) {
            Toast.makeText(contexto, "Clave actualizada, ya puedes ingresar", Toast.LENGTH_LONG).show()
            authVm.limpiarRecuperar()
            onVolver()
        }
    }

    Scaffold(
        topBar = { BarraSuperior(titulo = "Recuperar clave", alVolver = onVolver) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                "Ingresa tu correo y la palabra secreta que elegiste al crear tu cuenta.",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(16.dp))

            CampoTexto(
                valor = estado.correo,
                alCambiar = authVm::onCorreoRecuperarChange,
                etiqueta = "Correo",
                error = estado.errorCorreo,
                modifier = Modifier.fillMaxWidth(),
                teclado = KeyboardType.Email
            )
            CampoTexto(
                valor = estado.palabraSecreta,
                alCambiar = authVm::onPalabraRecuperarChange,
                etiqueta = "Palabra secreta",
                error = estado.errorPalabra,
                modifier = Modifier.fillMaxWidth()
            )
            CampoTexto(
                valor = estado.nuevaClave,
                alCambiar = authVm::onNuevaClaveRecuperarChange,
                etiqueta = "Nueva clave",
                error = estado.errorClave,
                modifier = Modifier.fillMaxWidth(),
                esClave = true
            )
            CampoTexto(
                valor = estado.confirmacion,
                alCambiar = authVm::onConfirmacionRecuperarChange,
                etiqueta = "Repite la nueva clave",
                error = estado.errorConfirmacion,
                modifier = Modifier.fillMaxWidth(),
                esClave = true
            )

            if (estado.errorGeneral != null) {
                Text(estado.errorGeneral!!, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(8.dp))
            }

            Button(
                onClick = authVm::recuperarClave,
                enabled = !estado.cargando,   // deshabilitado mientras el backend responde
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cambiar clave")
            }
        }
    }
}

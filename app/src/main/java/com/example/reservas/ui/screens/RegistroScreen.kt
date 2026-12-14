// RESPONSABLE: Luis Romero
// Pantalla de creación de usuario (formulario validado). El usuario elige su rol y una palabra secreta
// que después le sirve para recuperar la clave.
package com.example.reservas.ui.screens

import android.widget.Toast
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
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
import com.example.reservas.model.Rol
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
                .verticalScroll(rememberScrollState())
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
                etiqueta = "Clave (mínimo 6, con letras y números)",
                error = estado.errorClave,
                modifier = Modifier.fillMaxWidth(),
                esClave = true
            )
            CampoTexto(
                valor = estado.palabraSecreta,
                alCambiar = authVm::onPalabraRegistroChange,
                etiqueta = "Palabra secreta (para recuperar tu clave)",
                error = estado.errorPalabra,
                modifier = Modifier.fillMaxWidth()
            )

            // Selección de rol: el administrador no aparece porque no se puede elegir
            Text("Tipo de usuario", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Rol.registrables.forEach { rol ->
                    FilterChip(
                        selected = estado.rol == rol,
                        onClick = { authVm.onRolChange(rol) },
                        label = { Text(rol.etiqueta) }
                    )
                }
            }
            Text(
                estado.rol.descripcion,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (estado.errorGeneral != null) {
                Spacer(Modifier.height(8.dp))
                Text(estado.errorGeneral!!, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = authVm::registrar,
                enabled = !estado.cargando,   // deshabilitado mientras el backend responde
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Crear cuenta")
            }
        }
    }
}

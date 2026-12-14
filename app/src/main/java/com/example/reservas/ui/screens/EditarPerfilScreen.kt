// Pantalla "Editar perfil": cambiar el nombre y, si se quiere, la clave.
// Para cambiar la clave se pide la clave actual.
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
import androidx.compose.ui.unit.dp
import com.example.reservas.ui.components.BarraSuperior
import com.example.reservas.ui.components.CampoTexto
import com.example.reservas.viewmodel.AuthViewModel

@Composable
fun EditarPerfilScreen(
    authVm: AuthViewModel,
    onVolver: () -> Unit
) {
    val estado by authVm.editar.collectAsState()
    val usuario by authVm.usuarioActual.collectAsState()
    val contexto = LocalContext.current

    // Al entrar, el formulario parte con el nombre actual
    LaunchedEffect(Unit) { authVm.cargarEdicion() }

    LaunchedEffect(estado.guardado) {
        if (estado.guardado) {
            Toast.makeText(contexto, "Perfil actualizado", Toast.LENGTH_SHORT).show()
            authVm.cargarEdicion()   // deja el formulario limpio para la próxima vez
            onVolver()
        }
    }

    Scaffold(
        topBar = { BarraSuperior(titulo = "Editar perfil", alVolver = onVolver) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // El correo no se puede cambiar porque identifica la cuenta
            Text("Correo: ${usuario?.correo ?: ""}", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))

            CampoTexto(
                valor = estado.nombre,
                alCambiar = authVm::onNombreEditarChange,
                etiqueta = "Nombre completo",
                error = estado.errorNombre,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Cambiar clave (opcional)", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(4.dp))
            CampoTexto(
                valor = estado.claveActual,
                alCambiar = authVm::onClaveActualChange,
                etiqueta = "Clave actual",
                error = estado.errorClaveActual,
                modifier = Modifier.fillMaxWidth(),
                esClave = true
            )
            CampoTexto(
                valor = estado.nuevaClave,
                alCambiar = authVm::onNuevaClaveEditarChange,
                etiqueta = "Nueva clave",
                error = estado.errorNuevaClave,
                modifier = Modifier.fillMaxWidth(),
                esClave = true
            )

            if (estado.errorGeneral != null) {
                Text(estado.errorGeneral!!, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(8.dp))
            }

            Button(
                onClick = authVm::guardarPerfil,
                enabled = !estado.cargando,   // deshabilitado mientras el backend responde
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar cambios")
            }
        }
    }
}

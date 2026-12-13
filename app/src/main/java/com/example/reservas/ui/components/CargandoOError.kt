// Lo que se muestra mientras no hay recinto para dibujar: cargando, error con botón Reintentar,
// o aviso si el recinto ya no existe (por ejemplo, si el administrador lo eliminó).
package com.example.reservas.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.reservas.viewmodel.RecintosUiState

@Composable
fun CargandoOError(
    estado: RecintosUiState,
    onReintentar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (estado) {
            is RecintosUiState.Error -> {
                Text(estado.mensaje, color = MaterialTheme.colorScheme.error)
                Button(onClick = onReintentar, modifier = Modifier.padding(top = 12.dp)) {
                    Text("Reintentar")
                }
            }
            RecintosUiState.Listo -> Text("Este recinto ya no existe")
            RecintosUiState.Cargando -> CircularProgressIndicator()
        }
    }
}

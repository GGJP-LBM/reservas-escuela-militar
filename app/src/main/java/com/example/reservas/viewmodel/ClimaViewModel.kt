
// ViewModel del clima: pide el clima al repository y expone el estado (cargando, éxito o error) a la pantalla.
package com.example.reservas.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.reservas.data.ClimaRepository
import com.example.reservas.network.ClimaActual
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Los 3 estados posibles de la tarjeta del clima
sealed interface ClimaUiState {
    data object Cargando : ClimaUiState
    data class Exito(val clima: ClimaActual) : ClimaUiState
    data class Error(val mensaje: String) : ClimaUiState
}

class ClimaViewModel(
    // Por defecto usa el repository real. En las pruebas unitarias se le pasa uno falso (mock).
    private val repo: ClimaRepository = ClimaRepository()
) : ViewModel() {

    // _estado se puede modificar solo aquí adentro; la pantalla solo ve "estado" (solo lectura)
    private val _estado = MutableStateFlow<ClimaUiState>(ClimaUiState.Cargando)
    val estado: StateFlow<ClimaUiState> = _estado.asStateFlow()

    fun cargarClima(latitud: Double, longitud: Double) {
        _estado.value = ClimaUiState.Cargando
        viewModelScope.launch {
            repo.obtenerClima(latitud, longitud)
                .onSuccess { _estado.value = ClimaUiState.Exito(it) }
                .onFailure {
                    _estado.value = ClimaUiState.Error("No se pudo cargar el clima. Revisa tu conexión.")
                }
        }
    }
}
// RESPONSABLE: Bastián Henríquez
// ViewModel de recintos: pide la lista al microservicio y expone la lista y el estado (cargando, listo o error).
package com.example.reservas.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.reservas.data.RecintoRemoteRepository
import com.example.reservas.model.Recinto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Los 3 estados posibles de la lista de recintos
sealed interface RecintosUiState {
    data object Cargando : RecintosUiState
    data object Listo : RecintosUiState
    data class Error(val mensaje: String) : RecintosUiState
}

class RecintoViewModel(
    // Por defecto usa el repository real. En las pruebas unitarias se le pasa uno falso (mock).
    private val repo: RecintoRemoteRepository = RecintoRemoteRepository()
) : ViewModel() {

    // Se mantiene el nombre y el tipo de siempre, para no cambiar las otras pantallas
    private val _recintos = MutableStateFlow<List<Recinto>>(emptyList())
    val recintos: StateFlow<List<Recinto>> = _recintos.asStateFlow()

    private val _estado = MutableStateFlow<RecintosUiState>(RecintosUiState.Cargando)
    val estado: StateFlow<RecintosUiState> = _estado.asStateFlow()

    init { cargar() }

    // Lo llama el botón "Reintentar" de la pantalla
    fun reintentar() = cargar()

    // Vuelve a pedir la lista sin mostrar "Cargando" si ya hay recintos en pantalla
    // (se usa al volver a la lista, por ejemplo después de que el administrador edita un recinto)
    fun refrescarEnSilencio() = cargar(mostrarCargando = _recintos.value.isEmpty())

    // GET /api/recintos
    private fun cargar(mostrarCargando: Boolean = true) {
        if (mostrarCargando) _estado.value = RecintosUiState.Cargando
        viewModelScope.launch {
            repo.listar()
                .onSuccess {
                    _recintos.value = it
                    _estado.value = RecintosUiState.Listo
                }
                .onFailure {
                    _estado.value = RecintosUiState.Error(
                        it.message ?: "No se pudieron cargar los recintos"
                    )
                }
        }
    }
}
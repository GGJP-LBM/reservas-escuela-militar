// ViewModel de "Gestionar recintos" (solo administrador): crear, editar y eliminar recintos
// en el microservicio (POST, PUT y DELETE de /api/recintos).
package com.example.reservas.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.reservas.data.RecintoRemoteRepository
import com.example.reservas.model.Recinto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Estado del formulario (diálogo) para crear o editar un recinto
data class RecintoFormState(
    val visible: Boolean = false,
    val id: Int? = null,               // null = recinto nuevo
    val nombre: String = "",
    val tipo: String = "",
    val capacidad: String = "",
    val errorNombre: String? = null,
    val errorTipo: String? = null,
    val errorCapacidad: String? = null,
    val errorGeneral: String? = null,  // errores del servidor, por ejemplo nombre repetido (409)
    val guardando: Boolean = false
)

class GestionRecintosViewModel(
    // Por defecto usa el repository real. En las pruebas unitarias se le pasa uno falso (mock).
    private val repo: RecintoRemoteRepository = RecintoRemoteRepository()
) : ViewModel() {

    private val _recintos = MutableStateFlow<List<Recinto>>(emptyList())
    val recintos: StateFlow<List<Recinto>> = _recintos.asStateFlow()

    private val _estado = MutableStateFlow<RecintosUiState>(RecintosUiState.Cargando)
    val estado: StateFlow<RecintosUiState> = _estado.asStateFlow()

    private val _formulario = MutableStateFlow(RecintoFormState())
    val formulario: StateFlow<RecintoFormState> = _formulario.asStateFlow()

    // Mensaje corto para el Snackbar (null si no hay nada que mostrar)
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    init { cargar() }

    // GET /api/recintos
    fun cargar() {
        if (_recintos.value.isEmpty()) _estado.value = RecintosUiState.Cargando
        viewModelScope.launch {
            repo.listar()
                .onSuccess {
                    _recintos.value = it.sortedBy { r -> r.nombre }
                    _estado.value = RecintosUiState.Listo
                }
                .onFailure {
                    _estado.value = RecintosUiState.Error(it.message ?: "No se pudieron cargar los recintos")
                }
        }
    }

    // ---------- Formulario ----------
    fun nuevo() {
        _formulario.value = RecintoFormState(visible = true)
    }

    fun editar(recinto: Recinto) {
        _formulario.value = RecintoFormState(
            visible = true,
            id = recinto.id,
            nombre = recinto.nombre,
            tipo = recinto.tipo,
            capacidad = recinto.capacidad.toString()
        )
    }

    fun cerrarFormulario() {
        _formulario.value = RecintoFormState()
    }

    fun onNombreChange(valor: String) = _formulario.update { it.copy(nombre = valor, errorNombre = null, errorGeneral = null) }
    fun onTipoChange(valor: String) = _formulario.update { it.copy(tipo = valor, errorTipo = null) }
    fun onCapacidadChange(valor: String) = _formulario.update { it.copy(capacidad = valor, errorCapacidad = null) }

    // POST si es nuevo, PUT si se está editando
    fun guardar() {
        val f = _formulario.value
        val errorNombre = ValidacionesRecinto.validarNombre(f.nombre)
        val errorTipo = ValidacionesRecinto.validarTipo(f.tipo)
        val errorCapacidad = ValidacionesRecinto.validarCapacidad(f.capacidad)

        if (errorNombre != null || errorTipo != null || errorCapacidad != null) {
            _formulario.update {
                it.copy(errorNombre = errorNombre, errorTipo = errorTipo, errorCapacidad = errorCapacidad)
            }
            return
        }

        val recinto = Recinto(
            id = f.id ?: 0,
            nombre = f.nombre.trim(),
            tipo = f.tipo.trim(),
            capacidad = f.capacidad.trim().toInt()
        )
        _formulario.update { it.copy(guardando = true, errorGeneral = null) }

        viewModelScope.launch {
            val resultado = if (f.id == null) repo.crear(recinto) else repo.modificar(recinto)
            resultado
                .onSuccess {
                    _formulario.value = RecintoFormState()
                    _mensaje.value = if (f.id == null) "Recinto creado" else "Recinto actualizado"
                    cargar()
                }
                .onFailure { e ->
                    _formulario.update { it.copy(guardando = false, errorGeneral = e.message) }
                }
        }
    }

    // DELETE /api/recintos/{id}
    fun eliminar(recinto: Recinto) {
        viewModelScope.launch {
            repo.eliminar(recinto.id)
                .onSuccess {
                    _mensaje.value = "Recinto eliminado"
                    cargar()
                }
                .onFailure { e -> _mensaje.value = e.message }
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }
}

// RESPONSABLE: Martín Valdés
// ViewModel de reservas: formulario de nueva reserva (y edición de una pendiente), listado de reservas
// y aprobación/rechazo del administrador. Las reservas se guardan en el microservicio.
// Las validaciones están en ValidacionesReserva (lógica separada de la UI).
package com.example.reservas.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.reservas.data.ReservaRemoteRepository
import com.example.reservas.data.aReserva
import com.example.reservas.model.Recinto
import com.example.reservas.model.Reserva
import com.example.reservas.model.Usuario
import com.example.reservas.model.rolActual
import com.example.reservas.network.ReservaDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Estado del formulario "Nueva reserva" / "Editar reserva"
data class NuevaReservaState(
    val editandoId: Int? = null,          // null = reserva nueva; con valor = se está editando esa reserva
    val cargandoEdicion: Boolean = false,  // true mientras se trae la reserva del servidor
    val fecha: String = "",
    val bloque: String = "",
    val motivo: String = "",
    val personas: String = "",
    val errorFecha: String? = null,
    val errorBloque: String? = null,
    val errorMotivo: String? = null,
    val errorPersonas: String? = null,
    val errorGeneral: String? = null,
    val guardando: Boolean = false,        // true mientras el microservicio procesa el envío
    val guardada: Boolean = false
)

class ReservaViewModel(
    app: Application,
    // Las reservas viven en el microservicio, no en Room.
    // El repository se recibe por constructor para reemplazarlo por un mock en las pruebas unitarias.
    private val remoto: ReservaRemoteRepository
) : AndroidViewModel(app) {

    // Constructor que usa la app real (lo encuentra viewModel() en las pantallas)
    constructor(app: Application) : this(app, ReservaRemoteRepository())

    // Bloques horarios disponibles para reservar
    val bloques = listOf(
        "08:00 - 10:00",
        "10:00 - 12:00",
        "12:00 - 14:00",
        "14:00 - 16:00",
        "16:00 - 18:00"
    )

    private val _estado = MutableStateFlow(NuevaReservaState())
    val estado: StateFlow<NuevaReservaState> = _estado.asStateFlow()

    // Todas las reservas que devuelve el servidor
    private val _todas = MutableStateFlow<List<Reserva>>(emptyList())
    val todas: StateFlow<List<Reserva>> = _todas.asStateFlow()

    // Último error de red/servidor (null si no hay error pendiente de mostrar)
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // true mientras se espera la lista del servidor (las pantallas muestran un indicador de carga)
    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    init { refrescar() }

    // GET /api/reservas. El backend devuelve todas al administrador y al encargado de rama,
    // y solo las propias al alumno y al externo.
    fun refrescar() {
        _cargando.value = true
        viewModelScope.launch {
            remoto.listar()
                .onSuccess { lista ->
                    _todas.value = lista.map { dto -> dto.aReserva() }.sortedByDescending { r -> r.id }
                }
                .onFailure { e -> _error.value = e.message }
            _cargando.value = false
        }
    }

    // "Mis reservas": filtra las del usuario
    fun reservasDe(usuarioId: Int): Flow<List<Reserva>> =
        _todas.map { lista -> lista.filter { r -> r.usuarioId == usuarioId } }

    // La pantalla llama a esta función después de mostrar el error
    fun limpiarError() {
        _error.value = null
    }

    // ---------- Cambios del formulario ----------
    fun onFechaChange(valor: String) = _estado.update { it.copy(fecha = valor, errorFecha = null, errorGeneral = null) }
    fun onBloqueChange(valor: String) = _estado.update { it.copy(bloque = valor, errorBloque = null, errorGeneral = null) }
    fun onMotivoChange(valor: String) = _estado.update { it.copy(motivo = valor, errorMotivo = null) }
    fun onPersonasChange(valor: String) = _estado.update { it.copy(personas = valor, errorPersonas = null) }

    fun limpiar() {
        _estado.value = NuevaReservaState()
    }

    // ---------- Editar una reserva pendiente (GET /api/reservas/{id}) ----------
    fun cargarParaEditar(id: Int) {
        if (_estado.value.editandoId == id) return   // ya está cargada (por ejemplo al girar el teléfono)
        _estado.value = NuevaReservaState(editandoId = id, cargandoEdicion = true)
        viewModelScope.launch {
            remoto.obtener(id.toLong())
                .onSuccess { dto ->
                    _estado.update {
                        it.copy(
                            cargandoEdicion = false,
                            fecha = dto.fecha,
                            bloque = dto.bloque,
                            motivo = dto.motivo,
                            personas = dto.personas.toString()
                        )
                    }
                }
                .onFailure { e -> _estado.update { it.copy(cargandoEdicion = false, errorGeneral = e.message) } }
        }
    }

    // ---------- Guardar (POST si es nueva, PUT si se está editando) ----------
    fun guardar(usuario: Usuario, recinto: Recinto) {
        val actual = _estado.value
        if (actual.guardando) return   // evita enviar dos veces si se toca el botón rápido
        val rol = usuario.rolActual()
        val errorFecha = ValidacionesReserva.validarFecha(actual.fecha)
        val errorBloque = ValidacionesReserva.validarBloque(actual.bloque)
        val errorMotivo = ValidacionesReserva.validarMotivo(actual.motivo)
        val errorPersonas = ValidacionesReserva.validarPersonas(actual.personas, recinto.capacidad, rol)

        if (errorFecha != null || errorBloque != null || errorMotivo != null || errorPersonas != null) {
            _estado.update {
                it.copy(
                    errorFecha = errorFecha,
                    errorBloque = errorBloque,
                    errorMotivo = errorMotivo,
                    errorPersonas = errorPersonas
                )
            }
            return
        }

        // usuarioId, usuarioNombre y rolUsuario se envían por compatibilidad con el contrato JSON,
        // pero el backend los reemplaza por los de la sesión (no confía en lo que mande la app)
        val dto = ReservaDto(
            usuarioId = usuario.id.toLong(),
            recintoId = recinto.id.toLong(),
            recintoNombre = recinto.nombre,
            fecha = actual.fecha,
            bloque = actual.bloque,
            motivo = actual.motivo.trim(),
            personas = actual.personas.trim().toInt(),
            usuarioNombre = usuario.nombre,
            rolUsuario = rol.name
        )
        val editandoId = actual.editandoId
        _estado.update { it.copy(guardando = true, errorGeneral = null) }

        viewModelScope.launch {
            // El choque de horarios y el límite por rol también los valida el microservicio (409 / 400)
            val resultado = if (editandoId == null) remoto.crear(dto)
            else remoto.modificar(editandoId.toLong(), dto)

            resultado
                .onSuccess {
                    _estado.update { s -> s.copy(guardando = false, guardada = true) }
                    refrescar()
                }
                .onFailure { e -> _estado.update { s -> s.copy(guardando = false, errorGeneral = e.message) } }
        }
    }

    // ---------- Administrador (PATCH aprobar / rechazar) ----------
    fun cambiarEstado(id: Int, nuevoEstado: String) {
        viewModelScope.launch {
            val resultado = if (nuevoEstado == "APROBADA") remoto.aprobar(id.toLong())
            else remoto.rechazar(id.toLong())
            resultado.onFailure { e -> _error.value = e.message }
            refrescar()
        }
    }

    // ---------- Cancelar una reserva (DELETE /api/reservas/{id}) ----------
    fun eliminar(id: Int) {
        viewModelScope.launch {
            remoto.eliminar(id.toLong()).onFailure { e -> _error.value = e.message }
            refrescar()
        }
    }
}

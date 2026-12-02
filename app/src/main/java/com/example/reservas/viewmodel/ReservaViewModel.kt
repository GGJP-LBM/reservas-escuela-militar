// RESPONSABLE: Martín Valdés
// ViewModel de reservas: formulario de nueva reserva, validaciones, listado de reservas
// y aprobación/rechazo del administrador. Las reservas se guardan en el microservicio.
package com.example.reservas.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.reservas.data.ReservaRemoteRepository
import com.example.reservas.data.aReserva
import com.example.reservas.model.Recinto
import com.example.reservas.model.Reserva
import com.example.reservas.network.ReservaDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// Estado del formulario "Nueva reserva"
data class NuevaReservaState(
    val fecha: String = "",
    val bloque: String = "",
    val motivo: String = "",
    val personas: String = "",
    val errorFecha: String? = null,
    val errorBloque: String? = null,
    val errorMotivo: String? = null,
    val errorPersonas: String? = null,
    val errorGeneral: String? = null,
    val guardada: Boolean = false
)

class ReservaViewModel(app: Application) : AndroidViewModel(app) {

    // Las reservas ahora viven en el microservicio, ya no en Room
    private val remoto = ReservaRemoteRepository()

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

    init { refrescar() }

    // GET /api/reservas
    fun refrescar() {
        viewModelScope.launch {
            remoto.listar()
                .onSuccess { lista ->
                    _todas.value = lista.map { dto -> dto.aReserva() }.sortedByDescending { r -> r.id }
                }
                .onFailure { e -> _error.value = e.message }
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

    // ---------- Guardar la reserva (POST /api/reservas) ----------
    fun guardar(usuarioId: Int, recinto: Recinto) {
        val actual = _estado.value
        val errorFecha = validarFecha(actual.fecha)
        val errorBloque = if (actual.bloque.isBlank()) "Elige un bloque horario" else null
        val errorMotivo = validarMotivo(actual.motivo)
        val errorPersonas = validarPersonas(actual.personas, recinto.capacidad)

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

        viewModelScope.launch {
            val dto = ReservaDto(
                usuarioId = usuarioId.toLong(),
                recintoId = recinto.id.toLong(),
                recintoNombre = recinto.nombre,
                fecha = actual.fecha,
                bloque = actual.bloque,
                motivo = actual.motivo.trim(),
                personas = actual.personas.toInt()
            )
            // El choque de horarios lo valida el microservicio (responde 409)
            remoto.crear(dto)
                .onSuccess {
                    _estado.update { s -> s.copy(guardada = true) }
                    refrescar()
                }
                .onFailure { e -> _estado.update { s -> s.copy(errorGeneral = e.message) } }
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

    // ---------- Funciones de validación ----------
    private fun validarFecha(fecha: String): String? {
        if (fecha.isBlank()) return "La fecha es obligatoria"
        if (!Regex("^\\d{2}/\\d{2}/\\d{4}$").matches(fecha)) return "Usa el formato dd/mm/aaaa"

        val formato = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        formato.isLenient = false   // no acepta fechas imposibles como 31/02/2026
        val date = try {
            formato.parse(fecha)
        } catch (e: Exception) {
            return "La fecha no existe"
        }

        // Fecha de hoy a las 00:00 para comparar
        val hoy = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time

        return if (date == null || date.before(hoy)) "La fecha no puede ser pasada" else null
    }

    private fun validarMotivo(motivo: String): String? = when {
        motivo.isBlank() -> "El motivo es obligatorio"
        motivo.trim().length < 5 -> "Describe el motivo (mínimo 5 letras)"
        else -> null
    }

    private fun validarPersonas(texto: String, capacidad: Int): String? {
        if (texto.isBlank()) return "Indica la cantidad de personas"
        val cantidad = texto.toIntOrNull() ?: return "Debe ser un número"
        return when {
            cantidad <= 0 -> "Debe ser mayor a 0"
            cantidad > capacidad -> "Máximo $capacidad personas en este recinto"
            else -> null
        }
    }
}
// REPOSITORY REMOTO: único punto de acceso al microservicio reservas-ms.
// Hereda de RepositorioRemoto la traducción de errores de red/HTTP a Result,
// para que el ViewModel no maneje excepciones.
package com.example.reservas.data

import com.example.reservas.model.Reserva
import com.example.reservas.network.ReservaApi
import com.example.reservas.network.ReservaDto
import com.example.reservas.network.RetrofitClient

class ReservaRemoteRepository(
    private val api: ReservaApi = RetrofitClient
        .crear(RetrofitClient.BASE_URL_MS)
        .create(ReservaApi::class.java)
) : RepositorioRemoto() {
    suspend fun listar(): Result<List<ReservaDto>> = llamar { api.listar() }

    // GET /api/reservas/{id} (se usa para cargar una reserva y editarla)
    suspend fun obtener(id: Long): Result<ReservaDto> = llamar { api.obtener(id) }

    suspend fun porUsuario(usuarioId: Long): Result<List<ReservaDto>> =
        llamar { api.porUsuario(usuarioId) }

    suspend fun crear(reserva: ReservaDto): Result<ReservaDto> = llamar { api.crear(reserva) }

    suspend fun modificar(id: Long, reserva: ReservaDto): Result<ReservaDto> =
        llamar { api.modificar(id, reserva) }

    suspend fun eliminar(id: Long): Result<Unit> = llamar { exigirExito(api.eliminar(id)) }

    suspend fun aprobar(id: Long): Result<ReservaDto> = llamar { api.aprobar(id) }

    suspend fun rechazar(id: Long): Result<ReservaDto> = llamar { api.rechazar(id) }
}

// Convierte la reserva del servidor (ids Long) en la que usan las pantallas (ids Int)
fun ReservaDto.aReserva() = Reserva(
    id = (id ?: 0L).toInt(),
    usuarioId = usuarioId.toInt(),
    recintoId = recintoId.toInt(),
    recintoNombre = recintoNombre,
    fecha = fecha,
    bloque = bloque,
    motivo = motivo,
    personas = personas,
    estado = estado ?: "PENDIENTE",
    usuarioNombre = usuarioNombre ?: "",
    rolUsuario = rolUsuario ?: ""
)
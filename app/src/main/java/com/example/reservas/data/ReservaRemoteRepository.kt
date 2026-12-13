// REPOSITORY REMOTO: único punto de acceso al microservicio reservas-ms.
// Convierte los errores de red/HTTP en Result para que el ViewModel no maneje excepciones.
package com.example.reservas.data

import com.example.reservas.model.Reserva
import com.example.reservas.network.ErrorApi
import com.example.reservas.network.ReservaApi
import com.example.reservas.network.ReservaDto
import com.example.reservas.network.RetrofitClient
import com.google.gson.Gson
import java.io.IOException
import retrofit2.HttpException

class ReservaRemoteRepository(
    private val api: ReservaApi = RetrofitClient
        .crear(RetrofitClient.BASE_URL_MS)
        .create(ReservaApi::class.java)
) {
    suspend fun listar(): Result<List<ReservaDto>> = llamar { api.listar() }

    // GET /api/reservas/{id} (se usa para cargar una reserva y editarla)
    suspend fun obtener(id: Long): Result<ReservaDto> = llamar { api.obtener(id) }

    suspend fun porUsuario(usuarioId: Long): Result<List<ReservaDto>> =
        llamar { api.porUsuario(usuarioId) }

    suspend fun crear(reserva: ReservaDto): Result<ReservaDto> = llamar { api.crear(reserva) }

    suspend fun modificar(id: Long, reserva: ReservaDto): Result<ReservaDto> =
        llamar { api.modificar(id, reserva) }

    suspend fun eliminar(id: Long): Result<Unit> = llamar {
        val respuesta = api.eliminar(id)
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
    }

    suspend fun aprobar(id: Long): Result<ReservaDto> = llamar { api.aprobar(id) }

    suspend fun rechazar(id: Long): Result<ReservaDto> = llamar { api.rechazar(id) }

    // Ejecuta la llamada y traduce los errores a un mensaje legible
    private suspend fun <T> llamar(bloque: suspend () -> T): Result<T> =
        try {
            Result.success(bloque())
        } catch (e: HttpException) {
            Result.failure(Exception(mensajeDelServidor(e)))
        } catch (e: IOException) {
            Result.failure(Exception("No se pudo conectar con el servidor"))
        }

    // El backend responde errores como {"status":409,"message":"..."}
    private fun mensajeDelServidor(e: HttpException): String {
        val cuerpo = e.response()?.errorBody()?.string()
        return try {
            Gson().fromJson(cuerpo, ErrorApi::class.java)?.message ?: "Error ${e.code()}"
        } catch (ex: Exception) {
            "Error ${e.code()}"
        }
    }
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
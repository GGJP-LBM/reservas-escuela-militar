package com.example.reservas.data

import com.example.reservas.model.Recinto
import com.example.reservas.network.ErrorApi
import com.example.reservas.network.RecintoApi
import com.example.reservas.network.RecintoDto
import com.example.reservas.network.RetrofitClient
import com.google.gson.Gson
import java.io.IOException
import retrofit2.HttpException

class RecintoRemoteRepository(
    // Por defecto usa la API real. En las pruebas unitarias se le pasa una API falsa (mock).
    private val api: RecintoApi = RetrofitClient
        .crear(RetrofitClient.BASE_URL_MS)
        .create(RecintoApi::class.java)
) {
    // GET /api/recintos
    suspend fun listar(): Result<List<Recinto>> = llamar { api.listar().map { it.aRecinto() } }

    // GET /api/recintos/{id}
    suspend fun obtener(id: Int): Result<Recinto> = llamar { api.obtener(id.toLong()).aRecinto() }

    // POST /api/recintos
    suspend fun crear(recinto: Recinto): Result<Recinto> =
        llamar { api.crear(recinto.aDto()).aRecinto() }

    // PUT /api/recintos/{id}
    suspend fun modificar(recinto: Recinto): Result<Recinto> =
        llamar { api.modificar(recinto.id.toLong(), recinto.aDto()).aRecinto() }

    // DELETE /api/recintos/{id} (responde 204 sin cuerpo)
    suspend fun eliminar(id: Int): Result<Unit> = llamar {
        val respuesta = api.eliminar(id.toLong())
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
    }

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

// Convierte el recinto del servidor (id Long) en el que usan las pantallas (id Int)
fun RecintoDto.aRecinto() = Recinto(
    id = (id ?: 0L).toInt(),
    nombre = nombre,
    tipo = tipo,
    capacidad = capacidad
)

// Convierte el recinto de la app en el que se envía al servidor (id 0 = recinto nuevo)
private fun Recinto.aDto() = RecintoDto(
    id = if (id == 0) null else id.toLong(),
    nombre = nombre,
    tipo = tipo,
    capacidad = capacidad
)
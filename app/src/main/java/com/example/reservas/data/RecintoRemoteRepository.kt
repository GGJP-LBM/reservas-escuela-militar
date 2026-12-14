// REPOSITORY REMOTO de recintos. Hereda de RepositorioRemoto la traducción de errores a Result.
package com.example.reservas.data

import com.example.reservas.model.Recinto
import com.example.reservas.network.RecintoApi
import com.example.reservas.network.RecintoDto
import com.example.reservas.network.RetrofitClient

class RecintoRemoteRepository(
    // Por defecto usa la API real. En las pruebas unitarias se le pasa una API falsa (mock).
    private val api: RecintoApi = RetrofitClient
        .crear(RetrofitClient.BASE_URL_MS)
        .create(RecintoApi::class.java)
) : RepositorioRemoto() {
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
    suspend fun eliminar(id: Int): Result<Unit> = llamar { exigirExito(api.eliminar(id.toLong())) }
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
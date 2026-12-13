// PRUEBAS UNITARIAS de ReservaRemoteRepository. El microservicio se reemplaza por un mock (MockK).
package com.example.reservas.data

import com.example.reservas.network.ReservaApi
import com.example.reservas.network.ReservaDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class ReservaRemoteRepositoryTest {

    private val api = mockk<ReservaApi>()
    private val repo = ReservaRemoteRepository(api)

    private val dto = ReservaDto(
        id = 1, usuarioId = 1, recintoId = 1, recintoNombre = "Gimnasio",
        fecha = "15/12/2026", bloque = "08:00 - 10:00", motivo = "Taller",
        personas = 20, estado = "PENDIENTE"
    )

    private fun cuerpoError(json: String) = json.toResponseBody("application/json".toMediaType())

    @Test
    fun `crear devuelve exito cuando el servidor responde bien`() = runTest {
        coEvery { api.crear(any()) } returns dto

        val resultado = repo.crear(dto)

        assertTrue(resultado.isSuccess)
        assertEquals(dto, resultado.getOrNull())
    }

    @Test
    fun `crear devuelve el mensaje del servidor cuando hay choque 409`() = runTest {
        val json = """{"status":409,"message":"Ese recinto ya está reservado en esa fecha y bloque"}"""
        coEvery { api.crear(any()) } throws HttpException(Response.error<ReservaDto>(409, cuerpoError(json)))

        val resultado = repo.crear(dto)

        assertTrue(resultado.isFailure)
        assertEquals("Ese recinto ya está reservado en esa fecha y bloque", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun `listar devuelve mensaje amigable cuando no hay conexion`() = runTest {
        coEvery { api.listar() } throws IOException("sin red")

        val resultado = repo.listar()

        assertTrue(resultado.isFailure)
        assertEquals("No se pudo conectar con el servidor", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun `eliminar falla cuando el servidor responde 404`() = runTest {
        val json = """{"status":404,"message":"Reserva 5 no encontrada"}"""
        coEvery { api.eliminar(5) } returns Response.error<Unit>(404, cuerpoError(json))

        val resultado = repo.eliminar(5)

        assertTrue(resultado.isFailure)
        assertEquals("Reserva 5 no encontrada", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun `obtener devuelve la reserva para editarla`() = runTest {
        coEvery { api.obtener(1) } returns dto

        val resultado = repo.obtener(1)

        assertEquals(dto, resultado.getOrNull())
        coVerify(exactly = 1) { api.obtener(1) }
    }

    @Test
    fun `aprobar llama al endpoint con el id recibido`() = runTest {
        coEvery { api.aprobar(any()) } returns dto.copy(estado = "APROBADA")

        val resultado = repo.aprobar(1)

        assertEquals("APROBADA", resultado.getOrNull()?.estado)
        coVerify(exactly = 1) { api.aprobar(1) }
    }
}
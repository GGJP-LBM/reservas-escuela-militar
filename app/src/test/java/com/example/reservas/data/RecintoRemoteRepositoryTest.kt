package com.example.reservas.data

import com.example.reservas.model.Recinto
import com.example.reservas.network.RecintoApi
import com.example.reservas.network.RecintoDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class RecintoRemoteRepositoryTest {

    // API falsa: responde lo que indiquemos en cada test
    private val api = mockk<RecintoApi>()
    private val repo = RecintoRemoteRepository(api)

    private fun cuerpo(json: String): ResponseBody = json.toResponseBody("application/json".toMediaType())

    private fun errorHttp(codigo: Int, json: String) =
        HttpException(Response.error<Any>(codigo, cuerpo(json)))

    @Test
    fun `listar convierte los recintos del servidor en recintos de la app`() = runTest {
        coEvery { api.listar() } returns listOf(
            RecintoDto(1L, "Estadio", "Fútbol y atletismo", 200),
            RecintoDto(2L, "Cancha de Rugby N.° 2", "Rugby", 60)
        )

        val resultado = repo.listar()

        assertTrue(resultado.isSuccess)
        val lista = resultado.getOrNull()!!
        assertEquals(2, lista.size)
        assertEquals(Recinto(1, "Estadio", "Fútbol y atletismo", 200), lista[0])
        assertEquals(2, lista[1].id)
    }

    @Test
    fun `listar devuelve mensaje amigable cuando no hay conexion`() = runTest {
        coEvery { api.listar() } throws IOException("sin red")

        val resultado = repo.listar()

        assertTrue(resultado.isFailure)
        assertEquals("No se pudo conectar con el servidor", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun `listar usa el codigo HTTP cuando el cuerpo del error no es JSON`() = runTest {
        coEvery { api.listar() } throws errorHttp(500, "no es json")

        val resultado = repo.listar()

        assertTrue(resultado.isFailure)
        assertEquals("Error 500", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun `crear envia el recinto sin id y devuelve el creado`() = runTest {
        coEvery { api.crear(any()) } returns RecintoDto(10L, "Piscina", "Natación", 30)

        val resultado = repo.crear(Recinto(nombre = "Piscina", tipo = "Natación", capacidad = 30))

        assertEquals(10, resultado.getOrNull()?.id)
        coVerify(exactly = 1) { api.crear(RecintoDto(null, "Piscina", "Natación", 30)) }
    }

    @Test
    fun `crear con nombre repetido devuelve el mensaje del servidor`() = runTest {
        coEvery { api.crear(any()) } throws
                errorHttp(409, """{"status":409,"message":"Ya existe un recinto con ese nombre"}""")

        val resultado = repo.crear(Recinto(nombre = "Estadio", tipo = "Fútbol", capacidad = 10))

        assertTrue(resultado.isFailure)
        assertEquals("Ya existe un recinto con ese nombre", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun `eliminar exitoso devuelve exito`() = runTest {
        coEvery { api.eliminar(5L) } returns Response.success(Unit)

        assertTrue(repo.eliminar(5).isSuccess)
    }

    @Test
    fun `eliminar recinto inexistente devuelve el mensaje 404 del servidor`() = runTest {
        coEvery { api.eliminar(5L) } returns Response.error<Unit>(
            404, cuerpo("""{"status":404,"message":"Recinto 5 no encontrado"}""")
        )

        val resultado = repo.eliminar(5)

        assertTrue(resultado.isFailure)
        assertEquals("Recinto 5 no encontrado", resultado.exceptionOrNull()?.message)
    }
}
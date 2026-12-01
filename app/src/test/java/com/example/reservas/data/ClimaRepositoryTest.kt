
// PRUEBAS UNITARIAS de ClimaRepository. La API real se reemplaza por un mock (MockK), sin internet.
package com.example.reservas.data

import com.example.reservas.network.ClimaActual
import com.example.reservas.network.ClimaApi
import com.example.reservas.network.ClimaResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClimaRepositoryTest {

    // API falsa: no hace peticiones reales, responde lo que le indiquemos en cada test
    private val api = mockk<ClimaApi>()
    private val repo = ClimaRepository(api)

    @Test
    fun `obtenerClima devuelve exito cuando la API trae el clima actual`() = runTest {
        val actual = ClimaActual(time = "2026-11-30T20:00", temperatura = 18.2, vientoKmh = 5.0, codigoClima = 1)
        coEvery { api.obtenerClima(any(), any(), any()) } returns ClimaResponse(-33.4, -70.5, actual)

        val resultado = repo.obtenerClima(-33.4, -70.5)

        assertTrue(resultado.isSuccess)
        assertEquals(actual, resultado.getOrNull())
    }

    @Test
    fun `obtenerClima devuelve fallo cuando la API no trae el bloque current`() = runTest {
        coEvery { api.obtenerClima(any(), any(), any()) } returns ClimaResponse(-33.4, -70.5, null)

        val resultado = repo.obtenerClima(-33.4, -70.5)

        assertTrue(resultado.isFailure)
        assertEquals("La API no devolvió el clima actual", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun `obtenerClima devuelve fallo cuando no hay conexion`() = runTest {
        coEvery { api.obtenerClima(any(), any(), any()) } throws IOException("sin internet")

        val resultado = repo.obtenerClima(-33.4, -70.5)

        assertTrue(resultado.isFailure)
        assertTrue(resultado.exceptionOrNull() is IOException)
    }

    @Test
    fun `obtenerClima envia a la API la latitud y longitud recibidas`() = runTest {
        val actual = ClimaActual("2026-11-30T20:00", 18.2, 5.0, 0)
        coEvery { api.obtenerClima(any(), any(), any()) } returns ClimaResponse(-33.4, -70.5, actual)

        repo.obtenerClima(-33.4, -70.5)

        coVerify(exactly = 1) { api.obtenerClima(-33.4, -70.5, any()) }
    }
}
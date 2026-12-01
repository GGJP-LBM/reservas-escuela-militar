// RESPONSABLE: Bastián Henríquez
// PRUEBAS UNITARIAS de ClimaViewModel. El repository se reemplaza por un mock (MockK).
package com.example.reservas.viewmodel

import com.example.reservas.data.ClimaRepository
import com.example.reservas.network.ClimaActual
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ClimaViewModelTest {

    private val repo = mockk<ClimaRepository>()

    // viewModelScope usa el hilo principal de Android, que no existe en un test.
    // Se reemplaza por un dispatcher de pruebas que ejecuta todo de inmediato.
    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `el estado inicial es Cargando`() {
        val vm = ClimaViewModel(repo)

        assertEquals(ClimaUiState.Cargando, vm.estado.value)
    }

    @Test
    fun `cargarClima pasa a Exito cuando el repository entrega el clima`() {
        val actual = ClimaActual("2026-11-30T20:00", 18.2, 5.0, 1)
        coEvery { repo.obtenerClima(any(), any()) } returns Result.success(actual)
        val vm = ClimaViewModel(repo)

        vm.cargarClima(-33.4, -70.5)

        assertEquals(ClimaUiState.Exito(actual), vm.estado.value)
    }

    @Test
    fun `cargarClima pasa a Error cuando el repository falla`() {
        coEvery { repo.obtenerClima(any(), any()) } returns Result.failure(Exception("sin internet"))
        val vm = ClimaViewModel(repo)

        vm.cargarClima(-33.4, -70.5)

        val estado = vm.estado.value
        assertTrue(estado is ClimaUiState.Error)
        assertEquals("No se pudo cargar el clima. Revisa tu conexión.", (estado as ClimaUiState.Error).mensaje)
    }
}
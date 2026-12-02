// PRUEBAS UNITARIAS de RecintoViewModel. El repository remoto se reemplaza por un mock (MockK).
package com.example.reservas.viewmodel

import com.example.reservas.data.RecintoRemoteRepository
import com.example.reservas.model.Recinto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecintoViewModelTest {

    private val repo = mockk<RecintoRemoteRepository>()

    // Este dispatcher NO ejecuta las corrutinas hasta que se lo pedimos (advanceUntilIdle).
    // Así podemos ver el estado "Cargando" antes de que llegue la respuesta.
    private val dispatcher = StandardTestDispatcher()

    private val lista = listOf(
        Recinto(1, "Estadio", "Fútbol y atletismo", 200),
        Recinto(2, "Tatami", "Combate", 20)
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `mientras espera al servidor el estado es Cargando y no hay recintos`() {
        coEvery { repo.listar() } returns Result.success(lista)

        val vm = RecintoViewModel(repo)

        assertEquals(RecintosUiState.Cargando, vm.estado.value)
        assertTrue(vm.recintos.value.isEmpty())
    }

    @Test
    fun `cuando el servidor responde expone los recintos y el estado Listo`() {
        coEvery { repo.listar() } returns Result.success(lista)

        val vm = RecintoViewModel(repo)
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(lista, vm.recintos.value)
        assertEquals(RecintosUiState.Listo, vm.estado.value)
    }

    @Test
    fun `cuando falla pasa a Error con el mensaje del repository`() {
        coEvery { repo.listar() } returns Result.failure(Exception("No se pudo conectar con el servidor"))

        val vm = RecintoViewModel(repo)
        dispatcher.scheduler.advanceUntilIdle()

        val estado = vm.estado.value
        assertTrue(estado is RecintosUiState.Error)
        assertEquals("No se pudo conectar con el servidor", (estado as RecintosUiState.Error).mensaje)
        assertTrue(vm.recintos.value.isEmpty())
    }

    @Test
    fun `reintentar recupera la lista despues de un error`() {
        coEvery { repo.listar() } returns Result.failure(Exception("No se pudo conectar con el servidor"))
        val vm = RecintoViewModel(repo)
        dispatcher.scheduler.advanceUntilIdle()
        assertTrue(vm.estado.value is RecintosUiState.Error)

        // El servidor "vuelve": ahora responde bien
        coEvery { repo.listar() } returns Result.success(lista)
        vm.reintentar()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(RecintosUiState.Listo, vm.estado.value)
        assertEquals(lista, vm.recintos.value)
        coVerify(exactly = 2) { repo.listar() }
    }
}
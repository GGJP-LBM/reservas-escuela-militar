// PRUEBAS UNITARIAS de GestionRecintosViewModel (crear, editar y eliminar recintos).
// El repository remoto se reemplaza por un mock (MockK), así no se necesita el microservicio.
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GestionRecintosViewModelTest {

    private val repo = mockk<RecintoRemoteRepository>()
    private val dispatcher = StandardTestDispatcher()

    private val tatami = Recinto(9, "Tatami", "Combate", 20)

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        coEvery { repo.listar() } returns Result.success(listOf(tatami))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // Crea el ViewModel y deja que termine la carga inicial
    private fun crearVm(): GestionRecintosViewModel {
        val vm = GestionRecintosViewModel(repo)
        dispatcher.scheduler.advanceUntilIdle()
        return vm
    }

    @Test
    fun `al iniciar carga la lista de recintos`() {
        val vm = crearVm()

        assertEquals(listOf(tatami), vm.recintos.value)
        assertEquals(RecintosUiState.Listo, vm.estado.value)
    }

    @Test
    fun `guardar con datos invalidos muestra errores y no llama al servidor`() {
        val vm = crearVm()
        vm.nuevo()
        vm.onNombreChange("")
        vm.onCapacidadChange("cero")

        vm.guardar()
        dispatcher.scheduler.advanceUntilIdle()

        val f = vm.formulario.value
        assertEquals("El nombre es obligatorio", f.errorNombre)
        assertEquals("El tipo es obligatorio", f.errorTipo)
        assertEquals("Debe ser un número", f.errorCapacidad)
        coVerify(exactly = 0) { repo.crear(any()) }
    }

    @Test
    fun `crear un recinto valido llama al POST y cierra el formulario`() {
        coEvery { repo.crear(any()) } returns Result.success(Recinto(10, "Piscina", "Natación", 30))
        val vm = crearVm()
        vm.nuevo()
        vm.onNombreChange("Piscina")
        vm.onTipoChange("Natación")
        vm.onCapacidadChange("30")

        vm.guardar()
        dispatcher.scheduler.advanceUntilIdle()

        coVerify(exactly = 1) { repo.crear(Recinto(0, "Piscina", "Natación", 30)) }
        assertFalse(vm.formulario.value.visible)
        assertEquals("Recinto creado", vm.mensaje.value)
    }

    @Test
    fun `editar un recinto llama al PUT con su id`() {
        coEvery { repo.modificar(any()) } returns Result.success(tatami.copy(capacidad = 25))
        val vm = crearVm()
        vm.editar(tatami)
        vm.onCapacidadChange("25")

        vm.guardar()
        dispatcher.scheduler.advanceUntilIdle()

        coVerify(exactly = 1) { repo.modificar(Recinto(9, "Tatami", "Combate", 25)) }
        assertEquals("Recinto actualizado", vm.mensaje.value)
    }

    @Test
    fun `si el servidor rechaza el nombre el error se muestra en el formulario`() {
        coEvery { repo.crear(any()) } returns Result.failure(Exception("Ya existe un recinto con ese nombre"))
        val vm = crearVm()
        vm.nuevo()
        vm.onNombreChange("Tatami")
        vm.onTipoChange("Combate")
        vm.onCapacidadChange("20")

        vm.guardar()
        dispatcher.scheduler.advanceUntilIdle()

        val f = vm.formulario.value
        assertTrue(f.visible)
        assertFalse(f.guardando)
        assertEquals("Ya existe un recinto con ese nombre", f.errorGeneral)
    }

    @Test
    fun `eliminar llama al DELETE y recarga la lista`() {
        coEvery { repo.eliminar(9) } returns Result.success(Unit)
        val vm = crearVm()

        vm.eliminar(tatami)
        dispatcher.scheduler.advanceUntilIdle()

        coVerify(exactly = 1) { repo.eliminar(9) }
        coVerify(exactly = 2) { repo.listar() }   // carga inicial + recarga después de eliminar
        assertEquals("Recinto eliminado", vm.mensaje.value)
        vm.limpiarMensaje()
        assertNull(vm.mensaje.value)
    }
}

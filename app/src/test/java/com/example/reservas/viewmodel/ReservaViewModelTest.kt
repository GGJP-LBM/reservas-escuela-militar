// RESPONSABLE: Bastián Henríquez
// PRUEBAS UNITARIAS de ReservaViewModel. El repository remoto se reemplaza por un mock (MockK).
package com.example.reservas.viewmodel

import android.app.Application
import com.example.reservas.data.ErrorServidor
import com.example.reservas.data.ReservaRemoteRepository
import com.example.reservas.model.Recinto
import com.example.reservas.model.Usuario
import com.example.reservas.network.ReservaDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ReservaViewModelTest {

    private val app = mockk<Application>(relaxed = true)
    private val repo = mockk<ReservaRemoteRepository>()

    // No ejecuta las corrutinas hasta que se lo pedimos: así se puede ver el estado "cargando"
    private val dispatcher = StandardTestDispatcher()

    private val alumno = Usuario(id = 3, nombre = "Alumno de Prueba", correo = "alumno@em.cl", rol = "ALUMNO")
    private val gimnasio = Recinto(id = 4, nombre = "Gimnasio de Básquetbol", tipo = "Básquetbol", capacidad = 50)

    // Una fecha futura calculada, para que la prueba no dependa del día en que se ejecuta
    private val fechaFutura: String = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(
        Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 10) }.time
    )

    private fun dto(id: Long, usuarioId: Long = 3, estado: String = "PENDIENTE") = ReservaDto(
        id = id, usuarioId = usuarioId, recintoId = 4, recintoNombre = "Gimnasio de Básquetbol",
        fecha = fechaFutura, bloque = "08:00 - 10:00", motivo = "Entrenamiento", personas = 12,
        estado = estado, usuarioNombre = "Alumno de Prueba", rolUsuario = "ALUMNO"
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        coEvery { repo.listar() } returns Result.success(emptyList())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun esperar() = dispatcher.scheduler.advanceUntilIdle()

    // Crea el ViewModel y espera la primera carga
    private fun crearVm(): ReservaViewModel {
        val vm = ReservaViewModel(app, repo)
        esperar()
        return vm
    }

    private fun llenarFormulario(vm: ReservaViewModel, personas: String = "12") {
        vm.onFechaChange(fechaFutura)
        vm.onBloqueChange("08:00 - 10:00")
        vm.onMotivoChange("  Entrenamiento de la rama ")
        vm.onPersonasChange(personas)
    }

    // ---------- Listado ----------
    @Test
    fun `al crearse pide las reservas y marca cargando mientras espera`() {
        coEvery { repo.listar() } returns Result.success(listOf(dto(1), dto(2)))

        val vm = ReservaViewModel(app, repo)
        assertTrue(vm.cargando.value)
        assertTrue(vm.todas.value.isEmpty())

        esperar()
        assertFalse(vm.cargando.value)
        assertEquals(2, vm.todas.value.size)
    }

    @Test
    fun `las reservas quedan ordenadas de la mas nueva a la mas antigua`() {
        coEvery { repo.listar() } returns Result.success(listOf(dto(1), dto(5), dto(3)))

        val vm = crearVm()

        assertEquals(listOf(5, 3, 1), vm.todas.value.map { it.id })
    }

    @Test
    fun `si el servidor falla expone el error y deja de cargar`() {
        coEvery { repo.listar() } returns Result.failure(Exception("No se pudo conectar con el servidor"))

        val vm = crearVm()

        assertEquals("No se pudo conectar con el servidor", vm.error.value)
        assertFalse(vm.cargando.value)

        vm.limpiarError()
        assertNull(vm.error.value)
    }

    @Test
    fun `reservasDe entrega solo las reservas de ese usuario`() = runTest(dispatcher) {
        coEvery { repo.listar() } returns Result.success(listOf(dto(1, usuarioId = 3), dto(2, usuarioId = 8)))
        val vm = ReservaViewModel(app, repo)
        esperar()

        val mias = vm.reservasDe(3).first()

        assertEquals(listOf(1), mias.map { it.id })
    }

    // ---------- Formulario ----------
    @Test
    fun `los bloques horarios son los cinco que acepta el microservicio`() {
        val vm = crearVm()

        assertEquals(5, vm.bloques.size)
        assertEquals("08:00 - 10:00", vm.bloques.first())
        assertEquals("16:00 - 18:00", vm.bloques.last())
    }

    @Test
    fun `guardar con el formulario vacio muestra un error por campo y no llama al servidor`() {
        val vm = crearVm()

        vm.guardar(alumno, gimnasio)
        esperar()

        val estado = vm.estado.value
        assertNotNull(estado.errorFecha)
        assertNotNull(estado.errorBloque)
        assertNotNull(estado.errorMotivo)
        assertNotNull(estado.errorPersonas)
        coVerify(exactly = 0) { repo.crear(any()) }
    }

    @Test
    fun `escribir en un campo borra su error`() {
        val vm = crearVm()
        vm.guardar(alumno, gimnasio)

        llenarFormulario(vm)

        val estado = vm.estado.value
        assertNull(estado.errorFecha)
        assertNull(estado.errorBloque)
        assertNull(estado.errorMotivo)
        assertNull(estado.errorPersonas)
    }

    @Test
    fun `guardar respeta el limite de personas del rol`() {
        val vm = crearVm()
        llenarFormulario(vm, personas = "21")   // el alumno puede llevar máximo 20

        vm.guardar(alumno, gimnasio)
        esperar()

        assertEquals("Como Alumno puedes reservar para máximo 20 personas", vm.estado.value.errorPersonas)
        coVerify(exactly = 0) { repo.crear(any()) }
    }

    @Test
    fun `guardar una reserva nueva hace POST con los datos del formulario`() {
        val enviada = slot<ReservaDto>()
        coEvery { repo.crear(capture(enviada)) } returns Result.success(dto(10))
        val vm = crearVm()
        llenarFormulario(vm)

        vm.guardar(alumno, gimnasio)
        assertTrue(vm.estado.value.guardando)
        esperar()

        assertTrue(vm.estado.value.guardada)
        assertFalse(vm.estado.value.guardando)
        assertEquals(4L, enviada.captured.recintoId)
        assertEquals("Gimnasio de Básquetbol", enviada.captured.recintoNombre)
        assertEquals("Entrenamiento de la rama", enviada.captured.motivo)
        assertEquals(12, enviada.captured.personas)
        assertEquals("ALUMNO", enviada.captured.rolUsuario)
        // Después de guardar se vuelve a pedir la lista (una vez al crear el ViewModel y otra ahora)
        coVerify(exactly = 2) { repo.listar() }
    }

    @Test
    fun `tocar guardar dos veces seguidas envia una sola solicitud`() {
        coEvery { repo.crear(any()) } returns Result.success(dto(10))
        val vm = crearVm()
        llenarFormulario(vm)

        vm.guardar(alumno, gimnasio)
        vm.guardar(alumno, gimnasio)
        esperar()

        coVerify(exactly = 1) { repo.crear(any()) }
    }

    @Test
    fun `guardar muestra el choque de horario que responde el microservicio`() {
        coEvery { repo.crear(any()) } returns
                Result.failure(ErrorServidor(409, "Ese recinto ya está reservado en esa fecha y bloque"))
        val vm = crearVm()
        llenarFormulario(vm)

        vm.guardar(alumno, gimnasio)
        esperar()

        assertEquals("Ese recinto ya está reservado en esa fecha y bloque", vm.estado.value.errorGeneral)
        assertFalse(vm.estado.value.guardada)
        assertFalse(vm.estado.value.guardando)
    }

    @Test
    fun `limpiar deja el formulario vacio`() {
        val vm = crearVm()
        llenarFormulario(vm)

        vm.limpiar()

        assertEquals(NuevaReservaState(), vm.estado.value)
    }

    // ---------- Editar ----------
    @Test
    fun `cargarParaEditar trae la reserva y llena el formulario`() {
        coEvery { repo.obtener(7) } returns Result.success(dto(7))
        val vm = crearVm()

        vm.cargarParaEditar(7)
        assertTrue(vm.estado.value.cargandoEdicion)
        esperar()

        val estado = vm.estado.value
        assertFalse(estado.cargandoEdicion)
        assertEquals(7, estado.editandoId)
        assertEquals(fechaFutura, estado.fecha)
        assertEquals("08:00 - 10:00", estado.bloque)
        assertEquals("12", estado.personas)
    }

    @Test
    fun `cargarParaEditar no vuelve a pedir la reserva que ya esta cargada`() {
        coEvery { repo.obtener(7) } returns Result.success(dto(7))
        val vm = crearVm()

        vm.cargarParaEditar(7)
        esperar()
        vm.cargarParaEditar(7)
        esperar()

        coVerify(exactly = 1) { repo.obtener(7) }
    }

    @Test
    fun `cargarParaEditar muestra el error si la reserva no existe`() {
        coEvery { repo.obtener(99) } returns Result.failure(ErrorServidor(404, "Reserva 99 no encontrada"))
        val vm = crearVm()

        vm.cargarParaEditar(99)
        esperar()

        assertEquals("Reserva 99 no encontrada", vm.estado.value.errorGeneral)
        assertFalse(vm.estado.value.cargandoEdicion)
    }

    @Test
    fun `guardar mientras se edita hace PUT de esa reserva`() {
        coEvery { repo.obtener(7) } returns Result.success(dto(7))
        coEvery { repo.modificar(7, any()) } returns Result.success(dto(7))
        val vm = crearVm()
        vm.cargarParaEditar(7)
        esperar()
        vm.onPersonasChange("15")

        vm.guardar(alumno, gimnasio)
        esperar()

        assertTrue(vm.estado.value.guardada)
        coVerify(exactly = 1) { repo.modificar(7, match { it.personas == 15 }) }
        coVerify(exactly = 0) { repo.crear(any()) }
    }

    // ---------- Administrador y cancelación ----------
    @Test
    fun `cambiarEstado APROBADA llama a aprobar y refresca la lista`() {
        coEvery { repo.aprobar(1) } returns Result.success(dto(1, estado = "APROBADA"))
        val vm = crearVm()

        vm.cambiarEstado(1, "APROBADA")
        esperar()

        coVerify(exactly = 1) { repo.aprobar(1) }
        coVerify(exactly = 0) { repo.rechazar(any()) }
        coVerify(exactly = 2) { repo.listar() }
    }

    @Test
    fun `cambiarEstado RECHAZADA llama a rechazar`() {
        coEvery { repo.rechazar(1) } returns Result.success(dto(1, estado = "RECHAZADA"))
        val vm = crearVm()

        vm.cambiarEstado(1, "RECHAZADA")
        esperar()

        coVerify(exactly = 1) { repo.rechazar(1) }
    }

    @Test
    fun `cambiarEstado expone el 403 cuando el backend rechaza por falta de permiso`() {
        coEvery { repo.aprobar(1) } returns
                Result.failure(ErrorServidor(403, "Solo el administrador puede aprobar o rechazar solicitudes"))
        val vm = crearVm()

        vm.cambiarEstado(1, "APROBADA")
        esperar()

        assertEquals("Solo el administrador puede aprobar o rechazar solicitudes", vm.error.value)
    }

    @Test
    fun `eliminar cancela la reserva y refresca la lista`() {
        coEvery { repo.eliminar(1) } returns Result.success(Unit)
        val vm = crearVm()

        vm.eliminar(1)
        esperar()

        coVerify(exactly = 1) { repo.eliminar(1) }
        coVerify(exactly = 2) { repo.listar() }
    }

    @Test
    fun `eliminar expone el error del servidor`() {
        coEvery { repo.eliminar(1) } returns Result.failure(ErrorServidor(404, "Reserva 1 no encontrada"))
        val vm = crearVm()

        vm.eliminar(1)
        esperar()

        assertEquals("Reserva 1 no encontrada", vm.error.value)
    }
}

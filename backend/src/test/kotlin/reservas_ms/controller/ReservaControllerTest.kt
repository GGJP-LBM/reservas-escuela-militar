// RESPONSABLE: Bastián Henríquez
// PRUEBAS UNITARIAS de ReservaController (capa HTTP). El ReservaService se reemplaza por un mock (MockK).
package reservas_ms.controller

import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.web.server.ResponseStatusException
import reservas_ms.excepcion.NoAutenticadoException
import reservas_ms.model.EstadoReserva
import reservas_ms.model.Reserva
import reservas_ms.model.RolUsuario
import reservas_ms.model.Usuario
import reservas_ms.service.AuthService
import reservas_ms.service.ReservaService

class ReservaControllerTest {

    // Service falso: no usa base de datos, responde lo que le indiquemos en cada test
    private val service = mockk<ReservaService>()
    // AuthService falso: decide qué usuario "está conectado" en cada test
    private val auth = mockk<AuthService>()
    private lateinit var mockMvc: MockMvc

    private val admin = Usuario(id = 1, nombre = "Administrador", correo = "admin@em.cl", rol = RolUsuario.ADMINISTRADOR)
    private val encargado = Usuario(id = 2, nombre = "Encargado", correo = "rama@em.cl", rol = RolUsuario.ENCARGADO_RAMA)
    private val alumno = Usuario(id = 3, nombre = "Alumno de Prueba", correo = "alumno@em.cl", rol = RolUsuario.ALUMNO)

    private fun conectado(usuario: Usuario) {
        every { auth.autenticar(any()) } returns usuario
    }

    // Cuerpo JSON que enviaría la app Android al crear o modificar una reserva
    private val jsonReserva =
        """{"usuarioId":1,"recintoId":1,"recintoNombre":"Gimnasio","fecha":"15/12/2026","bloque":"08:00 - 10:00","motivo":"Taller","personas":20}"""

    private fun reserva(
        id: Long = 1,
        estado: EstadoReserva = EstadoReserva.PENDIENTE,
        usuarioId: Long = 1
    ) = Reserva(
        id = id, usuarioId = usuarioId, recintoId = 1, recintoNombre = "Gimnasio",
        fecha = "15/12/2026", bloque = "08:00 - 10:00", motivo = "Taller",
        personas = 20, estado = estado
    )

    // Se arma solo el controller y el manejador de errores, sin levantar todo Spring
    @BeforeEach
    fun setUp() {
        // Por defecto las pruebas corren como el administrador (id 1), dueño de la reserva de ejemplo
        conectado(admin)
        every { service.obtener(any()) } returns reserva()
        mockMvc = MockMvcBuilders
            .standaloneSetup(ReservaController(service, auth))
            .setControllerAdvice(ManejadorErrores())
            .build()
    }

    // ---------- GET ----------
    @Test
    fun `GET reservas responde 200 con la lista`() {
        every { service.listar() } returns listOf(reserva(1), reserva(2))

        val cuerpo = mockMvc.perform(get("/api/reservas"))
            .andExpect(status().isOk())
            .andReturn().response.contentAsString

        assertTrue(cuerpo.contains("Gimnasio"))
        verify(exactly = 1) { service.listar() }
    }

    @Test
    fun `GET reservas por usuario responde 200`() {
        every { service.listarPorUsuario(1) } returns listOf(reserva())

        mockMvc.perform(get("/api/reservas/usuario/1"))
            .andExpect(status().isOk())

        verify { service.listarPorUsuario(1) }
    }

    @Test
    fun `GET reserva inexistente responde 404 con status y message`() {
        every { service.obtener(99) } throws
            ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva 99 no encontrada")

        val cuerpo = mockMvc.perform(get("/api/reservas/99"))
            .andExpect(status().isNotFound())
            .andReturn().response.contentAsString

        assertTrue(cuerpo.contains("\"status\":404"))
        assertTrue(cuerpo.contains("Reserva 99 no encontrada"))
    }

    // ---------- POST ----------
    @Test
    fun `POST reservas responde 201 y la reserva queda PENDIENTE`() {
        every { service.crear(any()) } returns reserva()

        val cuerpo = mockMvc.perform(
            post("/api/reservas").contentType(MediaType.APPLICATION_JSON).content(jsonReserva)
        )
            .andExpect(status().isCreated())
            .andReturn().response.contentAsString

        assertTrue(cuerpo.contains("PENDIENTE"))
        verify(exactly = 1) { service.crear(any()) }
    }

    @Test
    fun `POST reservas con choque de horario responde 409`() {
        every { service.crear(any()) } throws ResponseStatusException(
            HttpStatus.CONFLICT, "Ese recinto ya está reservado en esa fecha y bloque"
        )

        val cuerpo = mockMvc.perform(
            post("/api/reservas").contentType(MediaType.APPLICATION_JSON).content(jsonReserva)
        )
            .andExpect(status().isConflict())
            .andReturn().response.contentAsString

        assertTrue(cuerpo.contains("\"status\":409"))
        assertTrue(cuerpo.contains("Ese recinto ya"))
    }

    @Test
    fun `POST reservas con bloque invalido responde 400`() {
        every { service.crear(any()) } throws
            ResponseStatusException(HttpStatus.BAD_REQUEST, "Bloque horario no válido")

        mockMvc.perform(
            post("/api/reservas").contentType(MediaType.APPLICATION_JSON).content(jsonReserva)
        )
            .andExpect(status().isBadRequest())
    }

    // ---------- PUT ----------
    @Test
    fun `PUT reservas responde 200 con la reserva actualizada`() {
        every { service.modificar(1, any()) } returns reserva()

        mockMvc.perform(
            put("/api/reservas/1").contentType(MediaType.APPLICATION_JSON).content(jsonReserva)
        )
            .andExpect(status().isOk())

        verify { service.modificar(1, any()) }
    }

    // ---------- DELETE ----------
    @Test
    fun `DELETE reservas responde 204 sin cuerpo`() {
        every { service.eliminar(5) } just Runs

        mockMvc.perform(delete("/api/reservas/5"))
            .andExpect(status().isNoContent())

        verify(exactly = 1) { service.eliminar(5) }
    }

    @Test
    fun `DELETE reserva inexistente responde 404`() {
        every { service.eliminar(5) } throws
            ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva 5 no encontrada")

        mockMvc.perform(delete("/api/reservas/5"))
            .andExpect(status().isNotFound())
    }

    // ---------- PATCH aprobar y rechazar ----------
    @Test
    fun `PATCH aprobar responde 200 con estado APROBADA`() {
        every { service.aprobar(1) } returns reserva(estado = EstadoReserva.APROBADA)

        val cuerpo = mockMvc.perform(patch("/api/reservas/1/aprobar"))
            .andExpect(status().isOk())
            .andReturn().response.contentAsString

        assertTrue(cuerpo.contains("APROBADA"))
    }

    @Test
    fun `PATCH aprobar una reserva ya resuelta responde 409`() {
        every { service.aprobar(1) } throws ResponseStatusException(
            HttpStatus.CONFLICT, "Solo se pueden resolver reservas pendientes"
        )

        val cuerpo = mockMvc.perform(patch("/api/reservas/1/aprobar"))
            .andExpect(status().isConflict())
            .andReturn().response.contentAsString

        assertTrue(cuerpo.contains("Solo se pueden resolver"))
    }

    @Test
    fun `PATCH rechazar responde 200 con estado RECHAZADA`() {
        every { service.rechazar(1) } returns reserva(estado = EstadoReserva.RECHAZADA)

        val cuerpo = mockMvc.perform(patch("/api/reservas/1/rechazar"))
            .andExpect(status().isOk())
            .andReturn().response.contentAsString

        assertTrue(cuerpo.contains("RECHAZADA"))
    }

    // ---------- Autenticación y autorización ----------
    @Test
    fun `sin sesion valida responde 401 y no consulta las reservas`() {
        every { auth.autenticar(any()) } throws NoAutenticadoException()

        val cuerpo = mockMvc.perform(get("/api/reservas"))
            .andExpect(status().isUnauthorized())
            .andReturn().response.contentAsString

        assertTrue(cuerpo.contains("\"status\":401"))
        verify(exactly = 0) { service.listar() }
    }

    @Test
    fun `la cabecera Authorization se entrega tal cual al servicio de autenticacion`() {
        every { service.listar() } returns emptyList()

        mockMvc.perform(get("/api/reservas").header("Authorization", "Bearer abc123"))
            .andExpect(status().isOk())

        verify { auth.autenticar("Bearer abc123") }
    }

    @Test
    fun `GET reservas de un alumno devuelve solo las propias`() {
        conectado(alumno)
        every { service.listarPorUsuario(3) } returns listOf(reserva(usuarioId = 3))

        mockMvc.perform(get("/api/reservas"))
            .andExpect(status().isOk())

        verify(exactly = 1) { service.listarPorUsuario(3) }
        verify(exactly = 0) { service.listar() }
    }

    @Test
    fun `GET reservas del encargado de rama devuelve la agenda completa`() {
        conectado(encargado)
        every { service.listar() } returns listOf(reserva(1), reserva(2))

        mockMvc.perform(get("/api/reservas"))
            .andExpect(status().isOk())

        verify(exactly = 1) { service.listar() }
    }

    @Test
    fun `GET reserva ajena responde 403 para un alumno`() {
        conectado(alumno)

        mockMvc.perform(get("/api/reservas/1"))
            .andExpect(status().isForbidden())
    }

    @Test
    fun `GET reservas de otro usuario responde 403 para un alumno`() {
        conectado(alumno)

        mockMvc.perform(get("/api/reservas/usuario/1"))
            .andExpect(status().isForbidden())

        verify(exactly = 0) { service.listarPorUsuario(any()) }
    }

    @Test
    fun `POST usa el usuario de la sesion e ignora el que viene en el JSON`() {
        conectado(alumno)
        val enviada = slot<Reserva>()
        every { service.crear(capture(enviada)) } returns reserva(usuarioId = 3)
        // El JSON intenta hacerse pasar por el usuario 1 con rol administrador
        val jsonFalso =
            """{"usuarioId":1,"rolUsuario":"ADMINISTRADOR","usuarioNombre":"Otro","recintoId":1,"recintoNombre":"Gimnasio","fecha":"15/12/2026","bloque":"08:00 - 10:00","motivo":"Taller","personas":20}"""

        mockMvc.perform(
            post("/api/reservas").contentType(MediaType.APPLICATION_JSON).content(jsonFalso)
        )
            .andExpect(status().isCreated())

        assertEquals(3L, enviada.captured.usuarioId)
        assertEquals("ALUMNO", enviada.captured.rolUsuario)
        assertEquals("Alumno de Prueba", enviada.captured.usuarioNombre)
    }

    @Test
    fun `PUT de una reserva ajena responde 403 y no la modifica`() {
        conectado(alumno)

        mockMvc.perform(
            put("/api/reservas/1").contentType(MediaType.APPLICATION_JSON).content(jsonReserva)
        )
            .andExpect(status().isForbidden())

        verify(exactly = 0) { service.modificar(any(), any()) }
    }

    @Test
    fun `DELETE de una reserva propia responde 204 para un alumno`() {
        conectado(alumno)
        every { service.obtener(7) } returns reserva(id = 7, usuarioId = 3)
        every { service.eliminar(7) } just Runs

        mockMvc.perform(delete("/api/reservas/7"))
            .andExpect(status().isNoContent())

        verify(exactly = 1) { service.eliminar(7) }
    }

    @Test
    fun `DELETE de una reserva ajena responde 403 para un alumno`() {
        conectado(alumno)

        mockMvc.perform(delete("/api/reservas/1"))
            .andExpect(status().isForbidden())

        verify(exactly = 0) { service.eliminar(any()) }
    }

    @Test
    fun `PATCH aprobar responde 403 si no es administrador`() {
        conectado(encargado)

        val cuerpo = mockMvc.perform(patch("/api/reservas/1/aprobar"))
            .andExpect(status().isForbidden())
            .andReturn().response.contentAsString

        assertTrue(cuerpo.contains("\"status\":403"))
        verify(exactly = 0) { service.aprobar(any()) }
    }

    @Test
    fun `PATCH rechazar responde 403 si no es administrador`() {
        conectado(alumno)

        mockMvc.perform(patch("/api/reservas/1/rechazar"))
            .andExpect(status().isForbidden())

        verify(exactly = 0) { service.rechazar(any()) }
    }
}

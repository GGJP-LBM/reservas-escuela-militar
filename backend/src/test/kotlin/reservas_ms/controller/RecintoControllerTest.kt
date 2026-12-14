package reservas_ms.controller

import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.web.server.ResponseStatusException
import reservas_ms.excepcion.NoAutenticadoException
import reservas_ms.model.Recinto
import reservas_ms.model.RolUsuario
import reservas_ms.model.Usuario
import reservas_ms.service.AuthService
import reservas_ms.service.RecintoService

class RecintoControllerTest {

    private val service = mockk<RecintoService>()
    // AuthService falso: decide qué usuario "está conectado" en cada test
    private val auth = mockk<AuthService>()
    private lateinit var mvc: MockMvc

    private val admin = Usuario(id = 1, nombre = "Administrador", correo = "admin@em.cl", rol = RolUsuario.ADMINISTRADOR)
    private val encargado = Usuario(id = 2, nombre = "Encargado", correo = "rama@em.cl", rol = RolUsuario.ENCARGADO_RAMA)

    private val json = """{"nombre":"Piscina","tipo":"Natacion","capacidad":40}"""

    @BeforeEach
    fun preparar() {
        // Por defecto las pruebas corren como el administrador
        every { auth.autenticar(any()) } returns admin
        mvc = MockMvcBuilders
            .standaloneSetup(RecintoController(service, auth))
            .setControllerAdvice(ManejadorErrores())
            .build()
    }

    private fun recinto(id: Long = 1, nombre: String = "Tatami", capacidad: Int = 20) =
        Recinto(id = id, nombre = nombre, tipo = "Combate", capacidad = capacidad)

    // ---------- GET ----------
    @Test
    fun `GET lista responde 200 con los recintos`() {
        every { service.listar() } returns listOf(recinto(1), recinto(2, nombre = "Estadio", capacidad = 200))

        mvc.perform(get("/api/recintos"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].nombre").value("Tatami"))
            .andExpect(jsonPath("$[1].capacidad").value(200))
    }

    @Test
    fun `GET por id responde 200`() {
        every { service.obtener(1) } returns recinto(1)

        mvc.perform(get("/api/recintos/1"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.nombre").value("Tatami"))
    }

    @Test
    fun `GET por id inexistente responde 404 con message`() {
        every { service.obtener(99) } throws
            ResponseStatusException(HttpStatus.NOT_FOUND, "Recinto 99 no encontrado")

        mvc.perform(get("/api/recintos/99"))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.message").value("Recinto 99 no encontrado"))
    }

    // ---------- POST ----------
    @Test
    fun `POST crea el recinto y responde 201`() {
        every { service.crear(any()) } returns recinto(10, nombre = "Piscina", capacidad = 40)

        mvc.perform(post("/api/recintos").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.id").value(10))
            .andExpect(jsonPath("$.nombre").value("Piscina"))
        verify { service.crear(any()) }
    }

    @Test
    fun `POST con nombre repetido responde 409`() {
        every { service.crear(any()) } throws
            ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un recinto con ese nombre")

        mvc.perform(post("/api/recintos").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isConflict)
            .andExpect(jsonPath("$.message").value("Ya existe un recinto con ese nombre"))
    }

    @Test
    fun `POST con capacidad invalida responde 400`() {
        every { service.crear(any()) } throws
            ResponseStatusException(HttpStatus.BAD_REQUEST, "La capacidad debe ser mayor a 0")

        mvc.perform(
            post("/api/recintos").contentType(MediaType.APPLICATION_JSON)
                .content("""{"nombre":"X","tipo":"Y","capacidad":0}""")
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.message").value("La capacidad debe ser mayor a 0"))
    }

    // ---------- PUT ----------
    @Test
    fun `PUT modifica el recinto y responde 200`() {
        every { service.modificar(1, any()) } returns recinto(1, nombre = "Piscina", capacidad = 40)

        mvc.perform(put("/api/recintos/1").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.nombre").value("Piscina"))
            .andExpect(jsonPath("$.capacidad").value(40))
    }

    @Test
    fun `PUT con el nombre de otro recinto responde 409`() {
        every { service.modificar(1, any()) } throws
            ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un recinto con ese nombre")

        mvc.perform(put("/api/recintos/1").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isConflict)
            .andExpect(jsonPath("$.status").value(409))
    }

    @Test
    fun `PUT de un recinto inexistente responde 404`() {
        every { service.modificar(99, any()) } throws
            ResponseStatusException(HttpStatus.NOT_FOUND, "Recinto 99 no encontrado")

        mvc.perform(put("/api/recintos/99").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isNotFound)
    }

    // ---------- DELETE ----------
    @Test
    fun `DELETE elimina el recinto y responde 204`() {
        justRun { service.eliminar(1) }

        mvc.perform(delete("/api/recintos/1"))
            .andExpect(status().isNoContent)
        verify { service.eliminar(1) }
    }

    @Test
    fun `DELETE de un recinto inexistente responde 404`() {
        every { service.eliminar(99) } throws
            ResponseStatusException(HttpStatus.NOT_FOUND, "Recinto 99 no encontrado")

        mvc.perform(delete("/api/recintos/99"))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.message").value("Recinto 99 no encontrado"))
    }

    // ---------- Autenticación y autorización ----------
    @Test
    fun `GET lista es publico y no exige sesion`() {
        every { service.listar() } returns listOf(recinto(1))

        mvc.perform(get("/api/recintos"))
            .andExpect(status().isOk)

        verify(exactly = 0) { auth.autenticar(any()) }
    }

    @Test
    fun `POST sin sesion valida responde 401 y no crea el recinto`() {
        every { auth.autenticar(any()) } throws NoAutenticadoException()

        mvc.perform(post("/api/recintos").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isUnauthorized)
            .andExpect(jsonPath("$.status").value(401))

        verify(exactly = 0) { service.crear(any()) }
    }

    @Test
    fun `POST responde 403 si el rol no gestiona recintos`() {
        every { auth.autenticar(any()) } returns encargado

        mvc.perform(post("/api/recintos").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isForbidden)
            .andExpect(jsonPath("$.status").value(403))

        verify(exactly = 0) { service.crear(any()) }
    }

    @Test
    fun `PUT responde 403 si el rol no gestiona recintos`() {
        every { auth.autenticar(any()) } returns encargado

        mvc.perform(put("/api/recintos/1").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isForbidden)

        verify(exactly = 0) { service.modificar(any(), any()) }
    }

    @Test
    fun `DELETE responde 403 si el rol no gestiona recintos`() {
        every { auth.autenticar(any()) } returns encargado

        mvc.perform(delete("/api/recintos/1"))
            .andExpect(status().isForbidden)

        verify(exactly = 0) { service.eliminar(any()) }
    }
}

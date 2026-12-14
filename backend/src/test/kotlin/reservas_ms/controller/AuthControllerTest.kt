// PRUEBAS UNITARIAS de AuthController (capa HTTP). El AuthService se reemplaza por un mock (MockK).
package reservas_ms.controller

import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import reservas_ms.excepcion.ConflictoException
import reservas_ms.excepcion.DatosInvalidosException
import reservas_ms.excepcion.NoAutenticadoException
import reservas_ms.model.RolUsuario
import reservas_ms.model.Usuario
import reservas_ms.service.AuthService
import reservas_ms.service.SesionIniciada

class AuthControllerTest {

    private val service = mockk<AuthService>()
    private lateinit var mvc: MockMvc

    private val alumno = Usuario(
        id = 3, nombre = "Alumno de Prueba", correo = "alumno@em.cl",
        claveHash = "hash-secreto", palabraSecretaHash = "hash-palabra", rol = RolUsuario.ALUMNO
    )

    @BeforeEach
    fun preparar() {
        mvc = MockMvcBuilders
            .standaloneSetup(AuthController(service))
            .setControllerAdvice(ManejadorErrores())
            .build()
    }

    // ---------- registro ----------
    @Test
    fun `POST registro responde 201 con la cuenta y sin exponer los hashes`() {
        every { service.registrar("Alumno de Prueba", "alumno@em.cl", "Alumno123", "escuela", "ALUMNO") } returns alumno
        val json =
            """{"nombre":"Alumno de Prueba","correo":"alumno@em.cl","clave":"Alumno123","palabraSecreta":"escuela","rol":"ALUMNO"}"""

        val cuerpo = mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.id").value(3))
            .andExpect(jsonPath("$.rol").value("ALUMNO"))
            .andReturn().response.contentAsString

        assertFalse(cuerpo.contains("hash"))
        assertFalse(cuerpo.contains("clave"))
    }

    @Test
    fun `POST registro con correo repetido responde 409`() {
        every { service.registrar(any(), any(), any(), any(), any()) } throws
            ConflictoException("Este correo ya está registrado")
        val json = """{"nombre":"Alumno","correo":"alumno@em.cl","clave":"Alumno123","palabraSecreta":"escuela"}"""

        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isConflict)
            .andExpect(jsonPath("$.status").value(409))
            .andExpect(jsonPath("$.message").value("Este correo ya está registrado"))
    }

    @Test
    fun `POST con JSON mal formado responde 400 con el formato de error`() {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{esto no es json"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.status").value(400))
    }

    // ---------- login ----------
    @Test
    fun `POST login responde 200 con el token y el usuario`() {
        every { service.iniciarSesion("alumno@em.cl", "Alumno123") } returns SesionIniciada("token-abc", alumno)
        val json = """{"correo":"alumno@em.cl","clave":"Alumno123"}"""

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.token").value("token-abc"))
            .andExpect(jsonPath("$.usuario.correo").value("alumno@em.cl"))
            .andExpect(jsonPath("$.usuario.rol").value("ALUMNO"))
    }

    @Test
    fun `POST login con credenciales incorrectas responde 401`() {
        every { service.iniciarSesion(any(), any()) } throws NoAutenticadoException("Correo o clave incorrectos")
        val json = """{"correo":"alumno@em.cl","clave":"mala"}"""

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isUnauthorized)
            .andExpect(jsonPath("$.message").value("Correo o clave incorrectos"))
    }

    // ---------- recuperar ----------
    @Test
    fun `POST recuperar responde 204`() {
        justRun { service.recuperarClave("alumno@em.cl", "escuela", "Nueva123") }
        val json = """{"correo":"alumno@em.cl","palabraSecreta":"escuela","nuevaClave":"Nueva123"}"""

        mvc.perform(post("/api/auth/recuperar").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isNoContent)

        verify(exactly = 1) { service.recuperarClave("alumno@em.cl", "escuela", "Nueva123") }
    }

    @Test
    fun `POST recuperar con palabra incorrecta responde 400`() {
        every { service.recuperarClave(any(), any(), any()) } throws
            DatosInvalidosException("El correo o la palabra secreta no coinciden")
        val json = """{"correo":"alumno@em.cl","palabraSecreta":"otra","nuevaClave":"Nueva123"}"""

        mvc.perform(post("/api/auth/recuperar").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isBadRequest)
    }

    // ---------- perfil ----------
    @Test
    fun `GET perfil responde 200 con el usuario de la sesion`() {
        every { service.autenticar("Bearer token-abc") } returns alumno

        mvc.perform(get("/api/auth/perfil").header("Authorization", "Bearer token-abc"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.nombre").value("Alumno de Prueba"))
    }

    @Test
    fun `GET perfil sin token responde 401`() {
        every { service.autenticar(null) } throws NoAutenticadoException()

        mvc.perform(get("/api/auth/perfil"))
            .andExpect(status().isUnauthorized)
            .andExpect(jsonPath("$.status").value(401))
    }

    @Test
    fun `PUT perfil actualiza la cuenta de la sesion`() {
        val actualizado = Usuario(id = 3, nombre = "Nuevo Nombre", correo = "alumno@em.cl", rol = RolUsuario.ALUMNO)
        every { service.autenticar("Bearer token-abc") } returns alumno
        every { service.actualizarPerfil(alumno, "Nuevo Nombre", "Alumno123", "Nueva123") } returns actualizado
        val json = """{"nombre":"Nuevo Nombre","claveActual":"Alumno123","nuevaClave":"Nueva123"}"""

        mvc.perform(
            put("/api/auth/perfil").header("Authorization", "Bearer token-abc")
                .contentType(MediaType.APPLICATION_JSON).content(json)
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.nombre").value("Nuevo Nombre"))
    }

    // ---------- logout ----------
    @Test
    fun `POST logout responde 204 y cierra la sesion del token`() {
        justRun { service.cerrarSesion("Bearer token-abc") }

        mvc.perform(post("/api/auth/logout").header("Authorization", "Bearer token-abc"))
            .andExpect(status().isNoContent)

        verify(exactly = 1) { service.cerrarSesion("Bearer token-abc") }
    }
}

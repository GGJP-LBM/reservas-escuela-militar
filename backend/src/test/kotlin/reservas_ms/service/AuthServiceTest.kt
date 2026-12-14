// PRUEBAS UNITARIAS de AuthService. Los repositorios y el codificador se reemplazan por mocks (MockK).
package reservas_ms.service

import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import reservas_ms.excepcion.ConflictoException
import reservas_ms.excepcion.DatosInvalidosException
import reservas_ms.excepcion.NoAutenticadoException
import reservas_ms.excepcion.SinPermisoException
import reservas_ms.model.RolUsuario
import reservas_ms.model.Sesion
import reservas_ms.model.Usuario
import reservas_ms.repository.SesionRepository
import reservas_ms.repository.UsuarioRepository
import java.util.Optional

class AuthServiceTest {

    private val usuarios = mockk<UsuarioRepository>()
    private val sesiones = mockk<SesionRepository>()
    private val codificador = mockk<CodificadorClaves>()
    private val service = AuthService(usuarios, sesiones, codificador)

    // Codificador falso y rápido: "hash(texto)". Así las pruebas no calculan PBKDF2 real.
    @BeforeEach
    fun preparar() {
        every { codificador.codificar(any()) } answers { "hash(${firstArg<String>()})" }
        every { codificador.coincide(any(), any()) } answers {
            secondArg<String>() == "hash(${firstArg<String>()})"
        }
        every { usuarios.save(any()) } answers { firstArg() }
        every { sesiones.save(any()) } answers { firstArg() }
    }

    private fun alumno() = Usuario(
        id = 3, nombre = "Alumno de Prueba", correo = "alumno@em.cl",
        claveHash = "hash(Alumno123)", palabraSecretaHash = "hash(escuela)", rol = RolUsuario.ALUMNO
    )

    // Deja una sesión guardada y devuelve el token que recibiría la app
    private fun sesionAbierta(usuario: Usuario = alumno()): String {
        val guardada = slot<Sesion>()
        every { usuarios.findByCorreo(usuario.correo) } returns usuario
        every { sesiones.save(capture(guardada)) } answers { firstArg() }
        val token = service.iniciarSesion(usuario.correo, "Alumno123").token
        every { sesiones.findByTokenHash(guardada.captured.tokenHash) } returns guardada.captured
        every { usuarios.findById(usuario.id) } returns Optional.of(usuario)
        return token
    }

    // ---------- registrar ----------
    @Test
    fun `registrar guarda el hash y nunca la clave en texto plano`() {
        every { usuarios.existsByCorreo("nuevo@em.cl") } returns false

        val creado = service.registrar("  Nuevo Usuario ", " Nuevo@EM.cl ", "Clave123", " Escuela ", "EXTERNO")

        assertEquals("Nuevo Usuario", creado.nombre)
        assertEquals("nuevo@em.cl", creado.correo)
        assertEquals("hash(Clave123)", creado.claveHash)
        // La palabra secreta se normaliza (sin espacios y en minúsculas) antes de calcular el hash
        assertEquals("hash(escuela)", creado.palabraSecretaHash)
        assertEquals(RolUsuario.EXTERNO, creado.rol)
    }

    @Test
    fun `registrar sin rol deja la cuenta como alumno`() {
        every { usuarios.existsByCorreo(any()) } returns false
        assertEquals(RolUsuario.ALUMNO, service.registrar("Nuevo", "n@em.cl", "Clave123", "escuela", null).rol)
    }

    @Test
    fun `registrar rechaza un correo repetido con 409`() {
        every { usuarios.existsByCorreo("alumno@em.cl") } returns true

        val e = assertThrows<ConflictoException> {
            service.registrar("Alumno", "alumno@em.cl", "Clave123", "escuela", "ALUMNO")
        }

        assertEquals(409, e.statusCode.value())
        verify(exactly = 0) { usuarios.save(any()) }
    }

    @Test
    fun `registrar no permite elegir el rol administrador`() {
        val e = assertThrows<SinPermisoException> {
            service.registrar("Intruso", "intruso@em.cl", "Clave123", "escuela", "ADMINISTRADOR")
        }
        assertEquals(403, e.statusCode.value())
        verify(exactly = 0) { usuarios.save(any()) }
    }

    @Test
    fun `registrar valida nombre correo clave palabra secreta y rol`() {
        assertThrows<DatosInvalidosException> { service.registrar("ab", "a@em.cl", "Clave123", "escuela", null) }
        assertThrows<DatosInvalidosException> { service.registrar("Nombre", "sin-arroba", "Clave123", "escuela", null) }
        assertThrows<DatosInvalidosException> { service.registrar("Nombre", "a@em.cl", "corta", "escuela", null) }
        assertThrows<DatosInvalidosException> { service.registrar("Nombre", "a@em.cl", "sololetras", "escuela", null) }
        assertThrows<DatosInvalidosException> { service.registrar("Nombre", "a@em.cl", "12345678", "escuela", null) }
        assertThrows<DatosInvalidosException> { service.registrar("Nombre", "a@em.cl", "Clave123", "abc", null) }
        assertThrows<DatosInvalidosException> { service.registrar("Nombre", "a@em.cl", "Clave123", "escuela", "JEFE") }
    }

    // ---------- iniciarSesion ----------
    @Test
    fun `iniciarSesion entrega un token y guarda solo su hash`() {
        val guardada = slot<Sesion>()
        every { usuarios.findByCorreo("alumno@em.cl") } returns alumno()
        every { sesiones.save(capture(guardada)) } answers { firstArg() }

        val sesion = service.iniciarSesion(" Alumno@EM.cl ", "Alumno123")

        assertTrue(sesion.token.length >= 40)
        assertEquals(3L, sesion.usuario.id)
        assertEquals(3L, guardada.captured.usuarioId)
        assertNotEquals(sesion.token, guardada.captured.tokenHash)
        assertEquals(64, guardada.captured.tokenHash.length)   // SHA-256 en hexadecimal
        assertTrue(guardada.captured.expiraEn > System.currentTimeMillis())
    }

    @Test
    fun `iniciarSesion con clave incorrecta responde 401 y no crea sesion`() {
        every { usuarios.findByCorreo("alumno@em.cl") } returns alumno()

        val e = assertThrows<NoAutenticadoException> { service.iniciarSesion("alumno@em.cl", "Otra1234") }

        assertEquals(401, e.statusCode.value())
        assertEquals("Correo o clave incorrectos", e.reason)
        verify(exactly = 0) { sesiones.save(any()) }
    }

    @Test
    fun `iniciarSesion con correo inexistente responde el mismo mensaje`() {
        every { usuarios.findByCorreo("nadie@em.cl") } returns null

        val e = assertThrows<NoAutenticadoException> { service.iniciarSesion("nadie@em.cl", "Clave123") }

        assertEquals("Correo o clave incorrectos", e.reason)
    }

    // ---------- autenticar ----------
    @Test
    fun `autenticar devuelve el usuario propietario del token`() {
        val token = sesionAbierta()

        val usuario = service.autenticar("Bearer $token")

        assertEquals("alumno@em.cl", usuario.correo)
        assertEquals(RolUsuario.ALUMNO, usuario.rol)
    }

    @Test
    fun `autenticar sin cabecera o vacia o sin el prefijo Bearer responde 401`() {
        assertThrows<NoAutenticadoException> { service.autenticar(null) }
        assertThrows<NoAutenticadoException> { service.autenticar("") }
        assertThrows<NoAutenticadoException> { service.autenticar("Bearer ") }
        assertThrows<NoAutenticadoException> { service.autenticar("Basic abc") }
    }

    @Test
    fun `autenticar con un token desconocido responde 401`() {
        every { sesiones.findByTokenHash(any()) } returns null

        val e = assertThrows<NoAutenticadoException> { service.autenticar("Bearer inventado") }

        assertEquals(401, e.statusCode.value())
    }

    @Test
    fun `autenticar con una sesion vencida responde 401 y la elimina`() {
        val vencida = Sesion(id = 9, tokenHash = "x", usuarioId = 3, expiraEn = System.currentTimeMillis() - 1000)
        every { sesiones.findByTokenHash(any()) } returns vencida
        every { sesiones.delete(vencida) } returns Unit

        assertThrows<NoAutenticadoException> { service.autenticar("Bearer cualquiera") }

        verify(exactly = 1) { sesiones.delete(vencida) }
    }

    @Test
    fun `autenticar responde 401 si la cuenta de la sesion fue eliminada`() {
        val sesion = Sesion(id = 9, tokenHash = "x", usuarioId = 77, expiraEn = System.currentTimeMillis() + 60_000)
        every { sesiones.findByTokenHash(any()) } returns sesion
        every { usuarios.findById(77L) } returns Optional.empty()

        assertThrows<NoAutenticadoException> { service.autenticar("Bearer cualquiera") }
    }

    // ---------- cerrarSesion ----------
    @Test
    fun `cerrarSesion elimina la sesion del token`() {
        val sesion = Sesion(id = 9, tokenHash = "x", usuarioId = 3, expiraEn = Long.MAX_VALUE)
        every { sesiones.findByTokenHash(any()) } returns sesion
        every { sesiones.delete(sesion) } returns Unit

        service.cerrarSesion("Bearer abc")

        verify(exactly = 1) { sesiones.delete(sesion) }
    }

    @Test
    fun `cerrarSesion sin token o con token desconocido no falla`() {
        every { sesiones.findByTokenHash(any()) } returns null

        service.cerrarSesion(null)
        service.cerrarSesion("Bearer desconocido")

        verify(exactly = 0) { sesiones.delete(any()) }
    }

    // ---------- recuperarClave ----------
    @Test
    fun `recuperarClave cambia el hash y cierra las sesiones abiertas`() {
        val usuario = alumno()
        val abiertas = listOf(Sesion(id = 1, tokenHash = "a", usuarioId = 3, expiraEn = Long.MAX_VALUE))
        every { usuarios.findByCorreo("alumno@em.cl") } returns usuario
        every { sesiones.findByUsuarioId(3) } returns abiertas
        every { sesiones.deleteAll(abiertas) } returns Unit

        // La palabra secreta se acepta sin importar mayúsculas ni espacios
        service.recuperarClave("alumno@em.cl", "  ESCUELA ", "Nueva123")

        assertEquals("hash(Nueva123)", usuario.claveHash)
        verify(exactly = 1) { usuarios.save(usuario) }
        verify(exactly = 1) { sesiones.deleteAll(abiertas) }
    }

    @Test
    fun `recuperarClave con palabra incorrecta o correo inexistente responde el mismo 400`() {
        every { usuarios.findByCorreo("alumno@em.cl") } returns alumno()
        every { usuarios.findByCorreo("nadie@em.cl") } returns null

        val palabraMala = assertThrows<DatosInvalidosException> {
            service.recuperarClave("alumno@em.cl", "otra", "Nueva123")
        }
        val sinCuenta = assertThrows<DatosInvalidosException> {
            service.recuperarClave("nadie@em.cl", "escuela", "Nueva123")
        }

        assertEquals(palabraMala.reason, sinCuenta.reason)
        verify(exactly = 0) { usuarios.save(any()) }
    }

    @Test
    fun `recuperarClave valida la nueva clave antes de buscar la cuenta`() {
        assertThrows<DatosInvalidosException> { service.recuperarClave("alumno@em.cl", "escuela", "123") }
        verify(exactly = 0) { usuarios.findByCorreo(any()) }
    }

    // ---------- actualizarPerfil ----------
    @Test
    fun `actualizarPerfil cambia solo el nombre si no llega nueva clave`() {
        val usuario = alumno()

        val guardado = service.actualizarPerfil(usuario, "  Nuevo Nombre ", null, "")

        assertEquals("Nuevo Nombre", guardado.nombre)
        assertEquals("hash(Alumno123)", guardado.claveHash)
    }

    @Test
    fun `actualizarPerfil cambia la clave cuando la clave actual es correcta`() {
        val guardado = service.actualizarPerfil(alumno(), "Alumno de Prueba", "Alumno123", "Nueva123")
        assertEquals("hash(Nueva123)", guardado.claveHash)
    }

    @Test
    fun `actualizarPerfil rechaza la clave actual incorrecta o ausente`() {
        val e = assertThrows<DatosInvalidosException> {
            service.actualizarPerfil(alumno(), "Alumno de Prueba", "Mala1234", "Nueva123")
        }
        assertEquals("La clave actual no es correcta", e.reason)
        assertThrows<DatosInvalidosException> {
            service.actualizarPerfil(alumno(), "Alumno de Prueba", null, "Nueva123")
        }
        verify(exactly = 0) { usuarios.save(any()) }
    }

    @Test
    fun `actualizarPerfil valida el nombre y la nueva clave`() {
        assertThrows<DatosInvalidosException> { service.actualizarPerfil(alumno(), "ab", null, null) }
        assertThrows<DatosInvalidosException> {
            service.actualizarPerfil(alumno(), "Alumno de Prueba", "Alumno123", "debil")
        }
    }
}

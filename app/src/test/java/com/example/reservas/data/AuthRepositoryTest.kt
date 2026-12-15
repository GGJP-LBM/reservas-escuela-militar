// RESPONSABLE: Luis Romero
// PRUEBAS UNITARIAS de AuthRepository: coordina backend, Room y el almacén del token. Todo con mocks (MockK).
package com.example.reservas.data

import android.database.sqlite.SQLiteException
import com.example.reservas.model.Rol
import com.example.reservas.model.Usuario
import com.example.reservas.network.SesionActiva
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AuthRepositoryTest {

    private val remoto = mockk<AuthRemoteRepository>()
    private val local = mockk<Repository>(relaxed = true)
    private val almacen = mockk<AlmacenSesion>(relaxed = true)
    private val repo = AuthRepository(remoto, local, almacen)

    private val delServidor = Usuario(id = 3, nombre = "Alumno de Prueba", correo = "alumno@em.cl", rol = "ALUMNO")

    @Before
    fun setUp() {
        SesionActiva.token = null
        coEvery { local.buscarUsuarioPorCorreo(any()) } returns null
    }

    @After
    fun tearDown() {
        SesionActiva.token = null
    }

    // ---------- iniciarSesion ----------
    @Test
    fun `iniciarSesion guarda el token cifrado lo activa y guarda el perfil local`() = runTest {
        coEvery { remoto.iniciarSesion("alumno@em.cl", "Alumno123") } returns
            Result.success(SesionRemota("token-abc", delServidor))

        val resultado = repo.iniciarSesion("alumno@em.cl", "Alumno123")

        assertEquals(delServidor, resultado.getOrNull())
        assertEquals("token-abc", SesionActiva.token)
        verify(exactly = 1) { almacen.guardarToken("token-abc") }
        coVerify(exactly = 1) { local.guardarUsuario(delServidor) }
    }

    @Test
    fun `iniciarSesion conserva la foto de la cuenta que ya estaba en el telefono`() = runTest {
        // Fila que viene de la migración 2 -> 3: id local en negativo y con foto
        val antigua = Usuario(id = -5, nombre = "Alumno", correo = "alumno@em.cl", rol = "ALUMNO", fotoPath = "/foto.jpg")
        coEvery { local.buscarUsuarioPorCorreo("alumno@em.cl") } returns antigua
        coEvery { remoto.iniciarSesion(any(), any()) } returns Result.success(SesionRemota("t", delServidor))

        val usuario = repo.iniciarSesion("alumno@em.cl", "Alumno123").getOrNull()

        assertEquals("/foto.jpg", usuario?.fotoPath)
        assertEquals(3, usuario?.id)
        coVerify(exactly = 1) { local.borrarUsuario(antigua) }
        coVerify(exactly = 1) { local.guardarUsuario(delServidor.copy(fotoPath = "/foto.jpg")) }
    }

    @Test
    fun `iniciarSesion con credenciales incorrectas no guarda nada`() = runTest {
        coEvery { remoto.iniciarSesion(any(), any()) } returns
            Result.failure(ErrorServidor(401, "Correo o clave incorrectos"))

        val resultado = repo.iniciarSesion("alumno@em.cl", "mala")

        assertTrue(resultado.isFailure)
        assertNull(SesionActiva.token)
        verify(exactly = 0) { almacen.guardarToken(any()) }
        coVerify(exactly = 0) { local.guardarUsuario(any()) }
    }

    @Test
    fun `iniciarSesion abre la sesion aunque falle la base local`() = runTest {
        coEvery { remoto.iniciarSesion(any(), any()) } returns Result.success(SesionRemota("t", delServidor))
        coEvery { local.guardarUsuario(any()) } throws SQLiteException("disco lleno")

        val resultado = repo.iniciarSesion("alumno@em.cl", "Alumno123")

        assertEquals(delServidor, resultado.getOrNull())
        assertEquals("t", SesionActiva.token)
    }

    // ---------- registrar y recuperarClave ----------
    @Test
    fun `registrar delega en el backend y no abre sesion`() = runTest {
        coEvery { remoto.registrar("Ana", "ana@em.cl", "Clave123", "escuela", Rol.EXTERNO) } returns
            Result.success(delServidor)

        val resultado = repo.registrar("Ana", "ana@em.cl", "Clave123", "escuela", Rol.EXTERNO)

        assertTrue(resultado.isSuccess)
        assertNull(SesionActiva.token)
        verify(exactly = 0) { almacen.guardarToken(any()) }
    }

    @Test
    fun `registrar devuelve el error del backend`() = runTest {
        coEvery { remoto.registrar(any(), any(), any(), any(), any()) } returns
            Result.failure(ErrorServidor(409, "Este correo ya está registrado"))

        val error = repo.registrar("Ana", "alumno@em.cl", "Clave123", "escuela", Rol.ALUMNO).exceptionOrNull()

        assertEquals(409, (error as ErrorServidor).codigo)
    }

    @Test
    fun `recuperarClave delega en el backend`() = runTest {
        coEvery { remoto.recuperarClave("alumno@em.cl", "escuela", "Nueva123") } returns Result.success(Unit)

        assertTrue(repo.recuperarClave("alumno@em.cl", "escuela", "Nueva123").isSuccess)
    }

    // ---------- restaurarSesion (ingreso con huella) ----------
    @Test
    fun `restaurarSesion sin token guardado falla con 401 y no llama al backend`() = runTest {
        every { almacen.leerToken() } returns null

        val error = repo.restaurarSesion("alumno@em.cl").exceptionOrNull()

        assertEquals(401, (error as ErrorServidor).codigo)
        coVerify(exactly = 0) { remoto.perfil() }
    }

    @Test
    fun `restaurarSesion con token vigente abre la sesion`() = runTest {
        every { almacen.leerToken() } returns "token-abc"
        coEvery { remoto.perfil() } returns Result.success(delServidor)

        val resultado = repo.restaurarSesion("Alumno@EM.cl")

        assertEquals(delServidor, resultado.getOrNull())
        assertEquals("token-abc", SesionActiva.token)
    }

    @Test
    fun `restaurarSesion borra el token cuando el backend ya no lo reconoce`() = runTest {
        every { almacen.leerToken() } returns "token-viejo"
        coEvery { remoto.perfil() } returns Result.failure(ErrorServidor(401, "La sesión venció"))

        val error = repo.restaurarSesion("alumno@em.cl").exceptionOrNull()

        assertEquals(AuthRepository.MENSAJE_SESION_VENCIDA, error?.message)
        assertNull(SesionActiva.token)
        verify(exactly = 1) { almacen.borrarToken() }
    }

    @Test
    fun `restaurarSesion sin conexion conserva el token para reintentar`() = runTest {
        every { almacen.leerToken() } returns "token-abc"
        coEvery { remoto.perfil() } returns Result.failure(Exception("No se pudo conectar con el servidor"))

        val error = repo.restaurarSesion("alumno@em.cl").exceptionOrNull()

        assertEquals("No se pudo conectar con el servidor", error?.message)
        assertNull(SesionActiva.token)
        verify(exactly = 0) { almacen.borrarToken() }
    }

    @Test
    fun `restaurarSesion no abre la sesion si el token es de otra cuenta`() = runTest {
        every { almacen.leerToken() } returns "token-de-otro"
        coEvery { remoto.perfil() } returns Result.success(delServidor.copy(correo = "otro@em.cl"))

        val resultado = repo.restaurarSesion("alumno@em.cl")

        assertTrue(resultado.isFailure)
        assertNull(SesionActiva.token)
        coVerify(exactly = 0) { local.guardarUsuario(any()) }
    }

    // ---------- actualizarPerfil y foto ----------
    @Test
    fun `actualizarPerfil conserva la foto local y actualiza Room`() = runTest {
        val actual = delServidor.copy(fotoPath = "/foto.jpg")
        coEvery { remoto.actualizarPerfil("Nuevo Nombre", "Alumno123", "Nueva123") } returns
            Result.success(delServidor.copy(nombre = "Nuevo Nombre"))

        val actualizado = repo.actualizarPerfil(actual, "Nuevo Nombre", "Alumno123", "Nueva123").getOrNull()

        assertEquals("Nuevo Nombre", actualizado?.nombre)
        assertEquals("/foto.jpg", actualizado?.fotoPath)
        coVerify(exactly = 1) { local.actualizarUsuario(actualizado!!) }
    }

    @Test
    fun `actualizarPerfil devuelve el cambio aunque falle la copia local`() = runTest {
        coEvery { remoto.actualizarPerfil(any(), any(), any()) } returns
            Result.success(delServidor.copy(nombre = "Nuevo Nombre"))
        coEvery { local.actualizarUsuario(any()) } throws SQLiteException("fallo")

        val resultado = repo.actualizarPerfil(delServidor, "Nuevo Nombre", null, null)

        assertEquals("Nuevo Nombre", resultado.getOrNull()?.nombre)
    }

    @Test
    fun `actualizarPerfil devuelve el error del backend sin tocar Room`() = runTest {
        coEvery { remoto.actualizarPerfil(any(), any(), any()) } returns
            Result.failure(ErrorServidor(400, "La clave actual no es correcta"))

        val resultado = repo.actualizarPerfil(delServidor, "Nombre", "mala", "Nueva123")

        assertTrue(resultado.isFailure)
        coVerify(exactly = 0) { local.actualizarUsuario(any()) }
    }

    @Test
    fun `actualizarFoto guarda la ruta en Room`() = runTest {
        val resultado = repo.actualizarFoto(delServidor, "/fotos/nueva.jpg")

        assertEquals("/fotos/nueva.jpg", resultado.getOrNull()?.fotoPath)
        coVerify(exactly = 1) { local.actualizarUsuario(delServidor.copy(fotoPath = "/fotos/nueva.jpg")) }
    }

    @Test
    fun `actualizarFoto con ruta nula deja el perfil sin foto`() = runTest {
        val conFoto = delServidor.copy(fotoPath = "/fotos/vieja.jpg")

        val resultado = repo.actualizarFoto(conFoto, null)

        assertTrue(resultado.isSuccess)
        assertNull(resultado.getOrNull()?.fotoPath)
        coVerify(exactly = 1) { local.actualizarUsuario(conFoto.copy(fotoPath = null)) }
    }

    @Test
    fun `actualizarFoto devuelve error legible si falla la base local`() = runTest {
        coEvery { local.actualizarUsuario(any()) } throws SQLiteException("fallo")

        val resultado = repo.actualizarFoto(delServidor, "/fotos/nueva.jpg")

        assertEquals(AuthRepository.MENSAJE_ERROR_BD, resultado.exceptionOrNull()?.message)
    }

    // ---------- cerrarSesion ----------
    @Test
    fun `cerrarSesion normal avisa al backend y borra el token del telefono`() = runTest {
        SesionActiva.token = "token-abc"
        coEvery { remoto.cerrarSesion() } returns Result.success(Unit)

        repo.cerrarSesion(conservarParaHuella = false)

        coVerify(exactly = 1) { remoto.cerrarSesion() }
        verify(exactly = 1) { almacen.borrarToken() }
        assertNull(SesionActiva.token)
    }

    @Test
    fun `cerrarSesion sin conexion igual borra el token del telefono`() = runTest {
        SesionActiva.token = "token-abc"
        coEvery { remoto.cerrarSesion() } returns Result.failure(Exception("sin red"))

        repo.cerrarSesion(conservarParaHuella = false)

        verify(exactly = 1) { almacen.borrarToken() }
        assertNull(SesionActiva.token)
    }

    @Test
    fun `cerrarSesion con huella conserva el token cifrado y solo cierra en memoria`() = runTest {
        SesionActiva.token = "token-abc"

        repo.cerrarSesion(conservarParaHuella = true)

        coVerify(exactly = 0) { remoto.cerrarSesion() }
        verify(exactly = 0) { almacen.borrarToken() }
        assertNull(SesionActiva.token)
    }
}

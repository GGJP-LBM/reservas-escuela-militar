// RESPONSABLE: Luis Romero
// PRUEBAS UNITARIAS de AuthRemoteRepository. El backend se reemplaza por un mock (MockK).
package com.example.reservas.data

import com.example.reservas.model.Rol
import com.example.reservas.network.AuthApi
import com.example.reservas.network.LoginRequest
import com.example.reservas.network.LoginResponse
import com.example.reservas.network.PerfilRequest
import com.example.reservas.network.RecuperarClaveRequest
import com.example.reservas.network.RegistroRequest
import com.example.reservas.network.UsuarioDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class AuthRemoteRepositoryTest {

    private val api = mockk<AuthApi>()
    private val repo = AuthRemoteRepository(api)

    private val dto = UsuarioDto(id = 3, nombre = "Alumno de Prueba", correo = "alumno@em.cl", rol = "ALUMNO")

    private fun cuerpoError(json: String) = json.toResponseBody("application/json".toMediaType())

    @Test
    fun `iniciarSesion devuelve el token y el usuario convertido`() = runTest {
        coEvery { api.iniciarSesion(LoginRequest("alumno@em.cl", "Alumno123")) } returns LoginResponse("token-abc", dto)

        val sesion = repo.iniciarSesion("alumno@em.cl", "Alumno123").getOrNull()

        assertEquals("token-abc", sesion?.token)
        assertEquals(3, sesion?.usuario?.id)
        assertEquals("ALUMNO", sesion?.usuario?.rol)
        assertNull(sesion?.usuario?.fotoPath)
    }

    @Test
    fun `iniciarSesion con credenciales incorrectas devuelve ErrorServidor 401 con el mensaje`() = runTest {
        val json = """{"status":401,"message":"Correo o clave incorrectos"}"""
        coEvery { api.iniciarSesion(any()) } throws HttpException(Response.error<LoginResponse>(401, cuerpoError(json)))

        val error = repo.iniciarSesion("alumno@em.cl", "mala").exceptionOrNull()

        assertTrue(error is ErrorServidor)
        assertEquals(401, (error as ErrorServidor).codigo)
        assertEquals("Correo o clave incorrectos", error.message)
    }

    @Test
    fun `sin conexion devuelve un mensaje amigable`() = runTest {
        coEvery { api.iniciarSesion(any()) } throws IOException("sin red")

        val error = repo.iniciarSesion("alumno@em.cl", "Alumno123").exceptionOrNull()

        assertEquals("No se pudo conectar con el servidor", error?.message)
    }

    @Test
    fun `un error sin cuerpo JSON se informa con su codigo`() = runTest {
        coEvery { api.perfil() } throws HttpException(Response.error<UsuarioDto>(500, cuerpoError("<html>error</html>")))

        val error = repo.perfil().exceptionOrNull()

        assertEquals("Error 500", error?.message)
    }

    @Test
    fun `registrar envia el nombre del rol`() = runTest {
        coEvery { api.registrar(any()) } returns dto.copy(rol = "EXTERNO")

        val usuario = repo.registrar("Ana", "ana@em.cl", "Clave123", "escuela", Rol.EXTERNO).getOrNull()

        assertEquals("EXTERNO", usuario?.rol)
        coVerify(exactly = 1) { api.registrar(RegistroRequest("Ana", "ana@em.cl", "Clave123", "escuela", "EXTERNO")) }
    }

    @Test
    fun `registrar con correo repetido devuelve ErrorServidor 409`() = runTest {
        val json = """{"status":409,"message":"Este correo ya está registrado"}"""
        coEvery { api.registrar(any()) } throws HttpException(Response.error<UsuarioDto>(409, cuerpoError(json)))

        val error = repo.registrar("Ana", "alumno@em.cl", "Clave123", "escuela", Rol.ALUMNO).exceptionOrNull()

        assertEquals(409, (error as ErrorServidor).codigo)
        assertEquals("Este correo ya está registrado", error.message)
    }

    @Test
    fun `recuperarClave tiene exito con la respuesta 204`() = runTest {
        coEvery { api.recuperarClave(RecuperarClaveRequest("alumno@em.cl", "escuela", "Nueva123")) } returns
            Response.success(204, Unit)

        assertTrue(repo.recuperarClave("alumno@em.cl", "escuela", "Nueva123").isSuccess)
    }

    @Test
    fun `recuperarClave falla con el mensaje del backend`() = runTest {
        val json = """{"status":400,"message":"El correo o la palabra secreta no coinciden"}"""
        coEvery { api.recuperarClave(any()) } returns Response.error<Unit>(400, cuerpoError(json))

        val error = repo.recuperarClave("alumno@em.cl", "otra", "Nueva123").exceptionOrNull()

        assertEquals("El correo o la palabra secreta no coinciden", error?.message)
    }

    @Test
    fun `perfil devuelve el usuario de la sesion`() = runTest {
        coEvery { api.perfil() } returns dto

        assertEquals("alumno@em.cl", repo.perfil().getOrNull()?.correo)
    }

    @Test
    fun `actualizarPerfil envia nombre y claves`() = runTest {
        coEvery { api.actualizarPerfil(any()) } returns dto.copy(nombre = "Nuevo Nombre")

        val usuario = repo.actualizarPerfil("Nuevo Nombre", "Alumno123", "Nueva123").getOrNull()

        assertEquals("Nuevo Nombre", usuario?.nombre)
        coVerify(exactly = 1) { api.actualizarPerfil(PerfilRequest("Nuevo Nombre", "Alumno123", "Nueva123")) }
    }

    @Test
    fun `cerrarSesion tiene exito con 204 y falla con 401`() = runTest {
        coEvery { api.cerrarSesion() } returns Response.success(204, Unit)
        assertTrue(repo.cerrarSesion().isSuccess)

        val json = """{"status":401,"message":"Debes iniciar sesión"}"""
        coEvery { api.cerrarSesion() } returns Response.error<Unit>(401, cuerpoError(json))
        assertEquals(401, (repo.cerrarSesion().exceptionOrNull() as ErrorServidor).codigo)
    }
}

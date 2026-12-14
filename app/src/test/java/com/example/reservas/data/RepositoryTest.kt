// RESPONSABLE: Luis Romero
// PRUEBAS UNITARIAS del Repository local (Room). La base y el DAO se reemplazan por mocks (MockK):
// se comprueba que el Repository es el único punto de acceso y que delega cada operación en el DAO.
package com.example.reservas.data

import com.example.reservas.model.Usuario
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RepositoryTest {

    private val dao = mockk<UsuarioDao>(relaxed = true)
    private val db = mockk<AppDatabase> { every { usuarioDao() } returns dao }
    private val repo = Repository(db)

    private val usuario = Usuario(id = 3, nombre = "Alumno de Prueba", correo = "alumno@em.cl", rol = "ALUMNO")

    @Test
    fun `guardarUsuario delega en el DAO`() = runTest {
        repo.guardarUsuario(usuario)

        coVerify(exactly = 1) { dao.guardar(usuario) }
    }

    @Test
    fun `buscarUsuarioPorCorreo devuelve lo que encuentra el DAO`() = runTest {
        coEvery { dao.buscarPorCorreo("alumno@em.cl") } returns usuario
        coEvery { dao.buscarPorCorreo("nadie@em.cl") } returns null

        assertEquals(usuario, repo.buscarUsuarioPorCorreo("alumno@em.cl"))
        assertNull(repo.buscarUsuarioPorCorreo("nadie@em.cl"))
    }

    @Test
    fun `actualizarUsuario delega en el DAO`() = runTest {
        val conFoto = usuario.copy(fotoPath = "/foto.jpg")

        repo.actualizarUsuario(conFoto)

        coVerify(exactly = 1) { dao.actualizar(conFoto) }
    }

    @Test
    fun `borrarUsuario delega en el DAO`() = runTest {
        repo.borrarUsuario(usuario)

        coVerify(exactly = 1) { dao.borrar(usuario) }
    }
}

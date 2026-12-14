// PRUEBAS UNITARIAS de la carga inicial de datos. Los repositorios se reemplazan por mocks (MockK).
package reservas_ms.config

import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import reservas_ms.model.Recinto
import reservas_ms.model.RolUsuario
import reservas_ms.model.Usuario
import reservas_ms.repository.RecintoRepository
import reservas_ms.repository.UsuarioRepository
import reservas_ms.service.CodificadorClaves

class DatosInicialesTest {

    private val recintos = mockk<RecintoRepository>()
    private val usuarios = mockk<UsuarioRepository>()
    private val codificador = mockk<CodificadorClaves>()
    private val datos = DatosIniciales(recintos, usuarios, codificador)

    @Test
    fun `con las tablas vacias carga 9 recintos y un usuario por cada rol`() {
        val recintosGuardados = slot<List<Recinto>>()
        val usuariosGuardados = slot<List<Usuario>>()
        every { recintos.count() } returns 0
        every { usuarios.count() } returns 0
        every { codificador.codificar(any()) } answers { "hash(${firstArg<String>()})" }
        every { recintos.saveAll(capture(recintosGuardados)) } answers { firstArg() }
        every { usuarios.saveAll(capture(usuariosGuardados)) } answers { firstArg() }

        datos.run()

        assertEquals(9, recintosGuardados.captured.size)
        assertEquals(RolUsuario.entries.toSet(), usuariosGuardados.captured.map { it.rol }.toSet())
        // Solo se guardan hashes, nunca la clave de prueba en texto plano
        assertTrue(usuariosGuardados.captured.all { it.claveHash.startsWith("hash(") })
        assertTrue(usuariosGuardados.captured.all { it.palabraSecretaHash == "hash(escuela)" })
    }

    @Test
    fun `si ya hay datos no vuelve a cargar nada`() {
        every { recintos.count() } returns 9
        every { usuarios.count() } returns 4

        datos.run()

        verify(exactly = 0) { recintos.saveAll(any<List<Recinto>>()) }
        verify(exactly = 0) { usuarios.saveAll(any<List<Usuario>>()) }
    }
}

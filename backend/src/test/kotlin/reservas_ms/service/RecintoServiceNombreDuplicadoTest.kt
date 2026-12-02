package reservas_ms.service

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.web.server.ResponseStatusException
import reservas_ms.model.Recinto
import reservas_ms.repository.RecintoRepository
import java.util.Optional

class RecintoServiceNombreDuplicadoTest {

    private val repository = mockk<RecintoRepository>()
    private val service = RecintoService(repository)

    private fun recinto(id: Long = 0, nombre: String = "Tatami") =
        Recinto(id = id, nombre = nombre, tipo = "Combate", capacidad = 20)

    @Test
    fun `modificar con el nombre de otro recinto responde 409`() {
        every { repository.findById(1L) } returns Optional.of(recinto(1))
        every { repository.existsByNombreIgnoreCaseAndIdNot("Estadio", 1L) } returns true
        val e = assertThrows<ResponseStatusException> {
            service.modificar(1, recinto(nombre = "Estadio"))
        }
        assertEquals(409, e.statusCode.value())
        verify(exactly = 0) { repository.save(any()) }
    }

    @Test
    fun `modificar conservando su propio nombre funciona`() {
        every { repository.findById(1L) } returns Optional.of(recinto(1))
        every { repository.existsByNombreIgnoreCaseAndIdNot("Tatami", 1L) } returns false
        every { repository.save(any()) } answers { firstArg() }
        val r = service.modificar(1, recinto(nombre = "Tatami").apply { capacidad = 30 })
        assertEquals("Tatami", r.nombre)
        assertEquals(30, r.capacidad)
    }

    @Test
    fun `modificar compara el nombre sin espacios sobrantes`() {
        every { repository.findById(1L) } returns Optional.of(recinto(1))
        every { repository.existsByNombreIgnoreCaseAndIdNot("Estadio", 1L) } returns true
        val e = assertThrows<ResponseStatusException> {
            service.modificar(1, recinto(nombre = "  Estadio  "))
        }
        assertEquals(409, e.statusCode.value())
    }
}

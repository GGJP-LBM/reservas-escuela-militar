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

class RecintoServiceTest {

    private val repository = mockk<RecintoRepository>()
    private val service = RecintoService(repository)

    private fun recinto(id: Long = 0, nombre: String = "Tatami", tipo: String = "Combate", capacidad: Int = 20) =
        Recinto(id = id, nombre = nombre, tipo = tipo, capacidad = capacidad)

    private fun status(e: ResponseStatusException) = e.statusCode.value()

    @Test
    fun `listar devuelve todos los recintos`() {
        every { repository.findAll() } returns listOf(recinto(1), recinto(2, nombre = "Estadio"))
        assertEquals(2, service.listar().size)
    }

    @Test
    fun `obtener devuelve el recinto existente`() {
        every { repository.findById(1L) } returns Optional.of(recinto(1))
        every { repository.existsByNombreIgnoreCaseAndIdNot(any(), any()) } returns false
        assertEquals(1L, service.obtener(1).id)
    }

    @Test
    fun `obtener inexistente responde 404`() {
        every { repository.findById(99L) } returns Optional.empty()
        assertEquals(404, status(assertThrows { service.obtener(99) }))
    }

    @Test
    fun `crear guarda el recinto`() {
        every { repository.existsByNombreIgnoreCase(any()) } returns false
        every { repository.save(any()) } answers { firstArg() }
        val r = service.crear(recinto(nombre = "  Estadio  "))
        assertEquals("Estadio", r.nombre)
        verify { repository.save(any()) }
    }

    @Test
    fun `crear con nombre repetido responde 409`() {
        every { repository.existsByNombreIgnoreCase(any()) } returns true
        assertEquals(409, status(assertThrows { service.crear(recinto()) }))
    }

    @Test
    fun `crear con nombre vacio responde 400`() {
        assertEquals(400, status(assertThrows { service.crear(recinto(nombre = " ")) }))
    }

    @Test
    fun `crear con tipo vacio responde 400`() {
        assertEquals(400, status(assertThrows { service.crear(recinto(tipo = "")) }))
    }

    @Test
    fun `crear con capacidad cero responde 400`() {
        assertEquals(400, status(assertThrows { service.crear(recinto(capacidad = 0)) }))
    }

    @Test
    fun `modificar actualiza los campos`() {
        every { repository.findById(1L) } returns Optional.of(recinto(1))
        every { repository.existsByNombreIgnoreCaseAndIdNot(any(), any()) } returns false
        every { repository.save(any()) } answers { firstArg() }
        val r = service.modificar(1, recinto(nombre = "Nuevo", tipo = "Otro", capacidad = 99))
        assertEquals("Nuevo", r.nombre)
        assertEquals(99, r.capacidad)
    }

    @Test
    fun `modificar inexistente responde 404`() {
        every { repository.findById(99L) } returns Optional.empty()
        assertEquals(404, status(assertThrows { service.modificar(99, recinto()) }))
    }

    @Test
    fun `modificar con capacidad invalida responde 400`() {
        every { repository.findById(1L) } returns Optional.of(recinto(1))
        every { repository.existsByNombreIgnoreCaseAndIdNot(any(), any()) } returns false
        assertEquals(400, status(assertThrows { service.modificar(1, recinto(capacidad = -5)) }))
    }

    @Test
    fun `eliminar borra el recinto existente`() {
        every { repository.findById(1L) } returns Optional.of(recinto(1))
        every { repository.existsByNombreIgnoreCaseAndIdNot(any(), any()) } returns false
        every { repository.deleteById(1L) } returns Unit
        service.eliminar(1)
        verify { repository.deleteById(1L) }
    }

    @Test
    fun `eliminar inexistente responde 404`() {
        every { repository.findById(99L) } returns Optional.empty()
        assertEquals(404, status(assertThrows { service.eliminar(99) }))
    }
}
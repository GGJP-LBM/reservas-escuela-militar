package reservas_ms.service

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.web.server.ResponseStatusException
import reservas_ms.model.EstadoReserva
import reservas_ms.model.Recinto
import reservas_ms.model.Reserva
import reservas_ms.repository.RecintoRepository
import reservas_ms.repository.ReservaRepository
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Optional

class ReservaServiceTest {

    private val repository = mockk<ReservaRepository>()
    private val recintoRepository = mockk<RecintoRepository>()
    private val service = ReservaService(repository, recintoRepository)

    private val fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    private val fechaFutura = LocalDate.now().plusDays(10).format(fmt)
    private val fechaPasada = LocalDate.now().minusDays(1).format(fmt)

    @BeforeEach
    fun recintoPorDefecto() {
        every { recintoRepository.findById(1L) } returns
            Optional.of(Recinto(id = 1, nombre = "Gimnasio", tipo = "Multideporte", capacidad = 50))
    }

    private fun reserva(
        id: Long = 0,
        fecha: String = fechaFutura,
        bloque: String = "08:00 - 10:00",
        estado: EstadoReserva = EstadoReserva.PENDIENTE
    ) = Reserva(
        id = id, usuarioId = 1, recintoId = 1, recintoNombre = "Gimnasio",
        fecha = fecha, bloque = bloque, motivo = "Taller", personas = 10, estado = estado
    )

    private fun sinChoques() {
        every { repository.findByRecintoIdAndFechaAndBloque(any(), any(), any()) } returns emptyList()
    }

    private fun status(e: ResponseStatusException) = e.statusCode.value()

    // ---------- crear ----------
    @Test
    fun `crear guarda la reserva como PENDIENTE`() {
        sinChoques()
        every { repository.save(any()) } answers { firstArg() }
        val r = service.crear(reserva(estado = EstadoReserva.APROBADA))
        assertEquals(EstadoReserva.PENDIENTE, r.estado)
        verify { repository.save(any()) }
    }

    @Test
    fun `crear con bloque invalido responde 400`() {
        val e = assertThrows<ResponseStatusException> { service.crear(reserva(bloque = "09:00 - 11:00")) }
        assertEquals(400, status(e))
    }

    @Test
    fun `crear con fecha mal formada responde 400`() {
        val e = assertThrows<ResponseStatusException> { service.crear(reserva(fecha = "2026-12-15")) }
        assertEquals(400, status(e))
    }

    @Test
    fun `crear con fecha inexistente responde 400`() {
        val e = assertThrows<ResponseStatusException> { service.crear(reserva(fecha = "31/02/2027")) }
        assertEquals(400, status(e))
    }

    @Test
    fun `crear con fecha pasada responde 400`() {
        val e = assertThrows<ResponseStatusException> { service.crear(reserva(fecha = fechaPasada)) }
        assertEquals(400, status(e))
    }

    @Test
    fun `crear con mas de 60 dias de anticipacion responde 400`() {
        val muyLejos = LocalDate.now().plusDays(61).format(fmt)
        val e = assertThrows<ResponseStatusException> { service.crear(reserva(fecha = muyLejos)) }
        assertEquals(400, status(e))
        assertEquals("Máximo 60 días de anticipación", e.reason)
    }

    @Test
    fun `crear a exactamente 60 dias de anticipacion se acepta`() {
        sinChoques()
        every { repository.save(any()) } answers { firstArg() }
        val enElLimite = LocalDate.now().plusDays(60).format(fmt)
        assertEquals(enElLimite, service.crear(reserva(fecha = enElLimite)).fecha)
    }

    @Test
    fun `crear con choque contra reserva aprobada responde 409`() {
        every { repository.findByRecintoIdAndFechaAndBloque(any(), any(), any()) } returns
            listOf(reserva(id = 5, estado = EstadoReserva.APROBADA))
        val e = assertThrows<ResponseStatusException> { service.crear(reserva()) }
        assertEquals(409, status(e))
    }

    @Test
    fun `crear ignora choque con reserva pendiente o rechazada`() {
        every { repository.findByRecintoIdAndFechaAndBloque(any(), any(), any()) } returns listOf(
            reserva(id = 5, estado = EstadoReserva.PENDIENTE),
            reserva(id = 6, estado = EstadoReserva.RECHAZADA)
        )
        every { repository.save(any()) } answers { firstArg() }
        val r = service.crear(reserva())
        assertEquals(EstadoReserva.PENDIENTE, r.estado)
    }

    // ---------- validacion de recinto ----------
    @Test
    fun `crear con recinto inexistente responde 404`() {
        every { recintoRepository.findById(99L) } returns Optional.empty()
        val e = assertThrows<ResponseStatusException> {
            service.crear(reserva().apply { recintoId = 99 })
        }
        assertEquals(404, status(e))
    }

    @Test
    fun `crear con mas personas que la capacidad responde 400`() {
        val e = assertThrows<ResponseStatusException> {
            service.crear(reserva().apply { personas = 51 })
        }
        assertEquals(400, status(e))
    }

    @Test
    fun `crear con cero personas responde 400`() {
        val e = assertThrows<ResponseStatusException> {
            service.crear(reserva().apply { personas = 0 })
        }
        assertEquals(400, status(e))
    }

    // ---------- consultar ----------
    @Test
    fun `listar devuelve todas las reservas`() {
        every { repository.findAll() } returns listOf(reserva(id = 1), reserva(id = 2))
        assertEquals(2, service.listar().size)
    }

    @Test
    fun `listarPorUsuario filtra por usuario`() {
        every { repository.findByUsuarioId(1) } returns listOf(reserva(id = 1))
        assertEquals(1, service.listarPorUsuario(1).size)
    }

    @Test
    fun `obtener devuelve la reserva existente`() {
        every { repository.findById(1L) } returns Optional.of(reserva(id = 1))
        assertEquals(1L, service.obtener(1).id)
    }

    @Test
    fun `obtener inexistente responde 404`() {
        every { repository.findById(99L) } returns Optional.empty()
        val e = assertThrows<ResponseStatusException> { service.obtener(99) }
        assertEquals(404, status(e))
    }

    // ---------- modificar ----------
    @Test
    fun `modificar actualiza los campos`() {
        every { repository.findById(1L) } returns Optional.of(reserva(id = 1))
        sinChoques()
        every { repository.save(any()) } answers { firstArg() }
        val datos = reserva(bloque = "10:00 - 12:00").apply { motivo = "Nuevo motivo"; personas = 25 }
        val r = service.modificar(1, datos)
        assertEquals("10:00 - 12:00", r.bloque)
        assertEquals("Nuevo motivo", r.motivo)
        assertEquals(25, r.personas)
    }

    @Test
    fun `modificar con bloque invalido responde 400`() {
        every { repository.findById(1L) } returns Optional.of(reserva(id = 1))
        val e = assertThrows<ResponseStatusException> { service.modificar(1, reserva(bloque = "xx")) }
        assertEquals(400, status(e))
    }

    @Test
    fun `modificar inexistente responde 404`() {
        every { repository.findById(99L) } returns Optional.empty()
        val e = assertThrows<ResponseStatusException> { service.modificar(99, reserva()) }
        assertEquals(404, status(e))
    }

    @Test
    fun `modificar con recinto inexistente responde 404`() {
        every { repository.findById(1L) } returns Optional.of(reserva(id = 1))
        every { recintoRepository.findById(99L) } returns Optional.empty()
        val e = assertThrows<ResponseStatusException> {
            service.modificar(1, reserva().apply { recintoId = 99 })
        }
        assertEquals(404, status(e))
    }

    @Test
    fun `modificar con mas personas que la capacidad responde 400`() {
        every { repository.findById(1L) } returns Optional.of(reserva(id = 1))
        val e = assertThrows<ResponseStatusException> {
            service.modificar(1, reserva().apply { personas = 80 })
        }
        assertEquals(400, status(e))
    }

    // ---------- eliminar ----------
    @Test
    fun `eliminar borra la reserva existente`() {
        every { repository.findById(1L) } returns Optional.of(reserva(id = 1))
        every { repository.deleteById(1L) } returns Unit
        service.eliminar(1)
        verify { repository.deleteById(1L) }
    }

    @Test
    fun `eliminar inexistente responde 404`() {
        every { repository.findById(99L) } returns Optional.empty()
        val e = assertThrows<ResponseStatusException> { service.eliminar(99) }
        assertEquals(404, status(e))
    }

    // ---------- aprobar / rechazar ----------
    @Test
    fun `aprobar cambia el estado a APROBADA`() {
        every { repository.findById(1L) } returns Optional.of(reserva(id = 1))
        sinChoques()
        every { repository.save(any()) } answers { firstArg() }
        assertEquals(EstadoReserva.APROBADA, service.aprobar(1).estado)
    }

    @Test
    fun `aprobar con choque responde 409`() {
        every { repository.findById(1L) } returns Optional.of(reserva(id = 1))
        every { repository.findByRecintoIdAndFechaAndBloque(any(), any(), any()) } returns
            listOf(reserva(id = 2, estado = EstadoReserva.APROBADA))
        val e = assertThrows<ResponseStatusException> { service.aprobar(1) }
        assertEquals(409, status(e))
    }

    @Test
    fun `rechazar cambia el estado a RECHAZADA`() {
        every { repository.findById(1L) } returns Optional.of(reserva(id = 1))
        every { repository.save(any()) } answers { firstArg() }
        assertEquals(EstadoReserva.RECHAZADA, service.rechazar(1).estado)
    }

    @Test
    fun `resolver una reserva no pendiente responde 409`() {
        every { repository.findById(1L) } returns Optional.of(reserva(id = 1, estado = EstadoReserva.APROBADA))
        val e = assertThrows<ResponseStatusException> { service.rechazar(1) }
        assertEquals(409, status(e))
    }

    @Test
    fun `aprobar inexistente responde 404`() {
        every { repository.findById(99L) } returns Optional.empty()
        val e = assertThrows<ResponseStatusException> { service.aprobar(99) }
        assertEquals(404, status(e))
    }
}

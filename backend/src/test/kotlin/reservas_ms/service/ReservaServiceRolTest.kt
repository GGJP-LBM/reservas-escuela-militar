package reservas_ms.service

import io.mockk.every
import io.mockk.mockk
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

// Pruebas de las reglas por rol y de la edición de reservas pendientes
class ReservaServiceRolTest {

    private val repository = mockk<ReservaRepository>()
    private val recintoRepository = mockk<RecintoRepository>()
    private val service = ReservaService(repository, recintoRepository)

    private val fechaFutura = LocalDate.now().plusDays(10).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))

    @BeforeEach
    fun preparar() {
        // Estadio con capacidad 200, para que el límite sea el del rol y no el del recinto
        every { recintoRepository.findById(1L) } returns
            Optional.of(Recinto(id = 1, nombre = "Estadio", tipo = "Fútbol y atletismo", capacidad = 200))
        every { repository.findByRecintoIdAndFechaAndBloque(any(), any(), any()) } returns emptyList()
        every { repository.save(any()) } answers { firstArg() }
    }

    private fun reserva(
        personas: Int,
        rol: String?,
        id: Long = 0,
        estado: EstadoReserva = EstadoReserva.PENDIENTE
    ) = Reserva(
        id = id, usuarioId = 1, recintoId = 1, recintoNombre = "Estadio",
        fecha = fechaFutura, bloque = "08:00 - 10:00", motivo = "Entrenamiento",
        personas = personas, estado = estado, usuarioNombre = "Usuario de prueba", rolUsuario = rol
    )

    private fun status(e: ResponseStatusException) = e.statusCode.value()

    @Test
    fun `alumno puede reservar hasta 20 personas`() {
        assertEquals(20, service.crear(reserva(personas = 20, rol = "ALUMNO")).personas)
    }

    @Test
    fun `alumno con mas de 20 personas responde 400`() {
        val e = assertThrows<ResponseStatusException> { service.crear(reserva(personas = 21, rol = "ALUMNO")) }
        assertEquals(400, status(e))
    }

    @Test
    fun `externo con mas de 10 personas responde 400`() {
        val e = assertThrows<ResponseStatusException> { service.crear(reserva(personas = 11, rol = "EXTERNO")) }
        assertEquals(400, status(e))
    }

    @Test
    fun `encargado de rama puede usar toda la capacidad`() {
        assertEquals(200, service.crear(reserva(personas = 200, rol = "ENCARGADO_RAMA")).personas)
    }

    @Test
    fun `rol desconocido responde 400`() {
        val e = assertThrows<ResponseStatusException> { service.crear(reserva(personas = 5, rol = "PROFESOR")) }
        assertEquals(400, status(e))
    }

    @Test
    fun `reserva sin rol no aplica limite por rol`() {
        assertEquals(150, service.crear(reserva(personas = 150, rol = null)).personas)
    }

    @Test
    fun `modificar una reserva aprobada responde 409`() {
        every { repository.findById(1L) } returns
            Optional.of(reserva(personas = 5, rol = "ALUMNO", id = 1, estado = EstadoReserva.APROBADA))
        val e = assertThrows<ResponseStatusException> {
            service.modificar(1, reserva(personas = 6, rol = "ALUMNO"))
        }
        assertEquals(409, status(e))
    }

    @Test
    fun `modificar mantiene el rol original y aplica su limite`() {
        every { repository.findById(1L) } returns
            Optional.of(reserva(personas = 5, rol = "EXTERNO", id = 1))
        // La app no manda el rol al editar: se usa el de la reserva original (EXTERNO, máximo 10)
        val e = assertThrows<ResponseStatusException> {
            service.modificar(1, reserva(personas = 15, rol = null))
        }
        assertEquals(400, status(e))
    }
}

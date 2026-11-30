package reservas_ms.repository

import org.springframework.data.jpa.repository.JpaRepository
import reservas_ms.model.EstadoReserva
import reservas_ms.model.Reserva
import java.time.LocalDate

interface ReservaRepository : JpaRepository<Reserva, Long> {
    fun findByUsuarioId(usuarioId: Long): List<Reserva>
    fun findByRecintoIdAndFecha(recintoId: Long, fecha: LocalDate): List<Reserva>
    fun findByEstado(estado: EstadoReserva): List<Reserva>
}
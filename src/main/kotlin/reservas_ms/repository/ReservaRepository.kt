package reservas_ms.repository

import org.springframework.data.jpa.repository.JpaRepository
import reservas_ms.model.EstadoReserva
import reservas_ms.model.Reserva

interface ReservaRepository : JpaRepository<Reserva, Long> {
    fun findByUsuarioId(usuarioId: Long): List<Reserva>
    fun findByEstado(estado: EstadoReserva): List<Reserva>
    fun findByRecintoIdAndFechaAndBloque(
        recintoId: Long, fecha: String, bloque: String
    ): List<Reserva>
}
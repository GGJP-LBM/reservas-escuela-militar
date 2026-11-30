package reservas_ms.service

import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import reservas_ms.model.EstadoReserva
import reservas_ms.model.Reserva
import reservas_ms.repository.ReservaRepository

@Service
class ReservaService(private val repository: ReservaRepository) {

    fun listar(): List<Reserva> = repository.findAll()

    fun obtener(id: Long): Reserva =
        repository.findById(id).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva $id no encontrada")
        }

    fun listarPorUsuario(usuarioId: Long): List<Reserva> =
        repository.findByUsuarioId(usuarioId)

    fun crear(reserva: Reserva): Reserva {
        validarHorario(reserva)
        reserva.id = 0
        reserva.estado = EstadoReserva.PENDIENTE
        return repository.save(reserva)
    }

    fun modificar(id: Long, datos: Reserva): Reserva {
        val existente = obtener(id)
        datos.id = id
        validarHorario(datos)
        existente.recintoId = datos.recintoId
        existente.fecha = datos.fecha
        existente.horaInicio = datos.horaInicio
        existente.horaFin = datos.horaFin
        return repository.save(existente)
    }

    fun eliminar(id: Long) {
        obtener(id)
        repository.deleteById(id)
    }

    fun aprobar(id: Long): Reserva = cambiarEstado(id, EstadoReserva.APROBADA)

    fun rechazar(id: Long): Reserva = cambiarEstado(id, EstadoReserva.RECHAZADA)

    private fun cambiarEstado(id: Long, nuevo: EstadoReserva): Reserva {
        val reserva = obtener(id)
        if (reserva.estado != EstadoReserva.PENDIENTE) {
            throw ResponseStatusException(
                HttpStatus.CONFLICT, "Solo se pueden resolver reservas pendientes"
            )
        }
        if (nuevo == EstadoReserva.APROBADA) validarHorario(reserva)
        reserva.estado = nuevo
        return repository.save(reserva)
    }

    private fun validarHorario(r: Reserva) {
        if (!r.horaInicio.isBefore(r.horaFin)) {
            throw ResponseStatusException(
                HttpStatus.BAD_REQUEST, "La hora de inicio debe ser anterior a la de fin"
            )
        }
        val hayTraslape = repository
            .findByRecintoIdAndFecha(r.recintoId, r.fecha)
            .any { otra ->
                otra.id != r.id &&
                        otra.estado == EstadoReserva.APROBADA &&
                        r.horaInicio.isBefore(otra.horaFin) &&
                        r.horaFin.isAfter(otra.horaInicio)
            }
        if (hayTraslape) {
            throw ResponseStatusException(
                HttpStatus.CONFLICT, "El recinto ya está reservado en ese horario"
            )
        }
    }
}
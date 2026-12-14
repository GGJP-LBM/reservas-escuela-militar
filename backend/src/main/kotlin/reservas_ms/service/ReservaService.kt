package reservas_ms.service

import org.springframework.stereotype.Service
import reservas_ms.excepcion.ConflictoException
import reservas_ms.excepcion.DatosInvalidosException
import reservas_ms.excepcion.NoEncontradoException
import reservas_ms.model.EstadoReserva
import reservas_ms.model.PoliticaReserva
import reservas_ms.model.Reserva
import reservas_ms.model.RolUsuario
import reservas_ms.repository.RecintoRepository
import reservas_ms.repository.ReservaRepository
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle

@Service
class ReservaService(
    private val repository: ReservaRepository,
    private val recintoRepository: RecintoRepository
) {

    private val bloquesValidos = listOf(
        "08:00 - 10:00", "10:00 - 12:00", "12:00 - 14:00",
        "14:00 - 16:00", "16:00 - 18:00"
    )

    fun listar(): List<Reserva> = repository.findAll()

    fun obtener(id: Long): Reserva =
        repository.findById(id).orElseThrow {
            NoEncontradoException("Reserva $id no encontrada")
        }

    fun listarPorUsuario(usuarioId: Long): List<Reserva> =
        repository.findByUsuarioId(usuarioId)

    fun crear(reserva: Reserva): Reserva {
        reserva.id = 0
        validarRecinto(reserva)
        validarHorario(reserva)
        reserva.estado = EstadoReserva.PENDIENTE
        return repository.save(reserva)
    }

    fun modificar(id: Long, datos: Reserva): Reserva {
        val existente = obtener(id)
        // Una reserva ya aprobada o rechazada no se puede cambiar
        if (existente.estado != EstadoReserva.PENDIENTE) {
            throw ConflictoException("Solo se pueden modificar reservas pendientes"
            )
        }
        datos.id = id
        // Si la app no manda el solicitante, se mantiene el que tenía la reserva
        datos.usuarioNombre = datos.usuarioNombre ?: existente.usuarioNombre
        datos.rolUsuario = datos.rolUsuario ?: existente.rolUsuario
        validarRecinto(datos)
        validarHorario(datos)
        existente.recintoId = datos.recintoId
        existente.recintoNombre = datos.recintoNombre
        existente.fecha = datos.fecha
        existente.bloque = datos.bloque
        existente.motivo = datos.motivo
        existente.personas = datos.personas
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
            throw ConflictoException("Solo se pueden resolver reservas pendientes"
            )
        }
        if (nuevo == EstadoReserva.APROBADA) validarHorario(reserva)
        reserva.estado = nuevo
        return repository.save(reserva)
    }

    private fun validarRecinto(r: Reserva) {
        val recinto = recintoRepository.findById(r.recintoId).orElseThrow {
            NoEncontradoException("Recinto ${r.recintoId} no encontrado")
        }
        if (r.personas <= 0) {
            throw DatosInvalidosException("Las personas deben ser mayor a 0")
        }
        if (r.personas > recinto.capacidad) {
            throw DatosInvalidosException("Máximo ${recinto.capacidad} personas en este recinto")
        }
        validarRol(r, recinto.capacidad)
    }

    // Cada rol tiene su política de reserva (alumno máximo 20 personas, externo máximo 10).
    // Aquí no se pregunta qué rol es: se le pide a la política que valide la cantidad (polimorfismo).
    // Si la solicitud no trae rol (reservas antiguas), no se aplica este límite.
    private fun validarRol(r: Reserva, capacidadRecinto: Int) {
        val texto = r.rolUsuario ?: return
        val rol = RolUsuario.entries.firstOrNull { it.name == texto }
            ?: throw DatosInvalidosException("Rol de usuario no válido")
        PoliticaReserva.para(rol).errorDeCantidad(r.personas, capacidadRecinto)?.let { mensaje ->
            throw DatosInvalidosException(mensaje)
        }
    }

    private fun validarHorario(r: Reserva) {
        if (r.bloque !in bloquesValidos) {
            throw DatosInvalidosException("Bloque horario no válido")
        }
        val formato = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT)
        val fecha = try {
            LocalDate.parse(r.fecha, formato)
        } catch (e: DateTimeParseException) {
            throw DatosInvalidosException("Fecha inválida, usa dd/MM/yyyy")
        }
        if (fecha.isBefore(LocalDate.now())) {
            throw DatosInvalidosException("La fecha no puede ser pasada")
        }
        if (fecha.isAfter(LocalDate.now().plusDays(60))) {
            throw DatosInvalidosException("Máximo 60 días de anticipación")
        }
        val hayChoque = repository
            .findByRecintoIdAndFechaAndBloque(r.recintoId, r.fecha, r.bloque)
            .any { it.id != r.id && it.estado == EstadoReserva.APROBADA }
        if (hayChoque) {
            throw ConflictoException("Ese recinto ya está reservado en esa fecha y bloque"
            )
        }
    }
}

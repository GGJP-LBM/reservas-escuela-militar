package reservas_ms.controller

import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import reservas_ms.excepcion.SinPermisoException
import reservas_ms.model.Reserva
import reservas_ms.model.Usuario
import reservas_ms.service.AuthService
import reservas_ms.service.ReservaService

// Reservas. Todas las rutas exigen sesión ("Authorization: Bearer <token>").
// El dueño de la reserva y su rol salen SIEMPRE de la sesión verificada por el servidor:
// lo que la app envíe en usuarioId, usuarioNombre o rolUsuario se ignora y se reemplaza.
@RestController
@RequestMapping("/api/reservas")
class ReservaController(
    private val service: ReservaService,
    private val auth: AuthService
) {

    // Administrador y encargado de rama ven todas; alumno y externo reciben solo las propias
    @GetMapping
    fun listar(
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) autorizacion: String?
    ): List<Reserva> {
        val usuario = auth.autenticar(autorizacion)
        return if (usuario.politica().puedeVerTodasLasReservas) service.listar()
        else service.listarPorUsuario(usuario.id)
    }

    @GetMapping("/{id}")
    fun obtener(
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) autorizacion: String?,
        @PathVariable id: Long
    ): Reserva {
        val usuario = auth.autenticar(autorizacion)
        val reserva = service.obtener(id)
        if (!esDuenio(usuario, reserva) && !usuario.politica().puedeVerTodasLasReservas) {
            throw SinPermisoException("No puedes ver reservas de otro usuario")
        }
        return reserva
    }

    @GetMapping("/usuario/{usuarioId}")
    fun porUsuario(
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) autorizacion: String?,
        @PathVariable usuarioId: Long
    ): List<Reserva> {
        val usuario = auth.autenticar(autorizacion)
        if (usuario.id != usuarioId && !usuario.politica().puedeVerTodasLasReservas) {
            throw SinPermisoException("No puedes ver reservas de otro usuario")
        }
        return service.listarPorUsuario(usuarioId)
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun crear(
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) autorizacion: String?,
        @RequestBody reserva: Reserva
    ): Reserva {
        val usuario = auth.autenticar(autorizacion)
        asignarSolicitante(reserva, usuario)
        return service.crear(reserva)
    }

    // Solo el dueño puede modificar su reserva (y solo si sigue pendiente, eso lo valida el servicio)
    @PutMapping("/{id}")
    fun modificar(
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) autorizacion: String?,
        @PathVariable id: Long,
        @RequestBody reserva: Reserva
    ): Reserva {
        val usuario = auth.autenticar(autorizacion)
        if (!esDuenio(usuario, service.obtener(id))) {
            throw SinPermisoException("Solo puedes modificar tus propias reservas")
        }
        asignarSolicitante(reserva, usuario)
        return service.modificar(id, reserva)
    }

    // Puede eliminar el dueño (cancelar su solicitud) o quien resuelve solicitudes (administrador)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun eliminar(
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) autorizacion: String?,
        @PathVariable id: Long
    ) {
        val usuario = auth.autenticar(autorizacion)
        if (!esDuenio(usuario, service.obtener(id)) && !usuario.politica().puedeResolverSolicitudes) {
            throw SinPermisoException("Solo puedes cancelar tus propias reservas")
        }
        service.eliminar(id)
    }

    @PatchMapping("/{id}/aprobar")
    fun aprobar(
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) autorizacion: String?,
        @PathVariable id: Long
    ): Reserva {
        exigirResolucion(autorizacion)
        return service.aprobar(id)
    }

    @PatchMapping("/{id}/rechazar")
    fun rechazar(
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) autorizacion: String?,
        @PathVariable id: Long
    ): Reserva {
        exigirResolucion(autorizacion)
        return service.rechazar(id)
    }

    private fun esDuenio(usuario: Usuario, reserva: Reserva) = reserva.usuarioId == usuario.id

    // Reemplaza lo que venga en el JSON por los datos de la sesión verificada
    private fun asignarSolicitante(reserva: Reserva, usuario: Usuario) {
        reserva.usuarioId = usuario.id
        reserva.usuarioNombre = usuario.nombre
        reserva.rolUsuario = usuario.rol.name
    }

    // 401 si no hay sesión válida, 403 si el rol no puede aprobar ni rechazar
    private fun exigirResolucion(autorizacion: String?) {
        val usuario = auth.autenticar(autorizacion)
        if (!usuario.politica().puedeResolverSolicitudes) {
            throw SinPermisoException("Solo el administrador puede aprobar o rechazar solicitudes")
        }
    }
}

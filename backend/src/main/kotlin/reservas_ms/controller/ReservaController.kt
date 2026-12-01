package reservas_ms.controller

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import reservas_ms.model.Reserva
import reservas_ms.service.ReservaService

@RestController
@RequestMapping("/api/reservas")
class ReservaController(private val service: ReservaService) {

    @GetMapping
    fun listar() = service.listar()

    @GetMapping("/{id}")
    fun obtener(@PathVariable id: Long) = service.obtener(id)

    @GetMapping("/usuario/{usuarioId}")
    fun porUsuario(@PathVariable usuarioId: Long) = service.listarPorUsuario(usuarioId)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun crear(@RequestBody reserva: Reserva) = service.crear(reserva)

    @PutMapping("/{id}")
    fun modificar(@PathVariable id: Long, @RequestBody reserva: Reserva) =
        service.modificar(id, reserva)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun eliminar(@PathVariable id: Long) = service.eliminar(id)

    @PatchMapping("/{id}/aprobar")
    fun aprobar(@PathVariable id: Long) = service.aprobar(id)

    @PatchMapping("/{id}/rechazar")
    fun rechazar(@PathVariable id: Long) = service.rechazar(id)
}
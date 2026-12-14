package reservas_ms.controller

import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import reservas_ms.excepcion.SinPermisoException
import reservas_ms.model.Recinto
import reservas_ms.service.AuthService
import reservas_ms.service.RecintoService

// Recintos. Consultar es público (es el catálogo que ve cualquiera en la app);
// crear, modificar y eliminar exige una sesión cuyo rol pueda gestionar recintos (administrador).
@RestController
@RequestMapping("/api/recintos")
class RecintoController(
    private val service: RecintoService,
    private val auth: AuthService
) {

    @GetMapping
    fun listar() = service.listar()

    @GetMapping("/{id}")
    fun obtener(@PathVariable id: Long) = service.obtener(id)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun crear(
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) autorizacion: String?,
        @RequestBody recinto: Recinto
    ): Recinto {
        exigirGestion(autorizacion)
        return service.crear(recinto)
    }

    @PutMapping("/{id}")
    fun modificar(
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) autorizacion: String?,
        @PathVariable id: Long,
        @RequestBody recinto: Recinto
    ): Recinto {
        exigirGestion(autorizacion)
        return service.modificar(id, recinto)
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun eliminar(
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) autorizacion: String?,
        @PathVariable id: Long
    ) {
        exigirGestion(autorizacion)
        service.eliminar(id)
    }

    // 401 si no hay sesión válida, 403 si el rol no puede gestionar recintos
    private fun exigirGestion(autorizacion: String?) {
        val usuario = auth.autenticar(autorizacion)
        if (!usuario.politica().puedeGestionarRecintos) {
            throw SinPermisoException("Solo el administrador puede gestionar recintos")
        }
    }
}

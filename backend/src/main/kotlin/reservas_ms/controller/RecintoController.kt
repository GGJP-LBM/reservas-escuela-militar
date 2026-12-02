package reservas_ms.controller

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import reservas_ms.model.Recinto
import reservas_ms.service.RecintoService

@RestController
@RequestMapping("/api/recintos")
class RecintoController(private val service: RecintoService) {

    @GetMapping
    fun listar() = service.listar()

    @GetMapping("/{id}")
    fun obtener(@PathVariable id: Long) = service.obtener(id)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun crear(@RequestBody recinto: Recinto) = service.crear(recinto)

    @PutMapping("/{id}")
    fun modificar(@PathVariable id: Long, @RequestBody recinto: Recinto) =
        service.modificar(id, recinto)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun eliminar(@PathVariable id: Long) = service.eliminar(id)
}
package reservas_ms.service

import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import reservas_ms.model.Recinto
import reservas_ms.repository.RecintoRepository

@Service
class RecintoService(private val repository: RecintoRepository) {

    fun listar(): List<Recinto> = repository.findAll()

    fun obtener(id: Long): Recinto =
        repository.findById(id).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "Recinto $id no encontrado")
        }

    fun crear(recinto: Recinto): Recinto {
        validar(recinto)
        if (repository.existsByNombreIgnoreCase(recinto.nombre.trim())) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un recinto con ese nombre")
        }
        recinto.id = 0
        recinto.nombre = recinto.nombre.trim()
        recinto.tipo = recinto.tipo.trim()
        return repository.save(recinto)
    }

    fun modificar(id: Long, datos: Recinto): Recinto {
        val existente = obtener(id)
        validar(datos)
        if (repository.existsByNombreIgnoreCaseAndIdNot(datos.nombre.trim(), id)) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un recinto con ese nombre")
        }
        existente.nombre = datos.nombre.trim()
        existente.tipo = datos.tipo.trim()
        existente.capacidad = datos.capacidad
        return repository.save(existente)
    }

    fun eliminar(id: Long) {
        obtener(id)
        repository.deleteById(id)
    }

    private fun validar(r: Recinto) {
        if (r.nombre.isBlank()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre es obligatorio")
        }
        if (r.tipo.isBlank()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "El tipo es obligatorio")
        }
        if (r.capacidad <= 0) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "La capacidad debe ser mayor a 0")
        }
    }
}

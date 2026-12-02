package reservas_ms.repository

import org.springframework.data.jpa.repository.JpaRepository
import reservas_ms.model.Recinto

interface RecintoRepository : JpaRepository<Recinto, Long> {
    fun existsByNombreIgnoreCase(nombre: String): Boolean
    fun existsByNombreIgnoreCaseAndIdNot(nombre: String, id: Long): Boolean
}

package reservas_ms.config

import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component
import reservas_ms.model.Recinto
import reservas_ms.repository.RecintoRepository

@Component
class DatosIniciales(private val repository: RecintoRepository) : CommandLineRunner {

    override fun run(vararg args: String) {
        if (repository.count() > 0) return
        repository.saveAll(
            listOf(
                Recinto(nombre = "Estadio", tipo = "Fútbol y atletismo", capacidad = 200),
                Recinto(nombre = "Cancha de Rugby N.° 2", tipo = "Rugby", capacidad = 60),
                Recinto(nombre = "Cancha de Fútbol N.° 2", tipo = "Fútbol", capacidad = 40),
                Recinto(nombre = "Gimnasio de Básquetbol", tipo = "Básquetbol", capacidad = 50),
                Recinto(nombre = "Gimnasio de Vóleibol", tipo = "Vóleibol", capacidad = 40),
                Recinto(nombre = "Multicancha N.° 1", tipo = "Multideporte", capacidad = 30),
                Recinto(nombre = "Multicancha N.° 2", tipo = "Multideporte", capacidad = 30),
                Recinto(nombre = "Sala de Musculación", tipo = "Musculación", capacidad = 25),
                Recinto(nombre = "Tatami", tipo = "Combate", capacidad = 20)
            )
        )
    }
}
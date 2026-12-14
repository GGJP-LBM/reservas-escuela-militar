package reservas_ms.config

import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component
import reservas_ms.model.Recinto
import reservas_ms.model.RolUsuario
import reservas_ms.model.Usuario
import reservas_ms.repository.RecintoRepository
import reservas_ms.repository.UsuarioRepository
import reservas_ms.service.CodificadorClaves

// Datos de partida: se cargan solo si la tabla correspondiente está vacía.
@Component
class DatosIniciales(
    private val repository: RecintoRepository,
    private val usuarios: UsuarioRepository,
    private val codificador: CodificadorClaves
) : CommandLineRunner {

    override fun run(vararg args: String) {
        cargarRecintos()
        cargarUsuariosDePrueba()
    }

    private fun cargarRecintos() {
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

    // Un usuario de demostración por cada rol (los mismos que antes sembraba la app en Room).
    // Son cuentas de PRUEBA para la evaluación: en la base solo queda el hash de sus claves.
    // El administrador no se puede registrar desde la app, por eso se crea aquí.
    private fun cargarUsuariosDePrueba() {
        if (usuarios.count() > 0) return
        val palabra = codificador.codificar("escuela")
        usuarios.saveAll(
            listOf(
                usuario("Administrador", "admin@em.cl", "Admin123", RolUsuario.ADMINISTRADOR, palabra),
                usuario("Encargado Rama Rugby", "rama@em.cl", "Rama1234", RolUsuario.ENCARGADO_RAMA, palabra),
                usuario("Alumno de Prueba", "alumno@em.cl", "Alumno123", RolUsuario.ALUMNO, palabra),
                usuario("Club Externo", "externo@em.cl", "Externo123", RolUsuario.EXTERNO, palabra)
            )
        )
    }

    private fun usuario(nombre: String, correo: String, clave: String, rol: RolUsuario, palabraHash: String) =
        Usuario(
            nombre = nombre,
            correo = correo,
            claveHash = codificador.codificar(clave),
            palabraSecretaHash = palabraHash,
            rol = rol
        )
}

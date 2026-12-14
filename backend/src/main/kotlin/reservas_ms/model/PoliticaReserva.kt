package reservas_ms.model

// Políticas de reserva según el rol (herencia y polimorfismo).
// Antes las reglas de cada rol estaban repartidas en "if" dentro del servicio. Ahora cada rol tiene
// su propia clase y el resto del backend solo conversa con la clase base PoliticaReserva:
// pregunta "¿cuántas personas puede llevar?" o "¿puede aprobar?" sin saber qué rol concreto es.
abstract class PoliticaReserva(val rol: RolUsuario) {

    // Permisos administrativos. Por defecto ninguno; cada subclase habilita solo los suyos.
    open val puedeResolverSolicitudes: Boolean = false
    open val puedeGestionarRecintos: Boolean = false
    open val puedeVerTodasLasReservas: Boolean = false

    // El administrador no se puede elegir al registrarse (igual que en la app)
    open val puedeRegistrarse: Boolean = true

    // Máximo de personas que este rol puede llevar a un recinto de cierta capacidad
    abstract fun maximoPersonas(capacidadRecinto: Int): Int

    // Devuelve el mensaje de error si la cantidad supera el máximo del rol, o null si está bien
    fun errorDeCantidad(personas: Int, capacidadRecinto: Int): String? {
        val maximo = maximoPersonas(capacidadRecinto)
        return if (personas > maximo) {
            "Como ${rol.etiqueta} puedes reservar para máximo $maximo personas"
        } else {
            null
        }
    }

    companion object {
        // Entrega la política que corresponde a cada uno de los cuatro roles
        fun para(rol: RolUsuario): PoliticaReserva = when (rol) {
            RolUsuario.ADMINISTRADOR -> PoliticaAdministrador()
            RolUsuario.ENCARGADO_RAMA -> PoliticaEncargadoRama()
            RolUsuario.ALUMNO -> PoliticaAlumno()
            RolUsuario.EXTERNO -> PoliticaExterno()
        }
    }
}

// Roles que pueden usar toda la capacidad del recinto
abstract class PoliticaCapacidadCompleta(rol: RolUsuario) : PoliticaReserva(rol) {
    override fun maximoPersonas(capacidadRecinto: Int): Int = capacidadRecinto
}

// Roles con un tope propio de personas (el tope sale de RolUsuario.maxPersonas: alumno 20, externo 10)
abstract class PoliticaConTope(rol: RolUsuario) : PoliticaReserva(rol) {
    private val tope: Int = requireNotNull(rol.maxPersonas) { "El rol ${rol.name} no tiene tope de personas" }

    override fun maximoPersonas(capacidadRecinto: Int): Int = minOf(tope, capacidadRecinto)
}

class PoliticaAdministrador : PoliticaCapacidadCompleta(RolUsuario.ADMINISTRADOR) {
    override val puedeResolverSolicitudes = true
    override val puedeGestionarRecintos = true
    override val puedeVerTodasLasReservas = true
    override val puedeRegistrarse = false
}

// El encargado de rama ve la agenda completa, pero no aprueba ni administra recintos
class PoliticaEncargadoRama : PoliticaCapacidadCompleta(RolUsuario.ENCARGADO_RAMA) {
    override val puedeVerTodasLasReservas = true
}

class PoliticaAlumno : PoliticaConTope(RolUsuario.ALUMNO)

class PoliticaExterno : PoliticaConTope(RolUsuario.EXTERNO)

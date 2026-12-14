package com.example.reservas.model

// Clase base: define lo que todo rol tiene. Cada rol hereda de ella.
sealed class Rol(
    val name: String, // texto que se guarda en Room
    val etiqueta: String,
    val descripcion: String
) {
    // Por defecto un rol no tiene permisos especiales
    open val maxPersonas: Int? = null
    open val puedeResolverSolicitudes: Boolean = false
    open val puedeGestionarRecintos: Boolean = false
    open val puedeVerAgenda: Boolean = false

    // Polimorfismo: las clases hijas pueden cambiar este cálculo
    open fun limitePersonas(capacidadRecinto: Int): Int = capacidadRecinto

    // Herencia en dos niveles: roles que tienen un tope de personas
    abstract class RolConLimite(
        name: String,
        etiqueta: String,
        descripcion: String,
        private val tope: Int
    ) : Rol(name, etiqueta, descripcion) {
        override val maxPersonas: Int? get() = tope
        override fun limitePersonas(capacidadRecinto: Int): Int = minOf(tope, capacidadRecinto)
    }

    object ADMINISTRADOR : Rol(
        "ADMINISTRADOR", "Administrador",
        "Aprueba o rechaza solicitudes y administra los recintos"
    ) {
        override val puedeResolverSolicitudes = true
        override val puedeGestionarRecintos = true
        override val puedeVerAgenda = true
    }

    object ENCARGADO_RAMA : Rol(
        "ENCARGADO_RAMA", "Encargado de rama",
        "Reserva hasta la capacidad máxima y ve la agenda de todos los recintos"
    ) {
        override val puedeVerAgenda = true
    }

    object ALUMNO : RolConLimite(
        "ALUMNO", "Alumno",
        "Reserva recintos para hasta 20 personas", 20
    )

    object EXTERNO : RolConLimite(
        "EXTERNO", "Externo",
        "Exalumnos y organizaciones externas: hasta 10 personas por reserva", 10
    )

    companion object {
        val entries: List<Rol> by lazy { listOf(ADMINISTRADOR, ENCARGADO_RAMA, ALUMNO, EXTERNO) }

        // El administrador no se elige al registrarse
        val registrables: List<Rol> by lazy { listOf(ALUMNO, ENCARGADO_RAMA, EXTERNO) }

        fun desde(nombre: String?): Rol = entries.firstOrNull { it.name == nombre } ?: ALUMNO
    }
}

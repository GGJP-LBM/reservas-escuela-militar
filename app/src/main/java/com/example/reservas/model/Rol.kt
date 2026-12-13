// Roles de usuario de la app. Cada rol tiene permisos distintos.
// Las reglas de cada rol están aquí en un solo lugar, así las pantallas y los ViewModel
// solo preguntan "¿este rol puede...?" y no repiten ifs por todos lados.
package com.example.reservas.model

enum class Rol(
    val etiqueta: String,
    val descripcion: String,
    // Máximo de personas por reserva. null = puede usar toda la capacidad del recinto
    val maxPersonas: Int?,
    val puedeResolverSolicitudes: Boolean,
    val puedeGestionarRecintos: Boolean,
    val puedeVerAgenda: Boolean
) {
    ADMINISTRADOR(
        etiqueta = "Administrador",
        descripcion = "Aprueba o rechaza solicitudes y administra los recintos",
        maxPersonas = null,
        puedeResolverSolicitudes = true,
        puedeGestionarRecintos = true,
        puedeVerAgenda = true
    ),
    ENCARGADO_RAMA(
        etiqueta = "Encargado de rama",
        descripcion = "Reserva hasta la capacidad máxima y ve la agenda de todos los recintos",
        maxPersonas = null,
        puedeResolverSolicitudes = false,
        puedeGestionarRecintos = false,
        puedeVerAgenda = true
    ),
    ALUMNO(
        etiqueta = "Alumno",
        descripcion = "Reserva recintos para hasta 20 personas",
        maxPersonas = 20,
        puedeResolverSolicitudes = false,
        puedeGestionarRecintos = false,
        puedeVerAgenda = false
    ),
    EXTERNO(
        etiqueta = "Externo",
        descripcion = "Exalumnos y organizaciones externas: hasta 10 personas por reserva",
        maxPersonas = 10,
        puedeResolverSolicitudes = false,
        puedeGestionarRecintos = false,
        puedeVerAgenda = false
    );

    // Cuántas personas puede llevar este rol a un recinto de cierta capacidad
    fun limitePersonas(capacidadRecinto: Int): Int =
        maxPersonas?.let { minOf(it, capacidadRecinto) } ?: capacidadRecinto

    companion object {
        // Roles que un usuario puede elegir al registrarse (el administrador no se elige)
        val registrables = listOf(ALUMNO, ENCARGADO_RAMA, EXTERNO)

        // Convierte el texto guardado en Room al enum. Si viene algo raro, se trata como ALUMNO
        fun desde(nombre: String?): Rol =
            entries.firstOrNull { it.name == nombre } ?: ALUMNO
    }
}

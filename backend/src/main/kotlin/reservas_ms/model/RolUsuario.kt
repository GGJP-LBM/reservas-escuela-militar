package reservas_ms.model

// Roles de la app. El microservicio los usa para validar cuántas personas puede llevar cada uno.
// maxPersonas = null significa que puede usar toda la capacidad del recinto.
enum class RolUsuario(val etiqueta: String, val maxPersonas: Int?) {
    ADMINISTRADOR("Administrador", null),
    ENCARGADO_RAMA("Encargado de rama", null),
    ALUMNO("Alumno", 20),
    EXTERNO("Externo", 10)
}

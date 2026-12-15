// Estados posibles de una reserva, con el texto que se muestra en pantalla.
// El microservicio envía el estado como texto ("PENDIENTE", "APROBADA" o "RECHAZADA");
// aquí se convierte a un valor con nombre para no repetir esos textos por la app.
package com.example.reservas.model

enum class EstadoReserva(val etiqueta: String, val descripcion: String) {
    PENDIENTE("Pendiente", "En revisión del administrador"),
    APROBADA("Aprobada", "El recinto quedó reservado para ti"),
    RECHAZADA("Rechazada", "El administrador no aprobó la solicitud");

    companion object {
        // Si llega un texto desconocido se trata como pendiente (el estado inicial de toda reserva)
        fun desde(texto: String?): EstadoReserva =
            entries.firstOrNull { it.name == texto } ?: PENDIENTE
    }
}

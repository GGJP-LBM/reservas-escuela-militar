// Resumen de las reservas de un usuario: cuántas hay en cada estado y cuál es la próxima aprobada.
// Lo usan el panel del inicio y los filtros de "Mis reservas". No tiene Compose, para poder probarlo.
package com.example.reservas.model

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

data class ResumenReservas(
    val pendientes: Int,
    val aprobadas: Int,
    val rechazadas: Int,
    // Reserva aprobada más cercana, de hoy en adelante (null si no hay ninguna)
    val proxima: Reserva?
) {
    val total: Int get() = pendientes + aprobadas + rechazadas

    // Cantidad que se muestra en cada filtro (null = todas)
    fun cantidad(estado: EstadoReserva?): Int = when (estado) {
        null -> total
        EstadoReserva.PENDIENTE -> pendientes
        EstadoReserva.APROBADA -> aprobadas
        EstadoReserva.RECHAZADA -> rechazadas
    }

    companion object {
        private val FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy")

        fun de(reservas: List<Reserva>, hoy: LocalDate = LocalDate.now()): ResumenReservas {
            val proxima = reservas
                .filter { EstadoReserva.desde(it.estado) == EstadoReserva.APROBADA }
                .mapNotNull { reserva -> fechaDe(reserva.fecha)?.let { fecha -> fecha to reserva } }
                .filter { (fecha, _) -> !fecha.isBefore(hoy) }
                // Primero la fecha más cercana; el mismo día, el bloque más temprano
                .minWithOrNull(compareBy({ it.first }, { it.second.bloque }))
                ?.second

            return ResumenReservas(
                pendientes = reservas.count { EstadoReserva.desde(it.estado) == EstadoReserva.PENDIENTE },
                aprobadas = reservas.count { EstadoReserva.desde(it.estado) == EstadoReserva.APROBADA },
                rechazadas = reservas.count { EstadoReserva.desde(it.estado) == EstadoReserva.RECHAZADA },
                proxima = proxima
            )
        }

        // Reservas del estado elegido (null = todas)
        fun filtrar(reservas: List<Reserva>, estado: EstadoReserva?): List<Reserva> =
            if (estado == null) reservas else reservas.filter { EstadoReserva.desde(it.estado) == estado }

        private val MESES = listOf("ENE", "FEB", "MAR", "ABR", "MAY", "JUN", "JUL", "AGO", "SEP", "OCT", "NOV", "DIC")

        // "17/12/2026" -> ("17", "DIC"), para el bloque de fecha del inicio. null si la fecha no es válida
        fun diaYMes(texto: String): Pair<String, String>? =
            fechaDe(texto)?.let { fecha -> fecha.dayOfMonth.toString() to MESES[fecha.monthValue - 1] }

        // Convierte "dd/MM/yyyy" en fecha; devuelve null si el texto no es una fecha válida
        fun fechaDe(texto: String): LocalDate? =
            try {
                LocalDate.parse(texto, FORMATO)
            } catch (e: DateTimeParseException) {
                null
            }
    }
}

// Conversión de fechas entre el DatePicker de Material 3 y el texto "dd/MM/yyyy" que usa la app y el microservicio.
// El DatePicker entrega la fecha elegida como milisegundos en UTC (medianoche), por eso aquí se trabaja en UTC.
package com.example.reservas.util

import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object FechaUtil {

    private const val PATRON = "dd/MM/yyyy"

    private fun formatoUtc() = SimpleDateFormat(PATRON, Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone("UTC")
        isLenient = false
    }

    // 1797292800000 -> "15/12/2026"
    fun desdeMillisUtc(millis: Long): String = formatoUtc().format(Date(millis))

    // "15/12/2026" -> 1797292800000 (o null si el texto no es una fecha válida)
    fun aMillisUtc(fecha: String): Long? =
        try {
            formatoUtc().parse(fecha)?.time
        } catch (e: ParseException) {
            null
        }

    // Medianoche del día de hoy (según el teléfono), expresada en UTC como la entrega el DatePicker
    fun inicioDeHoyUtc(hoy: Calendar = Calendar.getInstance()): Long =
        Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(hoy.get(Calendar.YEAR), hoy.get(Calendar.MONTH), hoy.get(Calendar.DAY_OF_MONTH))
        }.timeInMillis

    // En el calendario solo se pueden elegir hoy y los días siguientes
    fun esSeleccionable(millisUtc: Long, hoyUtc: Long = inicioDeHoyUtc()): Boolean = millisUtc in hoyUtc..(hoyUtc + 60L * 86_400_000)
}

// RESPONSABLE: Bastián Henríquez
// Segundo recurso nativo: CALENDARIO del dispositivo.
// Abre la app de calendario con el evento ya completado (no requiere permisos especiales,
// porque es el usuario quien confirma el evento dentro de la app de calendario).
package com.example.reservas.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import android.widget.Toast
import com.example.reservas.model.Reserva
import java.text.SimpleDateFormat
import java.util.Locale

fun agregarAlCalendario(context: Context, reserva: Reserva) {
    val partes = reserva.bloque.split(" - ")
    if (partes.size != 2) return

    val formato = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    val inicio = formato.parse("${reserva.fecha} ${partes[0]}")?.time ?: return
    val fin = formato.parse("${reserva.fecha} ${partes[1]}")?.time ?: return

    val intent = Intent(Intent.ACTION_INSERT).apply {
        data = CalendarContract.Events.CONTENT_URI
        putExtra(CalendarContract.Events.TITLE, "Reserva: ${reserva.recintoNombre}")
        putExtra(CalendarContract.Events.DESCRIPTION, reserva.motivo)
        putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, inicio)
        putExtra(CalendarContract.EXTRA_EVENT_END_TIME, fin)
    }

    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No hay una app de calendario instalada", Toast.LENGTH_LONG).show()
    }
}

// Reglas de validación de los formularios de reservas y de recintos.
// Están separadas del ViewModel y de la UI para poder probarlas con pruebas unitarias.
// Cada función devuelve el mensaje de error, o null si el dato está bien.
package com.example.reservas.viewmodel

import com.example.reservas.model.Rol
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object ValidacionesReserva {

    // Fecha de hoy a las 00:00 (para comparar solo el día, sin la hora)
    fun inicioDeHoy(): Date = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.time

    // "hoy" se puede cambiar en las pruebas para que no dependan del día en que se corren
    fun validarFecha(fecha: String, hoy: Date = inicioDeHoy()): String? {
        if (fecha.isBlank()) return "La fecha es obligatoria"
        if (!Regex("^\\d{2}/\\d{2}/\\d{4}$").matches(fecha)) return "Usa el formato dd/mm/aaaa"

        val formato = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        formato.isLenient = false   // no acepta fechas imposibles como 31/02/2026
        val date = try {
            formato.parse(fecha)
        } catch (e: java.text.ParseException) {
            return "La fecha no existe"
        }

        return if (date == null || date.before(hoy)) "La fecha no puede ser pasada"
            else if (date.after(Date(hoy.time + 60L * 86_400_000 + 43_200_000))) "Máximo 60 días de anticipación" else null
    }

    fun validarBloque(bloque: String): String? =
        if (bloque.isBlank()) "Elige un bloque horario" else null

    fun validarMotivo(motivo: String): String? = when {
        motivo.isBlank() -> "El motivo es obligatorio"
        motivo.trim().length < 5 -> "Describe el motivo (mínimo 5 letras)"
        else -> null
    }

    // El máximo depende del recinto y del rol de quien reserva
    fun validarPersonas(texto: String, capacidad: Int, rol: Rol): String? {
        if (texto.isBlank()) return "Indica la cantidad de personas"
        val cantidad = texto.trim().toIntOrNull() ?: return "Debe ser un número"
        val limite = rol.limitePersonas(capacidad)
        return when {
            cantidad <= 0 -> "Debe ser mayor a 0"
            cantidad > capacidad -> "Máximo $capacidad personas en este recinto"
            cantidad > limite -> "Como ${rol.etiqueta} puedes reservar para máximo $limite personas"
            else -> null
        }
    }
}

object ValidacionesRecinto {

    fun validarNombre(nombre: String): String? = when {
        nombre.isBlank() -> "El nombre es obligatorio"
        nombre.trim().length < 3 -> "Debe tener al menos 3 letras"
        else -> null
    }

    fun validarTipo(tipo: String): String? =
        if (tipo.isBlank()) "El tipo es obligatorio" else null

    fun validarCapacidad(texto: String): String? {
        if (texto.isBlank()) return "Indica la capacidad"
        val capacidad = texto.trim().toIntOrNull() ?: return "Debe ser un número"
        return when {
            capacidad <= 0 -> "Debe ser mayor a 0"
            capacidad > 1000 -> "Máximo 1000 personas"
            else -> null
        }
    }
}

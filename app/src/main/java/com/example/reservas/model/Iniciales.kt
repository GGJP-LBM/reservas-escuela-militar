// Iniciales que se muestran en el avatar del inicio cuando el usuario no tiene foto.
package com.example.reservas.model

// "Alumno de Prueba" -> "AP". Usa la primera y la última palabra; ignora espacios de más.
fun inicialesDe(nombre: String): String {
    val palabras = nombre.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return when {
        palabras.isEmpty() -> "?"
        palabras.size == 1 -> palabras.first().take(1).uppercase()
        else -> (palabras.first().take(1) + palabras.last().take(1)).uppercase()
    }
}

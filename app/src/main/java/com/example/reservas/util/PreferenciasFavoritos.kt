// Guarda en el teléfono (SharedPreferences) los recintos que cada usuario marcó como favoritos.
// Es una comodidad del dispositivo, por eso es almacenamiento LOCAL y no va al backend.
package com.example.reservas.util

import android.content.Context

class PreferenciasFavoritos(contexto: Context) {

    private val prefs = contexto.applicationContext
        .getSharedPreferences("favoritos_prefs", Context.MODE_PRIVATE)

    // Cada usuario tiene su propia lista: dos personas en el mismo teléfono no se mezclan
    fun favoritosDe(usuarioId: Int): Set<Int> = deTexto(prefs.getString(clave(usuarioId), null))

    fun guardar(usuarioId: Int, favoritos: Set<Int>) {
        prefs.edit().putString(clave(usuarioId), aTexto(favoritos)).apply()
    }

    private fun clave(usuarioId: Int) = "favoritos_$usuarioId"

    companion object {
        // Los ids se guardan como texto separado por comas: "1,4,7"
        fun aTexto(favoritos: Set<Int>): String = favoritos.sorted().joinToString(",")

        fun deTexto(texto: String?): Set<Int> =
            texto.orEmpty().split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
    }
}

// RESPONSABLE: Bastián Henríquez
// Guarda en el teléfono (SharedPreferences) el correo de la cuenta que activó la huella.
// NUNCA se guarda la clave: con la huella solo se recuerda "quién" es, y la cuenta se busca en Room.
package com.example.reservas.util

import android.content.Context

class PreferenciasHuella(contexto: Context) {

    private val prefs = contexto.applicationContext
        .getSharedPreferences("huella_prefs", Context.MODE_PRIVATE)

    fun correoGuardado(): String? = prefs.getString(CLAVE_CORREO, null)

    fun guardar(correo: String) {
        prefs.edit().putString(CLAVE_CORREO, correo).apply()
    }

    fun borrar() {
        prefs.edit().remove(CLAVE_CORREO).apply()
    }

    private companion object {
        const val CLAVE_CORREO = "correo_huella"
    }
}

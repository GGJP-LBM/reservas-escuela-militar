// Guarda en el teléfono (SharedPreferences) el tema que eligió el usuario: claro, oscuro o automático.
// Es una preferencia del dispositivo, por eso es almacenamiento LOCAL y no va al backend.
package com.example.reservas.util

import android.content.Context
import com.example.reservas.model.ModoTema

class PreferenciasTema(contexto: Context) {

    private val prefs = contexto.applicationContext
        .getSharedPreferences("tema_prefs", Context.MODE_PRIVATE)

    fun modoGuardado(): ModoTema = ModoTema.desde(prefs.getString(CLAVE_MODO, null))

    fun guardar(modo: ModoTema) {
        prefs.edit().putString(CLAVE_MODO, modo.name).apply()
    }

    private companion object {
        const val CLAVE_MODO = "modo_tema"
    }
}

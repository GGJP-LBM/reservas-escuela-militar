// Guarda en el teléfono (SharedPreferences) lo que el usuario elige en Apariencia:
// el tema (claro, oscuro o automático), el tamaño del texto y si quiere menos animaciones.
// Es una preferencia del dispositivo, por eso es almacenamiento LOCAL y no va al backend.
package com.example.reservas.util

import android.content.Context
import com.example.reservas.model.ModoTema
import com.example.reservas.model.TamanoTexto

class PreferenciasTema(contexto: Context) {

    private val prefs = contexto.applicationContext
        .getSharedPreferences("tema_prefs", Context.MODE_PRIVATE)

    fun modoGuardado(): ModoTema = ModoTema.desde(prefs.getString(CLAVE_MODO, null))

    fun guardar(modo: ModoTema) {
        prefs.edit().putString(CLAVE_MODO, modo.name).apply()
    }

    fun tamanoGuardado(): TamanoTexto = TamanoTexto.desde(prefs.getString(CLAVE_TAMANO, null))

    fun guardarTamano(tamano: TamanoTexto) {
        prefs.edit().putString(CLAVE_TAMANO, tamano.name).apply()
    }

    // Se guarda como texto ("true" / "false"), igual que las otras dos preferencias
    fun animacionesReducidas(): Boolean = prefs.getString(CLAVE_ANIMACIONES, null) == "true"

    fun guardarAnimacionesReducidas(reducidas: Boolean) {
        prefs.edit().putString(CLAVE_ANIMACIONES, reducidas.toString()).apply()
    }

    private companion object {
        const val CLAVE_MODO = "modo_tema"
        const val CLAVE_TAMANO = "tamano_texto"
        const val CLAVE_ANIMACIONES = "animaciones_reducidas"
    }
}

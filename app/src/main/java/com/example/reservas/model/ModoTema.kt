// Tema visual que elige el usuario en su perfil.
package com.example.reservas.model

enum class ModoTema(val etiqueta: String) {
    CLARO("Claro"),
    OSCURO("Oscuro"),
    AUTOMATICO("Automático");   // sigue el tema del teléfono

    // Decide si la app se dibuja en oscuro, según lo elegido y el tema actual del teléfono
    fun usaOscuro(sistemaEnOscuro: Boolean): Boolean = when (this) {
        CLARO -> false
        OSCURO -> true
        AUTOMATICO -> sistemaEnOscuro
    }

    companion object {
        // Convierte el texto guardado en el teléfono. Si no hay nada guardado, usa el automático
        fun desde(nombre: String?): ModoTema =
            entries.firstOrNull { it.name == nombre } ?: AUTOMATICO
    }
}

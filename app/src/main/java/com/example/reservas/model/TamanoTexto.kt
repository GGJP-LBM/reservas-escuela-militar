// Tamaño del texto que elige el usuario en Configuración > Apariencia (accesibilidad).
// El factor multiplica el tamaño de letra que ya tiene configurado el teléfono.
package com.example.reservas.model

enum class TamanoTexto(val etiqueta: String, val factor: Float) {
    NORMAL("Normal", 1.0f),
    GRANDE("Grande", 1.15f),
    MUY_GRANDE("Muy grande", 1.3f);

    companion object {
        // Convierte el texto guardado en el teléfono. Si no hay nada guardado, usa el tamaño normal
        fun desde(nombre: String?): TamanoTexto =
            entries.firstOrNull { it.name == nombre } ?: NORMAL
    }
}

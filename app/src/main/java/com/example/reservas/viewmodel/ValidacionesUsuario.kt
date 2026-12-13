// Reglas de validación de los formularios de cuenta (registro, recuperar clave y editar perfil).
// Están separadas de la UI y del ViewModel para poder probarlas con pruebas unitarias.
// Cada función devuelve el mensaje de error, o null si el dato está bien.
package com.example.reservas.viewmodel

object ValidacionesUsuario {

    // Se usa una expresión regular propia (y no android.util.Patterns) para que funcione en las pruebas unitarias
    private val formatoCorreo = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validarNombre(nombre: String): String? = when {
        nombre.isBlank() -> "El nombre es obligatorio"
        nombre.trim().length < 3 -> "Debe tener al menos 3 letras"
        else -> null
    }

    fun validarCorreo(correo: String): String? = when {
        correo.isBlank() -> "El correo es obligatorio"
        !formatoCorreo.matches(correo.trim()) -> "Correo no válido"
        else -> null
    }

    fun validarClave(clave: String): String? = when {
        clave.isBlank() -> "La clave es obligatoria"
        clave.length < 6 -> "Debe tener al menos 6 caracteres"
        !clave.any { it.isDigit() } -> "Debe incluir al menos un número"
        !clave.any { it.isLetter() } -> "Debe incluir al menos una letra"
        else -> null
    }

    fun validarConfirmacion(clave: String, confirmacion: String): String? = when {
        confirmacion.isBlank() -> "Repite la clave"
        clave != confirmacion -> "Las claves no coinciden"
        else -> null
    }

    fun validarPalabraSecreta(palabra: String): String? = when {
        palabra.isBlank() -> "La palabra secreta es obligatoria"
        palabra.trim().length < 4 -> "Debe tener al menos 4 letras"
        else -> null
    }

    // La palabra secreta se compara sin importar mayúsculas ni espacios al inicio o al final
    fun palabraCoincide(guardada: String, ingresada: String): Boolean =
        guardada.trim().equals(ingresada.trim(), ignoreCase = true)
}

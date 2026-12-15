// Secciones de la pantalla de configuración. Cada una es una pantalla propia con su ruta.
package com.example.reservas.navigation

enum class SeccionConfiguracion(val titulo: String, val descripcion: String, val ruta: String) {
    APARIENCIA("Apariencia", "Tema claro, oscuro o automático", "configApariencia"),
    SEGURIDAD("Seguridad", "Huella digital y contraseña", "configSeguridad"),
    CUENTA("Cuenta", "Tus datos, tu rol y cerrar sesión", "configCuenta")
}

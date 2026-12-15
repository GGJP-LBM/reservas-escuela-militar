// Pestañas de la barra de navegación inferior. Cada una apunta a una ruta de AppNavigation.
package com.example.reservas.navigation

enum class Pestana(val ruta: String, val etiqueta: String) {
    RECINTOS("recintos", "Recintos"),
    MIS_RESERVAS("misReservas", "Mis reservas"),
    PERFIL("perfil", "Perfil")
}

// RESPONSABLE: Luis Romero
// Token de la sesión abierta, en memoria. Lo escribe AuthRepository al iniciar o cerrar sesión y lo
// lee RetrofitClient para agregar la cabecera "Authorization: Bearer <token>" a las peticiones al backend.
// En disco el token se guarda cifrado (ver data/AlmacenSesion.kt); aquí solo vive mientras la app está abierta.
package com.example.reservas.network

object SesionActiva {
    @Volatile
    var token: String? = null
}

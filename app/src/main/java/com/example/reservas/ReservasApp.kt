// RESPONSABLE: Luis Romero
// Clase Application: se crea una sola vez al abrir la app. Aquí se crean la base de datos y los repositorios.
// Hay que declararla en AndroidManifest.xml con android:name=".ReservasApp"
package com.example.reservas

import android.app.Application
import com.example.reservas.data.AlmacenSesionCifrado
import com.example.reservas.data.AppDatabase
import com.example.reservas.data.AuthRemoteRepository
import com.example.reservas.data.AuthRepository
import com.example.reservas.data.Repository

class ReservasApp : Application() {
    val database by lazy { AppDatabase.crear(this) }
    val repository by lazy { Repository(database) }

    // Cuentas y sesión: backend + copia local del perfil + token cifrado
    val authRepository by lazy {
        AuthRepository(
            remoto = AuthRemoteRepository(),
            local = repository,
            almacen = AlmacenSesionCifrado(this)
        )
    }
}

// RESPONSABLE: Luis Romero
// Clase Application: se crea una sola vez al abrir la app. Aquí se crean la base de datos y el repositorio.
// Hay que declararla en AndroidManifest.xml con android:name=".ReservasApp"
package com.example.reservas

import android.app.Application
import com.example.reservas.data.AppDatabase
import com.example.reservas.data.Repository

class ReservasApp : Application() {
    val database by lazy { AppDatabase.crear(this) }
    val repository by lazy { Repository(database) }
}

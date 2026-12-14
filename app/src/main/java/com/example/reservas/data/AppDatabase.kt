// RESPONSABLE: Luis Romero
// Base de datos Room (SQLite) LOCAL. Guarda el perfil de las cuentas que iniciaron sesión en este teléfono.
// Versión 3: se quitaron la clave y la palabra secreta (ahora viven en el backend, como hash).
// El paso de la versión 2 a la 3 se hace con una migración que conserva nombre, correo, rol y foto.
// Ya no se cargan usuarios de prueba aquí: los crea el backend al arrancar (DatosIniciales).
package com.example.reservas.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.reservas.model.Usuario

@Database(
    entities = [Usuario::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao

    companion object {
        fun crear(context: Context): AppDatabase {
            return Room.databaseBuilder(context, AppDatabase::class.java, "reservas.db")
                .addMigrations(MIGRACION_2_3)
                // Solo la versión 1 (muy antigua, con otras tablas) se recrea desde cero
                .fallbackToDestructiveMigrationFrom(1)
                .build()
        }
    }
}

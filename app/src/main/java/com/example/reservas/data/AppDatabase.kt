// RESPONSABLE: Luis Romero
// Base de datos Room (SQLite) LOCAL. Solo guarda las cuentas de usuario.
// Versión 2: se agregó el rol y la palabra secreta, y se quitaron las tablas de recintos y reservas
// (ahora viven en el microservicio). Con fallbackToDestructiveMigration la base vieja se borra y se crea de nuevo.
package com.example.reservas.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.reservas.model.Usuario

@Database(
    entities = [Usuario::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao

    companion object {
        fun crear(context: Context): AppDatabase {
            return Room.databaseBuilder(context, AppDatabase::class.java, "reservas.db")
                .fallbackToDestructiveMigration()
                .addCallback(object : RoomDatabase.Callback() {
                    // onOpen se ejecuta cada vez que se abre la base (también después de recrearla),
                    // por eso aquí se cargan los usuarios de prueba si la tabla está vacía
                    override fun onOpen(db: SupportSQLiteDatabase) {
                        super.onOpen(db)
                        cargarUsuariosDePrueba(db)
                    }
                })
                .build()
        }

        // Un usuario de prueba por cada rol (todos con palabra secreta "escuela")
        private fun cargarUsuariosDePrueba(db: SupportSQLiteDatabase) {
            val cantidad = db.query("SELECT COUNT(*) FROM usuarios").use { cursor ->
                if (cursor.moveToFirst()) cursor.getInt(0) else 0
            }
            if (cantidad > 0) return

            db.execSQL(
                "INSERT INTO usuarios (nombre, correo, clave, rol, palabraSecreta) VALUES " +
                    "('Administrador', 'admin@em.cl', 'Admin123', 'ADMINISTRADOR', 'escuela')," +
                    "('Encargado Rama Rugby', 'rama@em.cl', 'Rama1234', 'ENCARGADO_RAMA', 'escuela')," +
                    "('Alumno de Prueba', 'alumno@em.cl', 'Alumno123', 'ALUMNO', 'escuela')," +
                    "('Club Externo', 'externo@em.cl', 'Externo123', 'EXTERNO', 'escuela')"
            )
        }
    }
}

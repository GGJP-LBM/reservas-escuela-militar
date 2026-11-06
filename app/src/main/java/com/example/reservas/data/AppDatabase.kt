// RESPONSABLE: Luis Romero
// Base de datos Room (SQLite). Al crearse por primera vez se cargan los recintos y un usuario administrador.
package com.example.reservas.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.reservas.model.Recinto
import com.example.reservas.model.Reserva
import com.example.reservas.model.Usuario

@Database(
    entities = [Usuario::class, Recinto::class, Reserva::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun recintoDao(): RecintoDao
    abstract fun reservaDao(): ReservaDao

    companion object {
        fun crear(context: Context): AppDatabase {
            return Room.databaseBuilder(context, AppDatabase::class.java, "reservas.db")
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        db.execSQL(
                            "INSERT INTO recintos (nombre, tipo, capacidad) VALUES " +
                                "('Estadio', 'Fútbol y atletismo', 200)," +
                                "('Cancha de Rugby N.° 2', 'Rugby', 60)," +
                                "('Cancha de Fútbol N.° 2', 'Fútbol', 40)," +
                                "('Gimnasio de Básquetbol', 'Básquetbol', 50)," +
                                "('Gimnasio de Vóleibol', 'Vóleibol', 40)," +
                                "('Multicancha N.° 1', 'Multideporte', 30)," +
                                "('Multicancha N.° 2', 'Multideporte', 30)," +
                                "('Sala de Musculación', 'Musculación', 25)," +
                                "('Tatami', 'Combate', 20)"
                        )
                        // Usuario administrador de prueba: admin@em.cl / Admin123
                        db.execSQL(
                            "INSERT INTO usuarios (nombre, correo, clave, esAdmin) VALUES " +
                                "('Administrador', 'admin@em.cl', 'Admin123', 1)"
                        )
                    }
                })
                .build()
        }
    }
}

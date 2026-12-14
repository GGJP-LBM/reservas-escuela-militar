// RESPONSABLE: Luis Romero
// Migraciones de la base de datos Room. Cada migración lleva la base de una versión a la siguiente
// SIN borrar los datos (antes se usaba fallbackToDestructiveMigration y se perdían las cuentas).
package com.example.reservas.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// Versión 2 -> 3: se eliminan las columnas "clave" y "palabraSecreta", que guardaban las credenciales
// en texto plano. SQLite no permite borrar columnas en todas las versiones de Android, así que se crea
// la tabla nueva, se copian los datos que se conservan (nombre, correo, rol y foto) y se reemplaza la antigua.
// Los ids antiguos se guardan en negativo: eran ids locales del teléfono y así no chocan con los ids
// que asigna el backend. Al iniciar sesión, la fila antigua se une con la cuenta del backend por su correo.
val SENTENCIAS_MIGRACION_2_3 = listOf(
    "CREATE TABLE IF NOT EXISTS usuarios_nueva (" +
        "id INTEGER NOT NULL, " +
        "nombre TEXT NOT NULL, " +
        "correo TEXT NOT NULL, " +
        "rol TEXT NOT NULL, " +
        "fotoPath TEXT, " +
        "PRIMARY KEY(id))",
    "INSERT INTO usuarios_nueva (id, nombre, correo, rol, fotoPath) " +
        "SELECT -id, nombre, correo, rol, fotoPath FROM usuarios",
    "DROP TABLE usuarios",
    "ALTER TABLE usuarios_nueva RENAME TO usuarios"
)

val MIGRACION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        SENTENCIAS_MIGRACION_2_3.forEach { sentencia -> db.execSQL(sentencia) }
    }
}

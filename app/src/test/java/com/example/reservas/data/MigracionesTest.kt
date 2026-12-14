// RESPONSABLE: Luis Romero
// PRUEBAS UNITARIAS de la migración 2 -> 3 de Room. La base se reemplaza por un mock (MockK):
// se comprueba qué sentencias SQL se ejecutan y en qué orden. La ejecución real sobre SQLite
// se revisa en el emulador (ver INSTRUCCIONES.md).
package com.example.reservas.data

import androidx.sqlite.db.SupportSQLiteDatabase
import io.mockk.mockk
import io.mockk.verifyOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MigracionesTest {

    @Test
    fun `la migracion va de la version 2 a la 3`() {
        assertEquals(2, MIGRACION_2_3.startVersion)
        assertEquals(3, MIGRACION_2_3.endVersion)
    }

    @Test
    fun `la migracion ejecuta las sentencias en orden`() {
        val db = mockk<SupportSQLiteDatabase>(relaxed = true)

        MIGRACION_2_3.migrate(db)

        verifyOrder {
            db.execSQL(SENTENCIAS_MIGRACION_2_3[0])
            db.execSQL(SENTENCIAS_MIGRACION_2_3[1])
            db.execSQL(SENTENCIAS_MIGRACION_2_3[2])
            db.execSQL(SENTENCIAS_MIGRACION_2_3[3])
        }
    }

    @Test
    fun `la tabla nueva no tiene columnas de clave ni palabra secreta`() {
        val crear = SENTENCIAS_MIGRACION_2_3.first()

        assertTrue(crear.startsWith("CREATE TABLE"))
        assertFalse(crear.contains("clave"))
        assertFalse(crear.contains("palabraSecreta"))
    }

    @Test
    fun `los datos que se conservan se copian antes de borrar la tabla antigua`() {
        val copiar = SENTENCIAS_MIGRACION_2_3.indexOfFirst { it.startsWith("INSERT INTO usuarios_nueva") }
        val borrar = SENTENCIAS_MIGRACION_2_3.indexOf("DROP TABLE usuarios")

        assertTrue(copiar in 0 until borrar)
        // Se conservan nombre, correo, rol y foto; el id antiguo queda en negativo
        assertTrue(SENTENCIAS_MIGRACION_2_3[copiar].contains("SELECT -id, nombre, correo, rol, fotoPath FROM usuarios"))
        assertEquals("ALTER TABLE usuarios_nueva RENAME TO usuarios", SENTENCIAS_MIGRACION_2_3.last())
    }
}

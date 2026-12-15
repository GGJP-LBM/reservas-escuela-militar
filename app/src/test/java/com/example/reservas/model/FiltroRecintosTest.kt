package com.example.reservas.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FiltroRecintosTest {

    private val estadio = Recinto(id = 1, nombre = "Estadio", tipo = "Fútbol y atletismo", capacidad = 200)
    private val rugby = Recinto(id = 2, nombre = "Cancha de Rugby N.° 2", tipo = "Rugby", capacidad = 60)
    private val futbol2 = Recinto(id = 3, nombre = "Cancha de Fútbol N.° 2", tipo = "Fútbol", capacidad = 40)
    private val tatami = Recinto(id = 4, nombre = "Tatami", tipo = "Combate", capacidad = 20)
    private val todos = listOf(estadio, rugby, futbol2, tatami)

    @Test
    fun `categorias agrupa los tipos sin repetir y en orden`() {
        assertEquals(listOf("Fútbol", "Rugby", "Combate"), FiltroRecintos.categorias(todos))
    }

    @Test
    fun `categorias de una lista vacia es vacia`() {
        assertTrue(FiltroRecintos.categorias(emptyList()).isEmpty())
    }

    @Test
    fun `sin categoria ni texto devuelve todos`() {
        assertEquals(todos, FiltroRecintos.aplicar(todos, null, ""))
    }

    @Test
    fun `la categoria Futbol incluye al estadio de futbol y atletismo`() {
        assertEquals(listOf(estadio, futbol2), FiltroRecintos.aplicar(todos, "Fútbol", ""))
    }

    @Test
    fun `el texto busca en el nombre sin importar mayusculas ni espacios`() {
        assertEquals(listOf(tatami), FiltroRecintos.aplicar(todos, null, "  TATA "))
    }

    @Test
    fun `el texto tambien busca en el tipo`() {
        assertEquals(listOf(estadio), FiltroRecintos.aplicar(todos, null, "atletismo"))
    }

    @Test
    fun `buscar sin tilde encuentra el recinto con tilde`() {
        assertEquals(listOf(estadio, futbol2), FiltroRecintos.aplicar(todos, null, "futbol"))
    }

    @Test
    fun `categoria y texto se combinan`() {
        assertEquals(listOf(futbol2), FiltroRecintos.aplicar(todos, "Fútbol", "cancha"))
    }

    @Test
    fun `si nada coincide devuelve una lista vacia`() {
        assertTrue(FiltroRecintos.aplicar(todos, "Rugby", "tatami").isEmpty())
    }
}

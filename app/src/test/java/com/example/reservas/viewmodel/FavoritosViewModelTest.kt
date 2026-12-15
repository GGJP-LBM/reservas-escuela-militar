// PRUEBAS UNITARIAS de FavoritosViewModel. Las preferencias del teléfono se reemplazan por un mock (MockK).
package com.example.reservas.viewmodel

import android.app.Application
import com.example.reservas.util.PreferenciasFavoritos
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FavoritosViewModelTest {

    private val app = mockk<Application>(relaxed = true)
    private val prefs = mockk<PreferenciasFavoritos>(relaxed = true)

    @Test
    fun `parte sin favoritos hasta que se carga un usuario`() {
        assertTrue(FavoritosViewModel(app, prefs).favoritos.value.isEmpty())
    }

    @Test
    fun `cargar trae los favoritos guardados de ese usuario`() {
        every { prefs.favoritosDe(3) } returns setOf(1, 4)
        val vm = FavoritosViewModel(app, prefs)

        vm.cargar(3)

        assertEquals(setOf(1, 4), vm.favoritos.value)
    }

    @Test
    fun `alternar agrega el recinto y lo guarda`() {
        every { prefs.favoritosDe(3) } returns setOf(1)
        val vm = FavoritosViewModel(app, prefs)
        vm.cargar(3)

        vm.alternar(4)

        assertEquals(setOf(1, 4), vm.favoritos.value)
        verify(exactly = 1) { prefs.guardar(3, setOf(1, 4)) }
    }

    @Test
    fun `alternar un favorito lo quita`() {
        every { prefs.favoritosDe(3) } returns setOf(1, 4)
        val vm = FavoritosViewModel(app, prefs)
        vm.cargar(3)

        vm.alternar(1)

        assertEquals(setOf(4), vm.favoritos.value)
        verify(exactly = 1) { prefs.guardar(3, setOf(4)) }
    }

    @Test
    fun `alternar sin usuario cargado no guarda nada`() {
        val vm = FavoritosViewModel(app, prefs)

        vm.alternar(4)

        assertTrue(vm.favoritos.value.isEmpty())
        verify(exactly = 0) { prefs.guardar(any(), any()) }
    }
}

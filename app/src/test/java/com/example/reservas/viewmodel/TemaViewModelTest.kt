// PRUEBAS UNITARIAS de TemaViewModel. Las preferencias del teléfono se reemplazan por un mock (MockK).
package com.example.reservas.viewmodel

import android.app.Application
import com.example.reservas.model.ModoTema
import com.example.reservas.model.TamanoTexto
import com.example.reservas.util.PreferenciasTema
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class TemaViewModelTest {

    private val app = mockk<Application>(relaxed = true)
    private val prefs = mockk<PreferenciasTema>(relaxed = true)

    // Valores guardados por defecto; cada prueba cambia solo el que le interesa
    @Before
    fun setUp() {
        every { prefs.modoGuardado() } returns ModoTema.AUTOMATICO
        every { prefs.tamanoGuardado() } returns TamanoTexto.NORMAL
        every { prefs.animacionesReducidas() } returns false
    }

    @Test
    fun `parte con el tamano de texto guardado`() {
        every { prefs.tamanoGuardado() } returns TamanoTexto.GRANDE

        val vm = TemaViewModel(app, prefs)

        assertEquals(TamanoTexto.GRANDE, vm.tamano.value)
    }

    @Test
    fun `elegirTamano cambia el estado y lo guarda`() {
        val vm = TemaViewModel(app, prefs)

        vm.elegirTamano(TamanoTexto.MUY_GRANDE)

        assertEquals(TamanoTexto.MUY_GRANDE, vm.tamano.value)
        verify(exactly = 1) { prefs.guardarTamano(TamanoTexto.MUY_GRANDE) }
    }

    @Test
    fun `parte con la preferencia de animaciones guardada`() {
        every { prefs.animacionesReducidas() } returns true

        val vm = TemaViewModel(app, prefs)

        assertTrue(vm.animacionesReducidas.value)
    }

    @Test
    fun `cambiarAnimacionesReducidas cambia el estado y lo guarda`() {
        val vm = TemaViewModel(app, prefs)
        assertFalse(vm.animacionesReducidas.value)

        vm.cambiarAnimacionesReducidas(true)

        assertTrue(vm.animacionesReducidas.value)
        verify(exactly = 1) { prefs.guardarAnimacionesReducidas(true) }
    }

    @Test
    fun `parte con el tema que quedo guardado en el telefono`() {
        every { prefs.modoGuardado() } returns ModoTema.OSCURO

        val vm = TemaViewModel(app, prefs)

        assertEquals(ModoTema.OSCURO, vm.modo.value)
    }

    @Test
    fun `elegir cambia el estado y lo guarda`() {
        every { prefs.modoGuardado() } returns ModoTema.AUTOMATICO
        val vm = TemaViewModel(app, prefs)

        vm.elegir(ModoTema.CLARO)

        assertEquals(ModoTema.CLARO, vm.modo.value)
        verify(exactly = 1) { prefs.guardar(ModoTema.CLARO) }
    }

    @Test
    fun `elegir varias veces deja el ultimo tema`() {
        every { prefs.modoGuardado() } returns ModoTema.AUTOMATICO
        val vm = TemaViewModel(app, prefs)

        vm.elegir(ModoTema.OSCURO)
        vm.elegir(ModoTema.AUTOMATICO)

        assertEquals(ModoTema.AUTOMATICO, vm.modo.value)
        verify(exactly = 1) { prefs.guardar(ModoTema.OSCURO) }
        verify(exactly = 1) { prefs.guardar(ModoTema.AUTOMATICO) }
    }
}

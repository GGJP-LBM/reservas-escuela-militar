// ViewModel del tema visual: expone el modo elegido (claro, oscuro o automático) y lo guarda en el teléfono.
// MainActivity lo observa para dibujar toda la app con el tema correcto.
package com.example.reservas.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.reservas.model.ModoTema
import com.example.reservas.util.PreferenciasTema
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TemaViewModel(
    app: Application,
    // Se recibe por constructor para reemplazarlo por un mock en las pruebas unitarias
    private val prefs: PreferenciasTema
) : AndroidViewModel(app) {

    // Constructor que usa la app real (lo encuentra viewModel() en MainActivity)
    constructor(app: Application) : this(app, PreferenciasTema(app))

    // Parte con lo que quedó guardado la última vez
    private val _modo = MutableStateFlow(prefs.modoGuardado())
    val modo: StateFlow<ModoTema> = _modo.asStateFlow()

    fun elegir(nuevo: ModoTema) {
        prefs.guardar(nuevo)
        _modo.value = nuevo
    }
}

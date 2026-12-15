// ViewModel de los recintos favoritos del usuario conectado. Los guarda en el teléfono.
package com.example.reservas.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.reservas.util.PreferenciasFavoritos
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FavoritosViewModel(
    app: Application,
    // Se recibe por constructor para reemplazarlo por un mock en las pruebas unitarias
    private val prefs: PreferenciasFavoritos
) : AndroidViewModel(app) {

    // Constructor que usa la app real (lo encuentra viewModel() en la pantalla)
    constructor(app: Application) : this(app, PreferenciasFavoritos(app))

    // Usuario cuyos favoritos están cargados (null mientras no hay sesión)
    private var usuarioId: Int? = null

    private val _favoritos = MutableStateFlow<Set<Int>>(emptySet())
    val favoritos: StateFlow<Set<Int>> = _favoritos.asStateFlow()

    // Carga los favoritos del usuario que inició sesión
    fun cargar(idUsuario: Int) {
        usuarioId = idUsuario
        _favoritos.value = prefs.favoritosDe(idUsuario)
    }

    // Marca el recinto como favorito, o lo desmarca si ya lo era
    fun alternar(recintoId: Int) {
        val id = usuarioId ?: return
        val actuales = _favoritos.value
        val nuevos = if (recintoId in actuales) actuales - recintoId else actuales + recintoId
        prefs.guardar(id, nuevos)
        _favoritos.value = nuevos
    }
}

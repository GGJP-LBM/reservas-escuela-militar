// RESPONSABLE: Bastián Henríquez
// ViewModel de recintos: expone la lista de recintos como StateFlow para que la UI se actualice sola.
package com.example.reservas.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.reservas.ReservasApp
import com.example.reservas.model.Recinto
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class RecintoViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = (app as ReservasApp).repository

    val recintos: StateFlow<List<Recinto>> = repo.recintos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

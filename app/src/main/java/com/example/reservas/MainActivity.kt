// RESPONSABLE: Bastián Henríquez
// Punto de entrada de la app. Reemplaza el MainActivity.kt que crea Android Studio.
package com.example.reservas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.reservas.navigation.AppNavigation
import com.example.reservas.ui.theme.ReservasTheme
import com.example.reservas.viewmodel.AuthViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ReservasTheme {
                // Este ViewModel vive mientras viva la Activity, así la sesión se comparte entre pantallas
                val authVm: AuthViewModel = viewModel()
                AppNavigation(authVm)
            }
        }
    }
}

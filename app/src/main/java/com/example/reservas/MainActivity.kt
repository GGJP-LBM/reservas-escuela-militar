// RESPONSABLE: Bastián Henríquez
// Punto de entrada de la app. Reemplaza el MainActivity.kt que crea Android Studio.
package com.example.reservas

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.reservas.navigation.AppNavigation
import com.example.reservas.ui.theme.ReservasTheme
import com.example.reservas.viewmodel.AuthViewModel
import com.example.reservas.viewmodel.TemaViewModel

// FragmentActivity (en vez de ComponentActivity) porque BiometricPrompt la necesita para la huella.
// Sigue funcionando igual con setContent, porque FragmentActivity hereda de ComponentActivity.
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Tema elegido en el perfil (claro, oscuro o automático). Vive mientras viva la Activity,
            // así al cambiarlo se vuelve a dibujar toda la app al instante.
            val temaVm: TemaViewModel = viewModel()
            val modoTema by temaVm.modo.collectAsState()
            val tamanoTexto by temaVm.tamano.collectAsState()

            ReservasTheme(darkTheme = modoTema.usaOscuro(isSystemInDarkTheme())) {
                // Tamaño del texto: se multiplica la escala de letra del teléfono por el factor elegido.
                // Como todos los textos usan "sp", cambian de tamaño en toda la app a la vez.
                val densidad = LocalDensity.current
                val densidadConTexto = Density(densidad.density, densidad.fontScale * tamanoTexto.factor)
                CompositionLocalProvider(LocalDensity provides densidadConTexto) {
                    // Este ViewModel vive mientras viva la Activity, así la sesión se comparte entre pantallas
                    val authVm: AuthViewModel = viewModel()
                    AppNavigation(authVm, temaVm)
                }
            }
        }
    }
}

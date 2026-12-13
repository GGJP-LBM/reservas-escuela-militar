// RESPONSABLE: Bastián Henríquez
// Mapa de navegación de la app: cada "route" es una pantalla. Las transiciones son animadas.
package com.example.reservas.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.reservas.ui.screens.AdminScreen
import com.example.reservas.ui.screens.DetalleRecintoScreen
import com.example.reservas.ui.screens.EditarPerfilScreen
import com.example.reservas.ui.screens.GestionRecintosScreen
import com.example.reservas.ui.screens.LoginScreen
import com.example.reservas.ui.screens.MisReservasScreen
import com.example.reservas.ui.screens.NuevaReservaScreen
import com.example.reservas.ui.screens.PerfilScreen
import com.example.reservas.ui.screens.RecintosScreen
import com.example.reservas.ui.screens.RecuperarClaveScreen
import com.example.reservas.ui.screens.RegistroScreen
import com.example.reservas.viewmodel.AuthViewModel

@Composable
fun AppNavigation(authVm: AuthViewModel) {
    val nav = rememberNavController()

    NavHost(
        navController = nav,
        startDestination = "login",
        // Animaciones al avanzar y retroceder entre pantallas
        enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn() },
        exitTransition = { slideOutHorizontally(targetOffsetX = { -it / 3 }) + fadeOut() },
        popEnterTransition = { slideInHorizontally(initialOffsetX = { -it / 3 }) + fadeIn() },
        popExitTransition = { slideOutHorizontally(targetOffsetX = { it }) + fadeOut() }
    ) {
        composable("login") {
            LoginScreen(
                authVm = authVm,
                onRegistro = { nav.navigate("registro") },
                onRecuperar = { nav.navigate("recuperar") },
                onLoginOk = {
                    nav.navigate("recintos") { popUpTo("login") { inclusive = true } }
                }
            )
        }

        composable("registro") {
            RegistroScreen(authVm = authVm, onVolver = { nav.popBackStack() })
        }

        composable("recuperar") {
            RecuperarClaveScreen(authVm = authVm, onVolver = { nav.popBackStack() })
        }

        composable("recintos") {
            RecintosScreen(
                authVm = authVm,
                onDetalle = { id -> nav.navigate("detalle/$id") },
                onMisReservas = { nav.navigate("misReservas") },
                onPerfil = { nav.navigate("perfil") },
                onAdmin = { nav.navigate("admin") },
                onGestionRecintos = { nav.navigate("gestionRecintos") },
                onAgenda = { nav.navigate("agenda") },
                onSalir = {
                    authVm.cerrarSesion()
                    nav.navigate("login") { popUpTo("recintos") { inclusive = true } }
                }
            )
        }

        composable(
            route = "detalle/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entrada ->
            val id = entrada.arguments?.getInt("id") ?: 0
            DetalleRecintoScreen(
                recintoId = id,
                onReservar = { nav.navigate("nuevaReserva/$id") },
                onVolver = { nav.popBackStack() }
            )
        }

        composable(
            route = "nuevaReserva/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entrada ->
            val id = entrada.arguments?.getInt("id") ?: 0
            NuevaReservaScreen(
                authVm = authVm,
                recintoId = id,
                onVolver = { nav.popBackStack() }
            )
        }

        // Editar una reserva pendiente: se necesita el id de la reserva y el del recinto
        composable(
            route = "editarReserva/{reservaId}/{recintoId}",
            arguments = listOf(
                navArgument("reservaId") { type = NavType.IntType },
                navArgument("recintoId") { type = NavType.IntType }
            )
        ) { entrada ->
            val reservaId = entrada.arguments?.getInt("reservaId") ?: 0
            val recintoId = entrada.arguments?.getInt("recintoId") ?: 0
            NuevaReservaScreen(
                authVm = authVm,
                recintoId = recintoId,
                reservaId = reservaId,
                onVolver = { nav.popBackStack() }
            )
        }

        composable("misReservas") {
            MisReservasScreen(
                authVm = authVm,
                onEditar = { reservaId, recintoId -> nav.navigate("editarReserva/$reservaId/$recintoId") },
                onVolver = { nav.popBackStack() }
            )
        }

        composable("admin") {
            AdminScreen(onVolver = { nav.popBackStack() })
        }

        // Agenda de solo lectura (encargado de rama): reutiliza la pantalla del administrador sin botones
        composable("agenda") {
            AdminScreen(onVolver = { nav.popBackStack() }, soloLectura = true)
        }

        composable("gestionRecintos") {
            GestionRecintosScreen(onVolver = { nav.popBackStack() })
        }

        composable("perfil") {
            PerfilScreen(
                authVm = authVm,
                onEditar = { nav.navigate("editarPerfil") },
                onVolver = { nav.popBackStack() }
            )
        }

        composable("editarPerfil") {
            EditarPerfilScreen(authVm = authVm, onVolver = { nav.popBackStack() })
        }
    }
}

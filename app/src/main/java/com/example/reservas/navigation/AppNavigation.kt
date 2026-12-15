// RESPONSABLE: Bastián Henríquez
// Mapa de navegación de la app: cada "route" es una pantalla. Las transiciones son animadas.
package com.example.reservas.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.reservas.model.Rol
import com.example.reservas.model.rolActual
import com.example.reservas.ui.screens.AdminScreen
import com.example.reservas.ui.screens.ConfigAparienciaScreen
import com.example.reservas.ui.screens.ConfigCuentaScreen
import com.example.reservas.ui.screens.ConfigSeguridadScreen
import com.example.reservas.ui.screens.ConfiguracionScreen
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
import com.example.reservas.viewmodel.TemaViewModel

@Composable
fun AppNavigation(authVm: AuthViewModel, temaVm: TemaViewModel) {
    val nav = rememberNavController()
    // Preferencia de Apariencia: si está activa, las pantallas cambian sin deslizarse
    val sinAnimaciones by temaVm.animacionesReducidas.collectAsState()

    // Cambio de pestaña en la barra inferior. popUpTo("recintos") deja siempre Recintos como base,
    // así no se acumulan pantallas repetidas y el botón Atrás vuelve a la lista de recintos.
    val irAPestana: (Pestana) -> Unit = { pestana ->
        nav.navigate(pestana.ruta) {
            popUpTo(Pestana.RECINTOS.ruta)
            launchSingleTop = true
        }
    }

    NavHost(
        navController = nav,
        startDestination = "login",
        // Animaciones al avanzar y retroceder entre pantallas
        enterTransition = {
            if (sinAnimaciones) EnterTransition.None else slideInHorizontally(initialOffsetX = { it }) + fadeIn()
        },
        exitTransition = {
            if (sinAnimaciones) ExitTransition.None else slideOutHorizontally(targetOffsetX = { -it / 3 }) + fadeOut()
        },
        popEnterTransition = {
            if (sinAnimaciones) EnterTransition.None else slideInHorizontally(initialOffsetX = { -it / 3 }) + fadeIn()
        },
        popExitTransition = {
            if (sinAnimaciones) ExitTransition.None else slideOutHorizontally(targetOffsetX = { it }) + fadeOut()
        }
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
                sinAnimaciones = sinAnimaciones,
                onDetalle = { id -> nav.navigate("detalle/$id") },
                alCambiarPestana = irAPestana,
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
                alCambiarPestana = irAPestana
            )
        }

        // Las tres rutas administrativas comprueban el rol al entrar (no basta con ocultar el botón del menú).
        // La protección real de los datos la hace el backend, que responde 403 si el rol no corresponde.
        composable("admin") {
            SoloConPermiso(authVm, permitido = { it.puedeResolverSolicitudes }, alDenegar = { nav.popBackStack() }) {
                AdminScreen(onVolver = { nav.popBackStack() })
            }
        }

        // Agenda de solo lectura (encargado de rama): reutiliza la pantalla del administrador sin botones
        composable("agenda") {
            SoloConPermiso(authVm, permitido = { it.puedeVerAgenda }, alDenegar = { nav.popBackStack() }) {
                AdminScreen(onVolver = { nav.popBackStack() }, soloLectura = true)
            }
        }

        composable("gestionRecintos") {
            SoloConPermiso(authVm, permitido = { it.puedeGestionarRecintos }, alDenegar = { nav.popBackStack() }) {
                GestionRecintosScreen(onVolver = { nav.popBackStack() })
            }
        }

        composable("perfil") {
            PerfilScreen(
                authVm = authVm,
                onEditar = { nav.navigate("editarPerfil") },
                onConfiguracion = { nav.navigate("configuracion") },
                alCambiarPestana = irAPestana
            )
        }

        // Configuración: un menú y una pantalla por sección
        composable("configuracion") {
            ConfiguracionScreen(
                onSeccion = { seccion -> nav.navigate(seccion.ruta) },
                onVolver = { nav.popBackStack() }
            )
        }

        composable(SeccionConfiguracion.APARIENCIA.ruta) {
            ConfigAparienciaScreen(temaVm = temaVm, onVolver = { nav.popBackStack() })
        }

        composable(SeccionConfiguracion.SEGURIDAD.ruta) {
            ConfigSeguridadScreen(
                authVm = authVm,
                onCambiarClave = { nav.navigate("editarPerfil") },
                onVolver = { nav.popBackStack() }
            )
        }

        composable(SeccionConfiguracion.CUENTA.ruta) {
            ConfigCuentaScreen(
                authVm = authVm,
                onEditar = { nav.navigate("editarPerfil") },
                onSalir = {
                    authVm.cerrarSesion()
                    nav.navigate("login") { popUpTo("recintos") { inclusive = true } }
                },
                onVolver = { nav.popBackStack() }
            )
        }

        composable("editarPerfil") {
            EditarPerfilScreen(authVm = authVm, onVolver = { nav.popBackStack() })
        }
    }
}

// Dibuja el contenido solo si el rol del usuario conectado tiene el permiso pedido.
// Si no lo tiene (o no hay sesión), vuelve a la pantalla anterior sin mostrar nada.
@Composable
private fun SoloConPermiso(
    authVm: AuthViewModel,
    permitido: (Rol) -> Boolean,
    alDenegar: () -> Unit,
    contenido: @Composable () -> Unit
) {
    val usuario by authVm.usuarioActual.collectAsState()
    val autorizado = usuario?.rolActual()?.let(permitido) == true
    if (autorizado) {
        contenido()
    } else {
        LaunchedEffect(Unit) { alDenegar() }
    }
}

package cl.esucar.repositorio.ui

import PantallasyComponentes.LoginScreen
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cl.esucar.repositorio.RepositorioViewModel

@Composable
fun AppNavigation(viewModel: RepositorioViewModel = viewModel()) {
    val navController = rememberNavController()

    val usuarioActual by viewModel.usuarioActual.collectAsState()
    val mensajeError by viewModel.mensajeError.collectAsState()
    val cargando by viewModel.cargando.collectAsState()

    // Si ya hay una sesión guardada (token), la app abre directo en su pantalla; si no, en el login
    val destinoInicial = remember {
        val u = viewModel.usuarioActual.value
        when {
            u == null -> "login"
            u.rol == "DOCENTE" -> "docente_app"
            else -> "estudiante_app"
        }
    }

    NavHost(navController = navController, startDestination = destinoInicial) {

        composable("login") {
            LoginScreen(
                onLoginClick = { user, pass -> viewModel.verificarLogin(user, pass) },
                onRegisterClick = { user, nombre, pass, rol -> viewModel.registrarUsuario(user, nombre, pass, rol) },
                onModeChange = { viewModel.limpiarError() },
                errorMessage = mensajeError,
                cargando = cargando
            )

            LaunchedEffect(usuarioActual) {
                val u = usuarioActual
                if (u != null) {
                    val destino = if (u.rol == "DOCENTE") "docente_app" else "estudiante_app"
                    navController.navigate(destino) {
                        popUpTo("login") { inclusive = true }
                    }
                }
            }
        }

        composable("estudiante_app") {
            if (usuarioActual == null) {
                // Navegación segura: sin sesión no se puede estar en esta pantalla
                LaunchedEffect(Unit) { navController.navigate("login") { popUpTo(0) } }
            } else {
                RepositorioApp(
                    viewModel = viewModel,
                    rolDocente = false,
                    onLogout = { viewModel.cerrarSesion() }
                )
            }
        }

        composable("docente_app") {
            if (usuarioActual == null) {
                LaunchedEffect(Unit) { navController.navigate("login") { popUpTo(0) } }
            } else {
                RepositorioApp(
                    viewModel = viewModel,
                    rolDocente = true,
                    onLogout = { viewModel.cerrarSesion() }
                )
            }
        }
    }
}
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
    // 1. Creamos el NavController exigido por la pauta
    val navController = rememberNavController()

    // 2. Observamos quién está conectado y si hay errores
    val usuarioActual by viewModel.usuarioActual.collectAsState()
    val mensajeError by viewModel.mensajeError.collectAsState()

    // 3. Definimos las rutas
    NavHost(navController = navController, startDestination = "login") {

        // RUTA A: PANTALLA DE LOGIN
        composable("login") {
            LoginScreen(
                onLoginClick = { user, pass -> viewModel.verificarLogin(user, pass) },
                onRegisterClick = { user, pass, rol -> viewModel.registrarUsuario(user, pass, rol) },
                errorMessage = mensajeError
            )

            // Efecto que "escucha" si el ViewModel logró iniciar sesión
            LaunchedEffect(usuarioActual) {
                if (usuarioActual != null) {
                    // Redirecciona según corresponda al tipo de usuario
                    if (usuarioActual!!.rol == "DOCENTE") {
                        navController.navigate("docente_app") {
                            popUpTo("login") { inclusive = true } // Evita volver al login con el botón 'Atrás'
                        }
                    } else {
                        navController.navigate("estudiante_app") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                }
            }
        }

        // RUTA B: APP MODO ESTUDIANTE
        composable("estudiante_app") {
            // Llamamos a tu contenedor principal, forzando el rol estudiante
            RepositorioApp(viewModel = viewModel, rolDocente = false, onLogout = {
                viewModel.cerrarSesion()
                navController.navigate("login") { popUpTo(0) }
            })
        }

        // RUTA C: APP MODO DOCENTE
        composable("docente_app") {
            // Llamamos a tu contenedor principal, forzando el rol docente
            RepositorioApp(viewModel = viewModel, rolDocente = true, onLogout = {
                viewModel.cerrarSesion()
                navController.navigate("login") { popUpTo(0) }
            })
        }
    }
}
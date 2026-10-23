package cl.esucar.repositorio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import PantallasyComponentes.createNotificationChannel
import cl.esucar.repositorio.ui.AppNavigation
import cl.esucar.repositorio.ui.EsucarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createNotificationChannel(this)
        setContent {
            EsucarTheme {
                AppNavigation() // <-- Cambiamos RepositorioApp() por AppNavigation()
            }
        }
    }
}
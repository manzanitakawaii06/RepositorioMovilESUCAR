package PantallasyComponentes

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LoginScreen(
    onLoginClick: (String, String) -> Unit,
    onRegisterClick: (String, String, String) -> Unit,
    errorMessage: String? // Recibe los mensajes de error desde el ViewModel
) {
    // Estados locales para guardar lo que el usuario escribe
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isRegistering by remember { mutableStateOf(false) } // Cambia entre Login y Registro
    var selectedRole by remember { mutableStateOf("ESTUDIANTE") } // Por defecto

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (isRegistering) "Nuevo Usuario" else "Iniciar Sesión",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "ESUCAR Repositorio Institucional",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Nombre de usuario") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Si está en modo registro, mostramos las opciones de Rol
        if (isRegistering) {
            Text("Selecciona tu rol:", modifier = Modifier.align(Alignment.Start))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                RadioButton(
                    selected = selectedRole == "ESTUDIANTE",
                    onClick = { selectedRole = "ESTUDIANTE" }
                )
                Text("Estudiante")
                Spacer(modifier = Modifier.width(16.dp))
                RadioButton(
                    selected = selectedRole == "DOCENTE",
                    onClick = { selectedRole = "DOCENTE" }
                )
                Text("Docente")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Muestra mensaje de error (ej. "Contraseña incorrecta") si existe
        if (errorMessage != null) {
            Text(text = errorMessage, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(
            onClick = {
                if (isRegistering) {
                    onRegisterClick(username, password, selectedRole)
                } else {
                    onLoginClick(username, password)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium
        ) {
            Text(if (isRegistering) "Registrar y Entrar" else "Ingresar")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Botón para alternar entre iniciar sesión o crear cuenta
        TextButton(onClick = {
            isRegistering = !isRegistering
            // Limpiamos los campos al cambiar de modo
            username = ""
            password = ""
        }) {
            Text(if (isRegistering) "¿Ya tienes cuenta? Inicia sesión" else "¿No tienes cuenta? Regístrate aquí")
        }
    }
}
package PantallasyComponentes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.esucar.repositorio.ui.*

@Composable
fun PerfilScreen(
    isTeacher: Boolean,
    nombreCompleto: String,
    nombreUsuario: String,
    forceOffline: Boolean,
    onForceOfflineChange: (Boolean) -> Unit,
    downloadedCount: Int,
    reviewedCount: Int,
    totalCount: Int,
    lastSync: String,
    online: Boolean,
    onLogout: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
        Text("Perfil y configuración", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("Datos de tu cuenta y estado de la conexión.", color = Muted, fontSize = 13.sp)
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Border)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(52.dp).clip(CircleShape).background(Mint), contentAlignment = Alignment.Center) {
                        Icon(if (isTeacher) Icons.Default.School else Icons.Default.Person, contentDescription = null, tint = Forest, modifier = Modifier.size(27.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(nombreCompleto.ifBlank { "Usuario" }, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Ink)
                        Text("@$nombreUsuario · ${if (isTeacher) "Docente" else "Estudiante"}", fontSize = 12.sp, color = Muted)
                    }
                }
                HorizontalDivider(color = Border)
                Text(
                    if (isTeacher) "Puedes publicar materiales y responder las consultas de tus estudiantes."
                    else "Puedes revisar materiales, marcar tu avance y enviar consultas a tus docentes.",
                    color = Muted, fontSize = 12.sp, lineHeight = 17.sp
                )
            }
        }
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Border)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Text("Conectividad", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (online) Icons.Default.CloudDone else Icons.Default.CloudOff, contentDescription = null, tint = if (online) Forest else Color(0xFF9A4D16), modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(9.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(if (online) "Con conexión" else "Sin conexión", fontWeight = FontWeight.SemiBold, color = Ink, fontSize = 14.sp)
                        Text("Simula el modo avión para probar el acceso sin conexión.", fontSize = 11.sp, color = Muted)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Forzar modo sin conexión", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Ink)
                        Text("Bloquea sincronización, envío y respuesta de mensajes.", fontSize = 11.sp, color = Muted)
                    }
                    Switch(checked = forceOffline, onCheckedChange = onForceOfflineChange)
                }
            }
        }
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Border)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Datos guardados en este dispositivo", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
                InfoLine("Materiales disponibles", totalCount.toString())
                InfoLine("Materiales revisados", reviewedCount.toString())
                InfoLine("Recursos guardados offline", downloadedCount.toString())
                InfoLine("Última sincronización", lastSync)
            }
        }
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Mint)) {
            Row(Modifier.padding(15.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Default.Notifications, contentDescription = null, tint = Forest, modifier = Modifier.size(21.dp))
                Spacer(Modifier.width(9.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Notificaciones", color = ForestDark, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("El prototipo dispara avisos locales cuando se publica un material o se registra una respuesta. No usa un servidor push institucional.", color = ForestDark, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
        }
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
            Text("Cerrar sesión")
        }
        Text("MVP académico · Datos de ejemplo no oficiales · ESUCAR", color = Muted, fontSize = 11.sp)
        Spacer(Modifier.height(8.dp))
    }
}
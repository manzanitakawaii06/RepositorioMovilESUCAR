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
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.esucar.repositorio.data.Asignatura
import cl.esucar.repositorio.data.ConsultaDocente
import cl.esucar.repositorio.data.MaterialEstudio
import cl.esucar.repositorio.ui.*

@Composable
fun InicioScreen(
    isTeacher: Boolean,
    nombre: String,
    subjects: List<Asignatura>,
    materials: List<MaterialEstudio>,
    consultas: List<ConsultaDocente>,
    readIds: Set<String>,
    downloadedIds: Set<String>,
    lastSync: String,
    online: Boolean,
    sincronizando: Boolean,
    onOpenMaterial: (MaterialEstudio) -> Unit,
    onDownloadMaterial: (MaterialEstudio) -> Unit,
    onSync: () -> Unit,
    onGoMaterials: (String) -> Unit,
    onGoConsultas: () -> Unit
) {
    val reviewed = readIds.count { id -> materials.any { it.id == id } }
    val progress = if (materials.isEmpty()) 0f else reviewed.toFloat() / materials.size
    val nextMaterial = materials.firstOrNull { !readIds.contains(it.id) }
    val primerNombre = nombre.trim().substringBefore(" ").ifBlank { "" }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(if (isTeacher) "GESTIÓN ACADÉMICA" else "ESUCAR REPOSITORIO MÓVIL INSTITUCIONAL", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
            Text(
                if (isTeacher) "Panel de asignatura" else "Bienvenido de vuelta,\n¡Hola, $primerNombre!",
                fontSize = 25.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold, color = Ink
            )
            Text(
                if (isTeacher) "Publica recursos por unidad y responde las consultas de tus estudiantes."
                else "Aquí tienes tu avance y las asignaturas que tienes activas.",
                fontSize = 14.sp, lineHeight = 20.sp, color = Muted
            )
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = Forest),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                        Icon(if (isTeacher) Icons.Default.School else Icons.Default.Book, contentDescription = null, tint = Color.White, modifier = Modifier.size(25.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(if (isTeacher) "Resumen docente" else "Tu progreso de estudio", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        Text(if (isTeacher) "Materiales y mensajes" else "Avance en todos tus materiales", color = Color.White.copy(alpha = 0.78f), fontSize = 12.sp)
                    }
                    Box(Modifier.size(62.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { progress.coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxSize(),
                            color = Color(0xFFBDE5C9),
                            trackColor = Color.White.copy(alpha = 0.18f),
                            strokeWidth = 6.dp
                        )
                        Text("${(progress * 100).toInt()}%", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                    color = Color(0xFFBDE5C9),
                    trackColor = Color.White.copy(alpha = 0.18f)
                )
                Text(
                    if (isTeacher) "${materials.size} recursos publicados · ${consultas.count { !it.respondida }} consultas pendientes"
                    else "$reviewed de ${materials.size} materiales revisados",
                    color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp
                )
                if (isTeacher) {
                    Button(onClick = onGoConsultas, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Revisar mensajes")
                    }
                } else {
                    Button(onClick = onSync, enabled = !sincronizando, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                        if (sincronizando) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialThemeOnPrimary)
                            Spacer(Modifier.width(8.dp))
                            Text("Sincronizando...")
                        } else {
                            Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Sincronizar materiales")
                        }
                    }
                    Text("Última sincronización: $lastSync", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            StatCard(Modifier.weight(1f), materials.size.toString(), "Materiales", Icons.Default.LibraryBooks)
            StatCard(Modifier.weight(1f), downloadedIds.size.toString(), "Guardados offline", Icons.Default.Download)
            StatCard(Modifier.weight(1f), consultas.count { !it.respondida }.toString(), "Por responder", Icons.Default.ChatBubbleOutline)
        }

        if (!isTeacher) {
            SectionHeader("Continúa donde quedaste", "Siguiente material pendiente")
            if (nextMaterial != null) {
                MaterialCard(
                    material = nextMaterial,
                    unitTitle = subjects.flatMap { it.unidades }.firstOrNull { it.id == nextMaterial.idUnidad }?.titulo ?: "Unidad temática",
                    isRead = false,
                    isDownloaded = downloadedIds.contains(nextMaterial.id),
                    online = online,
                    isTeacher = false,
                    onOpen = { onOpenMaterial(nextMaterial) },
                    onDownload = { onDownloadMaterial(nextMaterial) }
                )
            } else if (materials.isEmpty()) {
                Text("Todavía no hay materiales publicados.", color = Muted, fontSize = 13.sp)
            } else {
                Text("¡Has revisado todos los materiales!", color = Forest, fontWeight = FontWeight.SemiBold)
            }
        }

        SectionHeader(if (isTeacher) "Accesos rápidos" else "Mis asignaturas", if (isTeacher) "Herramientas para la docencia" else "Explora los contenidos organizados por unidad")
        if (subjects.isEmpty()) {
            Text("No hay asignaturas cargadas. Presiona sincronizar con conexión al servidor.", color = Muted, fontSize = 13.sp)
        }
        subjects.forEach { subject ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Border)
            ) {
                Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(Mint), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.LibraryBooks, contentDescription = null, tint = Forest)
                    }
                    Spacer(Modifier.width(12.dp))
                    val courseMaterials = materials.filter { it.codigoAsignatura == subject.codigo }
                    val courseReviewed = courseMaterials.count { readIds.contains(it.id) }
                    val courseProgress = if (courseMaterials.isEmpty()) 0f else courseReviewed.toFloat() / courseMaterials.size
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(subject.nombre, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Ink, lineHeight = 18.sp)
                        Text("${subject.codigo} · ${subject.docente}", color = Muted, fontSize = 10.sp)
                        LinearProgressIndicator(progress = { courseProgress }, modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape), color = Forest, trackColor = Border)
                        Text("$courseReviewed/${courseMaterials.size} materiales · ${(courseProgress * 100).toInt()}% completado", color = Muted, fontSize = 10.sp)
                    }
                    TextButton(onClick = { onGoMaterials(subject.codigo) }) { Text("Ver") }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

private val MaterialThemeOnPrimary = Color.White

@Composable
private fun StatCard(modifier: Modifier = Modifier, value: String, label: String, icon: ImageVector) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(17.dp), border = BorderStroke(1.dp, Border)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Icon(icon, contentDescription = null, tint = Forest, modifier = Modifier.size(20.dp))
            Text(value, color = Ink, fontWeight = FontWeight.Bold, fontSize = 23.sp)
            Text(label, color = Muted, fontSize = 10.sp, lineHeight = 13.sp, maxLines = 2)
        }
    }
}
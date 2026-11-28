package PantallasyComponentes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.esucar.repositorio.data.Asignatura
import cl.esucar.repositorio.data.ConsultaDocente
import cl.esucar.repositorio.data.MaterialEstudio
import cl.esucar.repositorio.ui.*

@Composable
fun ConsultasScreen(
    isTeacher: Boolean,
    subjects: List<Asignatura>,
    materials: List<MaterialEstudio>,
    consultas: List<ConsultaDocente>,
    online: Boolean,
    ocupado: Boolean,
    onNewConsulta: () -> Unit,
    onReply: (ConsultaDocente, String) -> Unit
) {
    val drafts = remember { mutableStateMapOf<String, String>() }
    val ordered = consultas.sortedByDescending { it.id.toIntOrNull() ?: 0 }
    val grouped = ordered.groupBy { it.codigoAsignatura to it.idUnidad }
    val pendingCount = consultas.count { !it.respondida }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(if (isTeacher) "Bandeja de mensajes" else "Mensajes", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text(
            if (isTeacher) "Consultas agrupadas por asignatura y unidad. Responde las dudas vinculadas a cada recurso."
            else "Aquí encontrarás tus consultas y las respuestas de tus docentes, organizadas por asignatura y unidad.",
            color = Muted, fontSize = 13.sp, lineHeight = 19.sp
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            MessageSummaryCard(Modifier.weight(1f), consultas.size.toString(), "Total de consultas", Ink, Color.White)
            MessageSummaryCard(Modifier.weight(1f), pendingCount.toString(), "Sin responder", PendingRed, PendingTint)
            MessageSummaryCard(Modifier.weight(1f), consultas.count { it.respondida }.toString(), "Respondidas", SuccessGreen, Color(0xFFE8F6EE))
        }
        if (!isTeacher) {
            Button(onClick = onNewConsulta, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = BrandBlue)) {
                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Nueva consulta al docente")
            }
        }
        if (!online) {
            Surface(color = Color(0xFFFFE9D7), shape = RoundedCornerShape(10.dp)) {
                Row(Modifier.fillMaxWidth().padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CloudOff, contentDescription = null, tint = Color(0xFF9A4D16), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sin conexión: puedes revisar los mensajes guardados, pero no enviar ni responder.", color = Color(0xFF7F4014), fontSize = 12.sp)
                }
            }
        }
        if (ordered.isEmpty()) {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, Border)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, tint = Muted, modifier = Modifier.size(28.dp))
                    Text("Todavía no hay consultas registradas", fontWeight = FontWeight.SemiBold, color = Ink)
                    Text(
                        if (isTeacher) "Cuando un estudiante envíe una duda, aparecerá en esta bandeja."
                        else "Cuando envíes una duda, aparecerá en esta bandeja.",
                        color = Muted, fontSize = 12.sp
                    )
                }
            }
        }
        grouped.forEach { (groupKey, groupQueries) ->
            val subject = subjects.firstOrNull { it.codigo == groupKey.first }
            val unit = subject?.unidades?.firstOrNull { it.id == groupKey.second }
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                SectionHeader(subject?.nombre ?: groupKey.first, unit?.titulo ?: "Unidad temática")
                groupQueries.forEach { consulta ->
                    val material = materials.firstOrNull { it.id == consulta.idMaterial }
                    val statusColor = if (consulta.respondida) SuccessGreen else PendingRed
                    val statusBackground = if (consulta.respondida) Color(0xFFE8F6EE) else PendingTint
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.5.dp, if (consulta.respondida) Color(0xFF9AD5B4) else Color(0xFFF0A5A0))
                    ) {
                        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Row(verticalAlignment = Alignment.Top) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(consulta.asunto, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Ink, lineHeight = 19.sp)
                                    Text("${consulta.codigoAsignatura} · ${unit?.titulo ?: "Unidad"}", fontSize = 11.sp, color = Muted)
                                }
                                Surface(color = statusBackground, shape = RoundedCornerShape(7.dp)) {
                                    Row(Modifier.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        if (consulta.respondida) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = statusColor, modifier = Modifier.size(13.dp))
                                        Text(if (consulta.respondida) "Respondida" else "Sin responder", color = statusColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Text("Emisor: ${consulta.emisor}", fontSize = 11.sp, color = Ink, fontWeight = FontWeight.SemiBold)
                            Text("${consulta.fechaHora} · Receptor: ${consulta.receptor}", fontSize = 10.sp, color = Muted)
                            Surface(color = Color(0xFFF3F6FA), shape = RoundedCornerShape(8.dp)) {
                                Column(Modifier.fillMaxWidth().padding(9.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("Recurso vinculado", fontSize = 10.sp, color = Muted, fontWeight = FontWeight.SemiBold)
                                    Text(material?.titulo ?: "Consulta general de la unidad", fontSize = 11.sp, color = BrandBlue, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            Text(consulta.contenido, fontSize = 13.sp, lineHeight = 19.sp, color = Ink)
                            if (consulta.respondida && !consulta.respuesta.isNullOrBlank()) {
                                HorizontalDivider(color = Border)
                                Row(verticalAlignment = Alignment.Top) {
                                    Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(7.dp))
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("Respuesta docente", color = SuccessGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Text(consulta.respuesta ?: "", color = Ink, fontSize = 13.sp, lineHeight = 19.sp)
                                        if (!consulta.fechaRespuesta.isNullOrBlank()) Text(consulta.fechaRespuesta, color = Muted, fontSize = 10.sp)
                                    }
                                }
                            } else if (isTeacher) {
                                OutlinedTextField(
                                    value = drafts[consulta.id] ?: "",
                                    onValueChange = { if (it.length <= 2000) drafts[consulta.id] = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Escribe una respuesta") },
                                    minLines = 2,
                                    shape = RoundedCornerShape(12.dp),
                                    enabled = !ocupado
                                )
                                Button(
                                    onClick = {
                                        val text = drafts[consulta.id].orEmpty().trim()
                                        if (text.isNotBlank()) onReply(consulta, text)
                                    },
                                    enabled = online && !ocupado && !drafts[consulta.id].isNullOrBlank(),
                                    modifier = Modifier.align(Alignment.End),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = BrandBlue)
                                ) {
                                    Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (ocupado) "Enviando..." else "Responder")
                                }
                            } else {
                                Text("Esta consulta está a la espera de una respuesta del docente.", color = PendingRed, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun MessageSummaryCard(modifier: Modifier, value: String, label: String, foreground: Color, background: Color) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = background), shape = RoundedCornerShape(15.dp), border = BorderStroke(1.dp, if (label == "Sin responder") Color(0xFFF0C2BE) else Border)) {
        Column(Modifier.fillMaxWidth().padding(11.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(value, color = foreground, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text(label, color = foreground, fontSize = 10.sp, lineHeight = 13.sp)
        }
    }
}
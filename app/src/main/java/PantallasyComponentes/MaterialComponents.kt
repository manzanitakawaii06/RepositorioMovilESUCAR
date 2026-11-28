package PantallasyComponentes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.esucar.repositorio.data.MaterialEstudio
import cl.esucar.repositorio.ui.*
import cl.esucar.repositorio.data.TipoMaterial

@Composable
fun MaterialCard(
    material: MaterialEstudio,
    unitTitle: String,
    isRead: Boolean,
    isDownloaded: Boolean,
    online: Boolean,
    isTeacher: Boolean,
    onOpen: () -> Unit,
    onDownload: () -> Unit,
    onMarkRead: (() -> Unit)? = null,
    onAsk: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Border)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(Mint), contentAlignment = Alignment.Center) {
                    Icon(iconForType(material.tipo), contentDescription = null, tint = Forest, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(material.titulo, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Ink, lineHeight = 19.sp)
                    Text(material.tipo.etiqueta, fontSize = 11.sp, color = Muted)
                }
                if (isRead) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Revisado", tint = Forest, modifier = Modifier.size(21.dp))
                }
            }
            Text(material.resumen, fontSize = 12.sp, lineHeight = 17.sp, color = Muted)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                SmallStatus(text = if (isRead) "Revisado" else "Pendiente", good = isRead)
                if (isDownloaded) SmallStatus(text = "Guardado offline", good = true)
                if (isTeacher) SmallStatus(text = "${material.codigoAsignatura} · ${unitTitle.take(18)}", good = false)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onOpen, enabled = online || isDownloaded, modifier = Modifier.weight(1f)) {
                    Text(if (online || isDownloaded) "Abrir material" else "Sin conexión", fontSize = 11.sp)
                }
                if (!isDownloaded) {
                    OutlinedButton(onClick = onDownload, enabled = online, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Guardar offline", fontSize = 10.sp, maxLines = 1)
                    }
                } else {
                    Surface(color = Mint, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                        Text("Disponible offline", modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp), color = Forest, fontSize = 10.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
            }
            if (onMarkRead != null && !isRead) {
                Button(
                    onClick = onMarkRead,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Forest)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Marcar como Estudiado")
                }
            }
            if (onAsk != null) {
                OutlinedButton(
                    onClick = onAsk,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = BrandBlue),
                    border = BorderStroke(1.dp, BrandBlue)
                ) {
                    Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Consultar al docente")
                }
            }
        }
    }
}

@Composable
private fun SmallStatus(text: String, good: Boolean) {
    Surface(color = if (good) Mint else Color(0xFFF0F2EF), shape = RoundedCornerShape(6.dp)) {
        Text(text, modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp), color = if (good) Forest else Muted, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun MaterialDetailDialog(
    material: MaterialEstudio,
    isRead: Boolean,
    isDownloaded: Boolean,
    online: Boolean,
    descargando: Boolean,
    esDocente: Boolean,
    allowAsk: Boolean,
    onDismiss: () -> Unit,
    onMarkRead: () -> Unit,
    onDownload: () -> Unit,
    onOpenPdf: () -> Unit,
    onAsk: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(material.titulo, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("${material.tipo.etiqueta} · ${material.fechaPublicacion}", fontSize = 11.sp, color = Muted)
            }
        },
        text = {
            Column(Modifier.fillMaxWidth().height(360.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(material.resumen, color = Forest, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                HorizontalDivider(color = Border)
                Text(material.contenido, fontSize = 14.sp, lineHeight = 22.sp, color = Ink)
                HorizontalDivider(color = Border)
                if (material.tieneArchivo) {
                    if (isDownloaded) {
                        Button(onClick = onOpenPdf, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(11.dp)) {
                            Icon(Icons.Default.LibraryBooks, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Abrir PDF (disponible sin conexión)")
                        }
                    } else {
                        OutlinedButton(
                            onClick = onDownload,
                            enabled = online && !descargando,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(11.dp)
                        ) {
                            if (descargando) {
                                CircularProgressIndicator(modifier = Modifier.size(17.dp), strokeWidth = 2.dp, color = Forest)
                                Spacer(Modifier.width(6.dp))
                                Text("Descargando...")
                            } else {
                                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Descargar PDF para uso sin conexión")
                            }
                        }
                    }
                }
                if (allowAsk) {
                    OutlinedButton(onClick = onAsk, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(11.dp)) {
                        Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Consultar al docente sobre este recurso")
                    }
                }
            }
        },
        confirmButton = {
            if (esDocente) {
                TextButton(onClick = onDismiss) { Text("Cerrar") }
            } else {
                Button(onClick = onMarkRead, shape = RoundedCornerShape(10.dp)) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isRead) "Ya estudiado" else "Marcar como estudiado")
                }
            }
        },
        dismissButton = if (esDocente) null else ({ TextButton(onClick = onDismiss) { Text("Cerrar") } }),
        containerColor = Color.White
    )
}

private fun iconForType(type: TipoMaterial): ImageVector = when (type) {
    TipoMaterial.GUIA -> Icons.Default.Book
    TipoMaterial.LECTURA -> Icons.Default.LibraryBooks
    TipoMaterial.PRESENTACION -> Icons.Default.School
    TipoMaterial.VIDEO -> Icons.Default.VideoLibrary
}
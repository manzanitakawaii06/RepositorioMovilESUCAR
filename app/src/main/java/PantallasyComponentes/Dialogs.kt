package PantallasyComponentes

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.esucar.repositorio.data.Asignatura
import cl.esucar.repositorio.data.MaterialEstudio
import cl.esucar.repositorio.data.TipoMaterial
import cl.esucar.repositorio.ui.*

@Composable
fun InfoLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
        Text(label, color = Muted, fontSize = 12.sp, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Text(value, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
    }
}

private fun nombreDeArchivo(context: Context, uri: Uri): String {
    var nombre = "material.pdf"
    try {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val i = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (i >= 0) nombre = cursor.getString(i) ?: nombre
            }
        }
    } catch (_: Exception) { }
    return nombre
}

@Composable
fun NuevoMaterialDialog(
    subjects: List<Asignatura>,
    initialSubjectCode: String,
    initialUnitId: String?,
    publicando: Boolean,
    errorExterno: String?,
    onDismiss: () -> Unit,
    onPublish: (titulo: String, tipo: String, idUnidad: String, resumen: String, archivo: Uri?) -> Unit
) {
    val context = LocalContext.current
    var titulo by remember { mutableStateOf("") }
    var resumen by remember { mutableStateOf("") }
    var selectedSubjectCode by remember { mutableStateOf(subjects.firstOrNull { it.codigo == initialSubjectCode }?.codigo ?: subjects.first().codigo) }
    var selectedUnitId by remember(initialSubjectCode, initialUnitId) { mutableStateOf(initialUnitId ?: (subjects.firstOrNull { it.codigo == initialSubjectCode }?.unidades?.first()?.id ?: subjects.first().unidades.first().id)) }
    var selectedType by remember { mutableStateOf(TipoMaterial.GUIA) }
    var archivoUri by remember { mutableStateOf<Uri?>(null) }
    var archivoNombre by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val subject = subjects.first { it.codigo == selectedSubjectCode }
    val unit = subject.unidades.firstOrNull { it.id == selectedUnitId } ?: subject.unidades.first()

    val selectorPdf = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            archivoUri = uri
            archivoNombre = nombreDeArchivo(context, uri)
            error = null
        }
    }

    AlertDialog(
        onDismissRequest = { if (!publicando) onDismiss() },
        title = { Text("Publicar material", fontWeight = FontWeight.Bold, color = Ink) },
        text = {
            Column(Modifier.fillMaxWidth().height(480.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("El PDF se sube al servidor y queda disponible para tus estudiantes en la unidad elegida.", color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
                OutlinedTextField(titulo, { titulo = it; error = null }, modifier = Modifier.fillMaxWidth(), label = { Text("Título del recurso") }, singleLine = true, shape = RoundedCornerShape(11.dp), enabled = !publicando)
                DropdownField("Asignatura", subject.nombre, subjects.map { it.codigo to it.nombre }, onSelect = {
                    selectedSubjectCode = it
                    selectedUnitId = subjects.first { sub -> sub.codigo == it }.unidades.first().id
                })
                DropdownField("Unidad temática", unit.titulo, subject.unidades.map { it.id to it.titulo }, onSelect = { selectedUnitId = it })
                DropdownField("Tipo de material", selectedType.etiqueta, TipoMaterial.entries.map { it.name to it.etiqueta }, onSelect = { selectedType = TipoMaterial.desdeNombre(it) })
                OutlinedTextField(resumen, { resumen = it; error = null }, modifier = Modifier.fillMaxWidth(), label = { Text("Descripción breve (opcional)") }, minLines = 2, shape = RoundedCornerShape(11.dp), enabled = !publicando)
                OutlinedButton(
                    onClick = { selectorPdf.launch(arrayOf("application/pdf")) },
                    enabled = !publicando,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(11.dp)
                ) {
                    Icon(Icons.Default.AttachFile, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (archivoUri == null) "Seleccionar PDF" else "Cambiar PDF")
                }
                if (archivoUri != null) {
                    Text("Archivo: $archivoNombre", color = Forest, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                } else {
                    Text(
                        if (selectedType == TipoMaterial.VIDEO) "Para videos el archivo es opcional." else "Aún no seleccionaste ningún archivo (máximo 20 MB).",
                        color = Muted, fontSize = 11.sp
                    )
                }
                val mensajeError = error ?: errorExterno
                if (mensajeError != null) Text(mensajeError, color = Color(0xFFB3261E), fontSize = 12.sp)
            }
        },
        confirmButton = {
            Button(
                enabled = !publicando,
                onClick = {
                    val t = titulo.trim()
                    val r = resumen.trim()
                    when {
                        t.isBlank() -> error = "Escribe el título del recurso."
                        t.length > 150 -> error = "El título debe tener máximo 150 caracteres."
                        r.length > 255 -> error = "La descripción debe tener máximo 255 caracteres."
                        archivoUri == null && selectedType != TipoMaterial.VIDEO -> error = "Selecciona un archivo PDF."
                        archivoUri != null && !archivoNombre.lowercase().endsWith(".pdf") -> error = "El archivo debe ser un PDF."
                        else -> {
                            error = null
                            onPublish(t, selectedType.name, unit.id, r, archivoUri)
                        }
                    }
                },
                shape = RoundedCornerShape(10.dp)
            ) {
                if (publicando) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("Subiendo...")
                } else {
                    Text("Publicar")
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !publicando) { Text("Cancelar") } },
        containerColor = Color.White
    )
}

@Composable
fun NuevaConsultaDialog(
    subjects: List<Asignatura>,
    materials: List<MaterialEstudio>,
    initialSubjectCode: String,
    initialUnitId: String?,
    initialMaterialId: String?,
    fixedContext: MaterialEstudio?,
    enviando: Boolean,
    errorExterno: String?,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String?, String, String) -> Unit
) {
    var selectedSubjectCode by remember(fixedContext?.id, initialSubjectCode) {
        mutableStateOf(fixedContext?.codigoAsignatura ?: (subjects.firstOrNull { it.codigo == initialSubjectCode }?.codigo ?: subjects.first().codigo))
    }
    var selectedUnitId by remember(fixedContext?.id, initialUnitId) {
        mutableStateOf(fixedContext?.idUnidad ?: initialUnitId ?: (subjects.firstOrNull { it.codigo == initialSubjectCode }?.unidades?.first()?.id ?: subjects.first().unidades.first().id))
    }
    var selectedMaterialId by remember(fixedContext?.id, initialMaterialId) {
        mutableStateOf(fixedContext?.id ?: initialMaterialId ?: "")
    }
    var asunto by remember(fixedContext?.id) {
        mutableStateOf(fixedContext?.let { "Consulta sobre: ${it.titulo}" } ?: "")
    }
    var contenido by remember(fixedContext?.id) { mutableStateOf("") }
    var error by remember(fixedContext?.id) { mutableStateOf<String?>(null) }
    val subject = subjects.firstOrNull { it.codigo == selectedSubjectCode } ?: subjects.first()
    val unit = subject.unidades.firstOrNull { it.id == selectedUnitId } ?: subject.unidades.first()
    val unitMaterials = materials.filter { it.codigoAsignatura == selectedSubjectCode && it.idUnidad == unit.id }
    val selectedMaterial = fixedContext ?: unitMaterials.firstOrNull { it.id == selectedMaterialId }
    val materialLabel = selectedMaterial?.titulo ?: "Sin recurso específico"

    AlertDialog(
        onDismissRequest = { if (!enviando) onDismiss() },
        title = { Text("Crear consulta", fontWeight = FontWeight.Bold, color = Ink) },
        text = {
            Column(Modifier.fillMaxWidth().height(465.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (fixedContext != null) {
                    Text("La consulta se enviará con el contexto del material seleccionado.", fontSize = 12.sp, color = Muted, lineHeight = 17.sp)
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F6FA)), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, Color(0xFFD5E0EF))) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            InfoLine("Docente receptor", subject.docente)
                            HorizontalDivider(color = Color(0xFFDDE5EF))
                            InfoLine("Asignatura", subject.nombre)
                            HorizontalDivider(color = Color(0xFFDDE5EF))
                            InfoLine("Unidad", unit.titulo)
                            HorizontalDivider(color = Color(0xFFDDE5EF))
                            InfoLine("Recurso", materialLabel)
                        }
                    }
                } else {
                    Text("Selecciona la asignatura y unidad para categorizar tu consulta.", fontSize = 12.sp, color = Muted)
                    DropdownField("Asignatura", subject.nombre, subjects.map { it.codigo to it.nombre }, onSelect = {
                        selectedSubjectCode = it
                        val nextSubject = subjects.first { sub -> sub.codigo == it }
                        selectedUnitId = nextSubject.unidades.first().id
                        selectedMaterialId = ""
                    })
                    DropdownField("Unidad temática", unit.titulo, subject.unidades.map { it.id to it.titulo }, onSelect = {
                        selectedUnitId = it
                        selectedMaterialId = ""
                    })
                    DropdownField("Material relacionado (opcional)", materialLabel, listOf("" to "Sin recurso específico") + unitMaterials.map { it.id to it.titulo }, onSelect = { selectedMaterialId = it })
                    InfoLine("Docente receptor", subject.docente)
                }
                OutlinedTextField(
                    value = asunto,
                    onValueChange = { asunto = it; error = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Asunto") },
                    singleLine = true,
                    shape = RoundedCornerShape(11.dp),
                    enabled = !enviando
                )
                OutlinedTextField(
                    value = contenido,
                    onValueChange = { contenido = it; error = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Escribe tu pregunta") },
                    minLines = 4,
                    shape = RoundedCornerShape(11.dp),
                    enabled = !enviando
                )
                val mensajeError = error ?: errorExterno
                if (mensajeError != null) Text(mensajeError, color = PendingRed, fontSize = 12.sp)
            }
        },
        confirmButton = {
            Button(
                enabled = !enviando,
                onClick = {
                    val a = asunto.trim()
                    val c = contenido.trim()
                    when {
                        a.isBlank() || c.isBlank() -> error = "Escribe un asunto y el contenido de tu consulta."
                        a.length > 150 -> error = "El asunto debe tener máximo 150 caracteres."
                        c.length > 2000 -> error = "La consulta debe tener máximo 2000 caracteres."
                        else -> {
                            error = null
                            onSubmit(
                                subject.codigo,
                                unit.id,
                                selectedMaterial?.id ?: selectedMaterialId.takeIf { it.isNotBlank() },
                                a,
                                c
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(10.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = BrandBlue)
            ) {
                if (enviando) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("Enviando...")
                } else {
                    Text("Enviar consulta")
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !enviando) { Text("Cancelar") } },
        containerColor = Color.White
    )
}

@Composable
private fun DropdownField(label: String, value: String, options: List<Pair<String, String>>, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, fontSize = 11.sp, color = Muted, fontWeight = FontWeight.SemiBold)
        Box {
            OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(11.dp)) {
                Text(value, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Start, maxLines = 2, overflow = TextOverflow.Ellipsis, fontSize = 12.sp)
                Text("⌄", fontSize = 16.sp, color = Forest)
            }
            androidx.compose.material3.DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { (key, title) ->
                    androidx.compose.material3.DropdownMenuItem(
                        text = { Text(title, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                        onClick = { onSelect(key); expanded = false }
                    )
                }
            }
        }
    }
}
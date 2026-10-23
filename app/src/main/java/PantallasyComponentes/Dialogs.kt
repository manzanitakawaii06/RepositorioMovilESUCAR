package PantallasyComponentes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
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

@Composable
fun NuevoMaterialDialog(subjects: List<Asignatura>, initialSubjectCode: String, initialUnitId: String?, onDismiss: () -> Unit, onPublish: (MaterialEstudio) -> Unit) {
    var titulo by remember { mutableStateOf("") }
    var resumen by remember { mutableStateOf("") }
    var contenido by remember { mutableStateOf("") }
    var selectedSubjectCode by remember { mutableStateOf(subjects.firstOrNull { it.codigo == initialSubjectCode }?.codigo ?: subjects.first().codigo) }
    var selectedUnitId by remember(initialSubjectCode, initialUnitId) { mutableStateOf(initialUnitId ?: (subjects.firstOrNull { it.codigo == initialSubjectCode }?.unidades?.first()?.id ?: subjects.first().unidades.first().id)) }
    var selectedType by remember { mutableStateOf(TipoMaterial.GUIA) }
    var error by remember { mutableStateOf<String?>(null) }
    val subject = subjects.first { it.codigo == selectedSubjectCode }
    val unit = subject.unidades.firstOrNull { it.id == selectedUnitId } ?: subject.unidades.first()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Publicar material", fontWeight = FontWeight.Bold, color = Ink) },
        text = {
            Column(Modifier.fillMaxWidth().height(480.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("El recurso quedará guardado en este prototipo y asociado a una unidad.", color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
                OutlinedTextField(titulo, { titulo = it; error = null }, modifier = Modifier.fillMaxWidth(), label = { Text("Título del recurso") }, singleLine = true, shape = RoundedCornerShape(11.dp))
                DropdownField("Asignatura", subject.nombre, subjects.map { it.codigo to it.nombre }, onSelect = {
                    selectedSubjectCode = it
                    selectedUnitId = subjects.first { sub -> sub.codigo == it }.unidades.first().id
                })
                DropdownField("Unidad temática", unit.titulo, subject.unidades.map { it.id to it.titulo }, onSelect = { selectedUnitId = it })
                DropdownField("Tipo de archivo", selectedType.etiqueta, TipoMaterial.entries.map { it.name to it.etiqueta }, onSelect = { selectedType = TipoMaterial.desdeNombre(it) })
                OutlinedTextField(resumen, { resumen = it; error = null }, modifier = Modifier.fillMaxWidth(), label = { Text("Descripción breve") }, minLines = 2, shape = RoundedCornerShape(11.dp))
                OutlinedTextField(contenido, { contenido = it; error = null }, modifier = Modifier.fillMaxWidth(), label = { Text("Contenido de demostración") }, minLines = 4, shape = RoundedCornerShape(11.dp))
                if (error != null) Text(error!!, color = Color(0xFFB3261E), fontSize = 12.sp)
            }
        },
        confirmButton = {
            Button(onClick = {
                if (titulo.isBlank() || resumen.isBlank() || contenido.isBlank()) {
                    error = "Completa el título, la descripción y el contenido."
                } else {
                    onPublish(
                        MaterialEstudio(
                            id = "DOC-${System.currentTimeMillis()}",
                            titulo = titulo.trim(),
                            tipo = selectedType,
                            codigoAsignatura = selectedSubjectCode,
                            idUnidad = selectedUnitId,
                            resumen = resumen.trim(),
                            contenido = contenido.trim(),
                            fechaPublicacion = currentDateTime(),
                            creadoPor = "Docente de demostración"
                        )
                    )
                }
            }, shape = RoundedCornerShape(10.dp)) { Text("Publicar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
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
        onDismissRequest = onDismiss,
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
                    shape = RoundedCornerShape(11.dp)
                )
                OutlinedTextField(
                    value = contenido,
                    onValueChange = { contenido = it; error = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Escribe tu pregunta") },
                    minLines = 4,
                    shape = RoundedCornerShape(11.dp)
                )
                if (error != null) Text(error!!, color = PendingRed, fontSize = 12.sp)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (asunto.isBlank() || contenido.isBlank()) {
                        error = "Escribe un asunto y el contenido de tu consulta."
                    } else {
                        onSubmit(
                            subject.codigo,
                            unit.id,
                            selectedMaterial?.id ?: selectedMaterialId.takeIf { it.isNotBlank() },
                            asunto,
                            contenido
                        )
                    }
                },
                shape = RoundedCornerShape(10.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = BrandBlue)
            ) { Text("Enviar consulta") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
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

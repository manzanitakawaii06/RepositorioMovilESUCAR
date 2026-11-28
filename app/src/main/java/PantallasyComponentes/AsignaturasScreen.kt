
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.esucar.repositorio.data.Asignatura
import cl.esucar.repositorio.data.MaterialEstudio
import cl.esucar.repositorio.ui.*

@Composable
fun AsignaturasScreen(
    isTeacher: Boolean,
    subjects: List<Asignatura>,
    materials: List<MaterialEstudio>,
    selectedSubjectCode: String,
    showCourseDetail: Boolean,
    selectedUnitId: String?,
    readIds: Set<String>,
    downloadedIds: Set<String>,
    online: Boolean,
    onSubjectClick: (String) -> Unit,
    onBackToSubjects: () -> Unit,
    onUnitClick: (String) -> Unit,
    onBackToUnits: () -> Unit,
    onOpenMaterial: (MaterialEstudio) -> Unit,
    onDownload: (MaterialEstudio) -> Unit,
    onMarkRead: (MaterialEstudio) -> Unit,
    onAsk: (MaterialEstudio) -> Unit,
    onPublish: () -> Unit
) {
    val selectedSubject = subjects.firstOrNull { it.codigo == selectedSubjectCode }
        ?: subjects.first()

    val subjectMaterials = materials.filter {
        it.codigoAsignatura == selectedSubject.codigo
    }

    val subjectRead = subjectMaterials.count {
        readIds.contains(it.id)
    }

    val subjectProgress =
        if (subjectMaterials.isEmpty()) 0f
        else subjectRead.toFloat() / subjectMaterials.size

    val selectedUnit = selectedSubject.unidades.firstOrNull {
        it.id == selectedUnitId
    }

    val unitMaterials = materials.filter {
        it.codigoAsignatura == selectedSubject.codigo &&
                it.idUnidad == selectedUnitId
    }

    val unitRead = unitMaterials.count {
        readIds.contains(it.id)
    }

    val unitProgress =
        if (unitMaterials.isEmpty()) 0f
        else unitRead.toFloat() / unitMaterials.size

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!showCourseDetail) {
            Text(
                "Asignaturas",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Ink
            )

            Text(
                "Tus cursos, docentes y avance de estudio en un solo lugar.",
                color = Muted,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )

            if (isTeacher) {
                Button(
                    onClick = onPublish,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        Icons.Default.LibraryBooks,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text("Publicar material")
                }
            }

            subjects.forEach { subject ->
                val courseMaterials = materials.filter {
                    it.codigoAsignatura == subject.codigo
                }

                val courseRead = courseMaterials.count {
                    readIds.contains(it.id)
                }

                val courseProgress =
                    if (courseMaterials.isEmpty()) 0f
                    else courseRead.toFloat() / courseMaterials.size

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    border = BorderStroke(1.dp, Border)
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(Mint),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.School,
                                    contentDescription = null,
                                    tint = Forest,
                                    modifier = Modifier.size(23.dp)
                                )
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(
                                Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    subject.nombre,
                                    fontSize = 15.sp,
                                    lineHeight = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Ink
                                )

                                Text(
                                    subject.codigo,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Forest
                                )

                                Text(
                                    "Docente: ${subject.docente}",
                                    fontSize = 11.sp,
                                    color = Muted
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Avance general",
                                fontSize = 11.sp,
                                color = Muted,
                                modifier = Modifier.weight(1f)
                            )

                            Text(
                                "${(courseProgress * 100).toInt()}%",
                                color = Forest,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        LinearProgressIndicator(
                            progress = { courseProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(CircleShape),
                            color = Forest,
                            trackColor = Border
                        )

                        Text(
                            "$courseRead de ${courseMaterials.size} materiales revisados · ${subject.unidades.size} unidades",
                            color = Muted,
                            fontSize = 11.sp
                        )

                        Button(
                            onClick = { onSubjectClick(subject.codigo) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(11.dp)
                        ) {
                            Text("Ver asignatura")
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                Icons.Default.ChevronRight,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        } else if (selectedUnitId == null) {
            OutlinedButton(
                onClick = onBackToSubjects,
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("Volver a asignaturas")
            }

            Text(
                selectedSubject.nombre,
                fontSize = 23.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Ink
            )

            Text(
                "${selectedSubject.codigo} · Docente: ${selectedSubject.docente}",
                fontSize = 12.sp,
                color = Muted
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = Mint),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Progreso de la asignatura",
                                color = ForestDark,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )

                            Text(
                                "$subjectRead de ${subjectMaterials.size} materiales revisados",
                                color = ForestDark,
                                fontSize = 11.sp
                            )
                        }

                        Text(
                            "${(subjectProgress * 100).toInt()}%",
                            fontSize = 23.sp,
                            color = Forest,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    LinearProgressIndicator(
                        progress = { subjectProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(CircleShape),
                        color = Forest,
                        trackColor = Color.White
                    )
                }
            }

            SectionHeader(
                "Unidades temáticas",
                "Completa una unidad para desbloquear la siguiente"
            )

            selectedSubject.unidades.forEachIndexed { index, unit ->
                val unitResources = materials.filter {
                    it.codigoAsignatura == selectedSubject.codigo &&
                            it.idUnidad == unit.id
                }

                val isComplete = unitResources.isNotEmpty() &&
                        unitResources.all { readIds.contains(it.id) }

                val previousComplete = selectedSubject.unidades
                    .take(index)
                    .all { previous ->
                        val previousMaterials = materials.filter {
                            it.codigoAsignatura == selectedSubject.codigo &&
                                    it.idUnidad == previous.id
                        }

                        previousMaterials.isNotEmpty() &&
                                previousMaterials.all { readIds.contains(it.id) }
                    }

                val isLocked =
                    !isTeacher && index > 0 && !previousComplete && !isComplete

                val status = when {
                    isComplete -> "Completado"
                    isLocked -> "Bloqueado"
                    else -> "En progreso"
                }

                val statusColor = when (status) {
                    "Completado" -> SuccessGreen
                    "En progreso" -> BrandBlue
                    else -> Color(0xFF9AA1A8)
                }

                val statusBackground = when (status) {
                    "Completado" -> Color(0xFFE6F5EC)
                    "En progreso" -> Color(0xFFEEF4FF)
                    else -> Color(0xFFF1F2F3)
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isLocked) Color(0xFFF7F8F9)
                        else Color.White
                    ),
                    border = BorderStroke(
                        if (status == "En progreso") 1.5.dp else 1.dp,
                        if (status == "En progreso") BrandBlue
                        else if (isLocked) Color(0xFFE5E7EA)
                        else Border
                    )
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(statusBackground),
                            contentAlignment = Alignment.Center
                        ) {
                            when (status) {
                                "Completado" -> Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = status,
                                    tint = statusColor,
                                    modifier = Modifier.size(23.dp)
                                )

                                "Bloqueado" -> Icon(
                                    Icons.Default.Lock,
                                    contentDescription = status,
                                    tint = statusColor,
                                    modifier = Modifier.size(22.dp)
                                )

                                else -> Text(
                                    "${index + 1}",
                                    color = statusColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                )
                            }
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(
                            Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                unit.titulo,
                                color = if (isLocked) Muted else Ink,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 18.sp
                            )

                            Text(
                                unit.descripcion,
                                color = Muted,
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )

                            Text(
                                when (status) {
                                    "Completado" ->
                                        "${unitResources.size} materiales revisados"

                                    "Bloqueado" ->
                                        "Completa la unidad anterior para acceder"

                                    else ->
                                        "${unitResources.count { readIds.contains(it.id) }}/${unitResources.size} materiales revisados"
                                },
                                color = statusColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )

                            Surface(
                                color = statusBackground,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    status,
                                    modifier = Modifier.padding(
                                        horizontal = 7.dp,
                                        vertical = 4.dp
                                    ),
                                    color = statusColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(Modifier.width(6.dp))

                        TextButton(
                            onClick = { onUnitClick(unit.id) },
                            enabled = !isLocked
                        ) {
                            Text(
                                if (isLocked) "Bloqueado" else "Abrir",
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            if (isTeacher) {
                OutlinedButton(
                    onClick = onPublish,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(11.dp)
                ) {
                    Icon(
                        Icons.Default.LibraryBooks,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text("Publicar material para esta asignatura")
                }
            }
        } else if (selectedUnit != null) {
            OutlinedButton(
                onClick = onBackToUnits,
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("Volver a unidades")
            }

            Text(
                selectedUnit.titulo,
                fontSize = 23.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Ink
            )

            Text(
                "${selectedSubject.nombre} · ${selectedSubject.codigo}",
                fontSize = 11.sp,
                color = Muted
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = Mint),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    Modifier.padding(15.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Progreso de la unidad",
                            fontWeight = FontWeight.SemiBold,
                            color = ForestDark,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            "$unitRead/${unitMaterials.size}",
                            fontWeight = FontWeight.Bold,
                            color = Forest,
                            fontSize = 14.sp
                        )
                    }

                    LinearProgressIndicator(
                        progress = { unitProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = Forest,
                        trackColor = Color.White
                    )

                    Text(
                        "${(unitProgress * 100).toInt()}% completado · ${unitMaterials.size - unitRead} pendientes",
                        color = ForestDark,
                        fontSize = 11.sp
                    )
                }
            }

            Text(
                selectedUnit.descripcion,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = Muted
            )

            if (isTeacher) {
                Button(
                    onClick = onPublish,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(11.dp)
                ) {
                    Icon(
                        Icons.Default.LibraryBooks,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text("Publicar material")
                }
            }

            if (unitMaterials.isEmpty()) {
                Text(
                    "Todavía no hay materiales publicados en esta unidad.",
                    fontSize = 13.sp,
                    color = Muted
                )
            }

            unitMaterials.forEach { material ->
                MaterialCard(
                    material = material,
                    unitTitle = selectedUnit.titulo,
                    isRead = readIds.contains(material.id),
                    isDownloaded = downloadedIds.contains(material.id),
                    online = online,
                    isTeacher = isTeacher,
                    onOpen = { onOpenMaterial(material) },
                    onDownload = { onDownload(material) },
                    onMarkRead = if (isTeacher) null else ({ onMarkRead(material) }),
                    onAsk = if (isTeacher) null else ({ onAsk(material) })
                )
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

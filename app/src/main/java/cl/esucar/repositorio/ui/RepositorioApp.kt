package cl.esucar.repositorio.ui

import PantallasyComponentes.*
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.esucar.repositorio.RepositorioViewModel
import cl.esucar.repositorio.data.LocalStore
import cl.esucar.repositorio.data.MaterialEstudio
import cl.esucar.repositorio.network.ApiClient
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepositorioApp(
    viewModel: RepositorioViewModel = viewModel(),
    rolDocente: Boolean,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val store = remember { LocalStore(context) }
    val sesion = remember { ApiClient.sesion(context) }

    val asignaturasDb by viewModel.asignaturas.collectAsState()
    val materialesDb by viewModel.materiales.collectAsState()
    val consultas by viewModel.consultas.collectAsState()
    val readIds by viewModel.estudiados.collectAsState()
    val downloadedIds by viewModel.descargados.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }

    val isTeacher = rolDocente

    var forceOffline by remember { mutableStateOf(store.isForceOffline()) }
    var networkAvailable by remember { mutableStateOf(isInternetAvailable(context)) }

    // Materiales, consultas, progreso y archivos vienen del servidor (guardados en el teléfono)
    val materials = materialesDb

    var selectedSubjectCode by remember(asignaturasDb) { mutableStateOf(asignaturasDb.firstOrNull()?.codigo ?: "") }

    var showCourseDetail by remember { mutableStateOf(false) }
    var selectedUnitId by remember { mutableStateOf<String?>(null) }
    var selectedMaterial by remember { mutableStateOf<MaterialEstudio?>(null) }
    var pdfAbierto by remember { mutableStateOf<MaterialEstudio?>(null) }
    var descargandoId by remember { mutableStateOf<String?>(null) }
    var showMaterialDialog by remember { mutableStateOf(false) }
    var showConsultaDialog by remember { mutableStateOf(false) }
    var queryContextMaterial by remember { mutableStateOf<MaterialEstudio?>(null) }
    var lastSync by remember { mutableStateOf(store.lastSync()) }
    var sincronizando by remember { mutableStateOf(false) }
    var publicando by remember { mutableStateOf(false) }
    var errorPublicar by remember { mutableStateOf<String?>(null) }
    var enviandoConsulta by remember { mutableStateOf(false) }
    var errorConsulta by remember { mutableStateOf<String?>(null) }
    var respondiendo by remember { mutableStateOf(false) }
    val snackbarHostState = remember { androidx.compose.material3.SnackbarHostState() }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { }
    )
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Notificaciones: respuesta nueva, consulta nueva o material nuevo
    LaunchedEffect(Unit) {
        viewModel.avisos.collect { (titulo, mensaje) -> postNotification(context, titulo, mensaje) }
    }

    val connectivityManager = remember {
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    }
    DisposableEffect(connectivityManager) {
        val callback = object : ConnectivityManager.NetworkCallback() {
            private fun update() {
                Handler(Looper.getMainLooper()).post { networkAvailable = isInternetAvailable(context) }
            }
            override fun onAvailable(network: Network) = update()
            override fun onLost(network: Network) = update()
            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) = update()
        }
        try { connectivityManager.registerDefaultNetworkCallback(callback) } catch (_: Exception) { }
        onDispose { try { connectivityManager.unregisterNetworkCallback(callback) } catch (_: Exception) { } }
    }

    val online = networkAvailable && !forceOffline
    val totalRead = materials.count { readIds.contains(it.id) }

    val scope = androidx.compose.runtime.rememberCoroutineScope()

    fun requireInternet(actionName: String): Boolean {
        networkAvailable = isInternetAvailable(context)
        return if (networkAvailable && !forceOffline) true else {
            scope.launch { snackbarHostState.showSnackbar("Conéctate a internet para $actionName.") }
            false
        }
    }

    fun sincronizarAhora(mostrarExito: Boolean) {
        scope.launch {
            sincronizando = true
            val error = viewModel.sincronizar()
            sincronizando = false
            if (error == null) {
                lastSync = currentDateTime()
                store.saveLastSync(lastSync)
                if (mostrarExito) snackbarHostState.showSnackbar("Sincronización completada.")
            } else {
                snackbarHostState.showSnackbar(error)
            }
        }
    }

    // Marca el material como estudiado en el servidor (solo estudiantes)
    fun marcarEstudiado(material: MaterialEstudio) {
        if (isTeacher) {
            scope.launch { snackbarHostState.showSnackbar("Solo los estudiantes registran su avance.") }
            return
        }
        if (readIds.contains(material.id)) {
            scope.launch { snackbarHostState.showSnackbar("Este material ya estaba marcado como estudiado.") }
            return
        }
        if (!requireInternet("registrar tu avance")) return
        scope.launch {
            val error = viewModel.marcarEstudiado(material.id)
            snackbarHostState.showSnackbar(error ?: "Material marcado como estudiado.")
        }
    }

    // Descarga el PDF del servidor al teléfono para verlo sin conexión
    fun descargar(material: MaterialEstudio) {
        if (!material.tieneArchivo) {
            scope.launch { snackbarHostState.showSnackbar("Este material no tiene un archivo para descargar.") }
            return
        }
        if (downloadedIds.contains(material.id)) {
            scope.launch { snackbarHostState.showSnackbar("Este material ya está guardado en tu dispositivo.") }
            return
        }
        if (descargandoId != null) {
            scope.launch { snackbarHostState.showSnackbar("Ya hay una descarga en curso.") }
            return
        }
        if (!requireInternet("descargar el material")) return
        scope.launch {
            descargandoId = material.id
            val aviso = launch {
                snackbarHostState.showSnackbar("Descargando \"${material.titulo}\"...", duration = SnackbarDuration.Indefinite)
            }
            val error = viewModel.descargarMaterial(material.id)
            descargandoId = null
            aviso.cancel()
            snackbarHostState.showSnackbar(error ?: "Material guardado para uso sin conexión.")
        }
    }

    // Abre el PDF guardado, o el detalle si todavía hay que descargarlo
    fun abrirMaterial(material: MaterialEstudio) {
        when {
            material.tieneArchivo && downloadedIds.contains(material.id) -> pdfAbierto = material
            online -> selectedMaterial = material
            else -> scope.launch { snackbarHostState.showSnackbar("Este recurso no está guardado para uso sin conexión.") }
        }
    }

    LaunchedEffect(Unit) {
        if (isInternetAvailable(context) && !store.isForceOffline()) sincronizarAhora(false)
    }

    // Al abrir la pestaña Mensajes se traen las novedades del servidor
    LaunchedEffect(selectedTab) {
        if (selectedTab == 2 && isInternetAvailable(context) && !store.isForceOffline()) sincronizarAhora(false)
    }

    Scaffold(
        containerColor = Canvas,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(Forest),
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Default.School, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp)) }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("ESUCAR Repositorio", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Ink)
                            Text("Móvil Institucional · ${if (isTeacher) "Docente" else "Estudiante"}", fontSize = 10.sp, color = Muted)
                        }
                    }
                },
                actions = {
                    Box(contentAlignment = Alignment.TopEnd) {
                        IconButton(onClick = { selectedTab = 2 }) {
                            Icon(Icons.Default.Notifications, contentDescription = "Mensajes y notificaciones", tint = Ink)
                        }
                        if (consultas.count { !it.respondida } > 0) {
                            Box(Modifier.align(Alignment.TopEnd).padding(top = 8.dp, end = 8.dp).size(9.dp).clip(CircleShape).background(PendingRed))
                        }
                    }
                    Surface(
                        modifier = Modifier.padding(end = 12.dp),
                        shape = RoundedCornerShape(50),
                        color = if (online) Mint else Color(0xFFFFE9D7)
                    ) {
                        Row(Modifier.padding(horizontal = 9.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (online) Icons.Default.CloudDone else Icons.Default.CloudOff,
                                contentDescription = null,
                                tint = if (online) Forest else Color(0xFF9A4D16),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(if (online) "En línea" else "Sin conexión", fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
                                color = if (online) Forest else Color(0xFF9A4D16))
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                val destinations = listOf(
                    Triple("Inicio", Icons.Default.Home, 0),
                    Triple("Asignaturas", Icons.Default.LibraryBooks, 1),
                    Triple("Mensajes", Icons.Default.ChatBubbleOutline, 2),
                    Triple("Perfil", Icons.Default.Person, 3)
                )
                destinations.forEach { (label, icon, index) ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = {
                            if (index == 1 && selectedTab != 1) {
                                showCourseDetail = false
                                selectedUnitId = null
                            }
                            selectedTab = index
                        },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, fontSize = 11.sp) },
                        alwaysShowLabel = true
                    )
                }
            }
        },
        snackbarHost = { androidx.compose.material3.SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (selectedTab) {
                0 -> InicioScreen(
                    isTeacher = isTeacher,
                    nombre = sesion.nombreCompleto(),
                    subjects = asignaturasDb,
                    materials = materials,
                    consultas = consultas,
                    readIds = readIds,
                    downloadedIds = downloadedIds,
                    lastSync = lastSync,
                    online = online,
                    sincronizando = sincronizando,
                    onOpenMaterial = { material -> abrirMaterial(material) },
                    onDownloadMaterial = { material -> descargar(material) },
                    onSync = {
                        if (requireInternet("sincronizar materiales")) sincronizarAhora(true)
                    },
                    onGoMaterials = { codigo ->
                        selectedSubjectCode = codigo
                        showCourseDetail = true
                        selectedUnitId = null
                        selectedTab = 1
                    },
                    onGoConsultas = { selectedTab = 2 }
                )
                1 -> if (asignaturasDb.isEmpty()) {
                    SinDatos(
                        if (sincronizando) "Cargando asignaturas..."
                        else "No hay asignaturas cargadas. Conéctate y sincroniza desde Inicio."
                    )
                } else AsignaturasScreen(
                    isTeacher = isTeacher,
                    subjects = asignaturasDb,
                    materials = materials,
                    selectedSubjectCode = selectedSubjectCode,
                    showCourseDetail = showCourseDetail,
                    selectedUnitId = selectedUnitId,
                    readIds = readIds,
                    downloadedIds = downloadedIds,
                    online = online,
                    onSubjectClick = { codigo ->
                        selectedSubjectCode = codigo
                        showCourseDetail = true
                        selectedUnitId = null
                    },
                    onBackToSubjects = { showCourseDetail = false; selectedUnitId = null },
                    onUnitClick = { selectedUnitId = it },
                    onBackToUnits = { selectedUnitId = null },
                    onOpenMaterial = { material -> abrirMaterial(material) },
                    onDownload = { material -> descargar(material) },
                    onMarkRead = { material -> marcarEstudiado(material) },
                    onAsk = { material ->
                        queryContextMaterial = material
                        errorConsulta = null
                        selectedSubjectCode = material.codigoAsignatura
                        showConsultaDialog = true
                        selectedTab = 2
                    },
                    onPublish = {
                        errorPublicar = null
                        showMaterialDialog = true
                    }
                )
                2 -> ConsultasScreen(
                    isTeacher = isTeacher,
                    subjects = asignaturasDb,
                    materials = materials,
                    consultas = consultas,
                    online = online,
                    ocupado = respondiendo,
                    onNewConsulta = {
                        queryContextMaterial = null
                        errorConsulta = null
                        showConsultaDialog = true
                    },
                    onReply = { consulta, respuesta ->
                        if (requireInternet("responder la consulta")) {
                            scope.launch {
                                respondiendo = true
                                val error = viewModel.responderMensaje(consulta.id, respuesta)
                                respondiendo = false
                                snackbarHostState.showSnackbar(error ?: "Respuesta enviada al estudiante.")
                            }
                        }
                    }
                )
                else -> PerfilScreen(
                    isTeacher = isTeacher,
                    nombreCompleto = sesion.nombreCompleto(),
                    nombreUsuario = sesion.nombreUsuario(),
                    forceOffline = forceOffline,
                    onForceOfflineChange = {
                        forceOffline = it
                        store.saveForceOffline(it)
                    },
                    downloadedCount = downloadedIds.size,
                    reviewedCount = totalRead,
                    totalCount = materials.size,
                    lastSync = lastSync,
                    online = online,
                    onLogout = onLogout
                )
            }
        }
    }

    val materialDetalle = selectedMaterial
    if (materialDetalle != null) {
        MaterialDetailDialog(
            material = materialDetalle,
            isRead = readIds.contains(materialDetalle.id),
            isDownloaded = downloadedIds.contains(materialDetalle.id),
            online = online,
            descargando = descargandoId == materialDetalle.id,
            esDocente = isTeacher,
            allowAsk = !isTeacher,
            onDismiss = { selectedMaterial = null },
            onMarkRead = {
                selectedMaterial = null
                marcarEstudiado(materialDetalle)
            },
            onDownload = { descargar(materialDetalle) },
            onOpenPdf = {
                selectedMaterial = null
                pdfAbierto = materialDetalle
            },
            onAsk = {
                queryContextMaterial = materialDetalle
                errorConsulta = null
                selectedSubjectCode = materialDetalle.codigoAsignatura
                showConsultaDialog = true
                selectedMaterial = null
                selectedTab = 2
            }
        )
    }

    val pdf = pdfAbierto
    if (pdf != null) {
        PdfViewerDialog(
            archivo = viewModel.archivoLocal(pdf.id),
            titulo = pdf.titulo,
            onClose = { pdfAbierto = null }
        )
    }

    if (showMaterialDialog && asignaturasDb.isNotEmpty()) {
        NuevoMaterialDialog(
            subjects = asignaturasDb,
            initialSubjectCode = selectedSubjectCode,
            initialUnitId = selectedUnitId,
            publicando = publicando,
            errorExterno = errorPublicar,
            onDismiss = { showMaterialDialog = false; errorPublicar = null },
            onPublish = { titulo, tipo, idUnidad, resumen, archivo ->
                if (requireInternet("publicar material")) {
                    scope.launch {
                        publicando = true
                        errorPublicar = null
                        val error = viewModel.publicarMaterial(titulo, tipo, idUnidad, resumen, archivo)
                        publicando = false
                        if (error == null) {
                            showMaterialDialog = false
                            lastSync = currentDateTime()
                            store.saveLastSync(lastSync)
                            snackbarHostState.showSnackbar("Material publicado correctamente.")
                        } else {
                            errorPublicar = error
                        }
                    }
                }
            }
        )
    }

    if (showConsultaDialog && asignaturasDb.isNotEmpty()) {
        NuevaConsultaDialog(
            subjects = asignaturasDb,
            materials = materials,
            initialSubjectCode = selectedSubjectCode,
            initialUnitId = queryContextMaterial?.idUnidad,
            initialMaterialId = queryContextMaterial?.id,
            fixedContext = queryContextMaterial,
            enviando = enviandoConsulta,
            errorExterno = errorConsulta,
            onDismiss = { showConsultaDialog = false; queryContextMaterial = null; errorConsulta = null },
            onSubmit = { _, unidadId, materialId, asunto, contenido ->
                if (requireInternet("enviar la consulta")) {
                    scope.launch {
                        enviandoConsulta = true
                        errorConsulta = null
                        val error = viewModel.enviarMensaje(unidadId, materialId, asunto, contenido)
                        enviandoConsulta = false
                        if (error == null) {
                            showConsultaDialog = false
                            queryContextMaterial = null
                            snackbarHostState.showSnackbar("Consulta enviada al docente.")
                        } else {
                            errorConsulta = error
                        }
                    }
                }
            }
        )
    }
}

@Composable
private fun SinDatos(texto: String) {
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Text(texto, color = Muted, fontSize = 14.sp, textAlign = TextAlign.Center)
    }
}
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
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.esucar.repositorio.RepositorioViewModel
import cl.esucar.repositorio.data.ConsultaDocente
import cl.esucar.repositorio.data.LocalStore
import cl.esucar.repositorio.data.MaterialEstudio
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepositorioApp(
    viewModel: RepositorioViewModel = viewModel(),
    rolDocente: Boolean, // NUEVO: Recibe el rol desde la base de datos
    onLogout: () -> Unit // NUEVO: Acción para cerrar sesión
) {
    val context = LocalContext.current
    val store = remember { LocalStore(context) }

    val asignaturasDb by viewModel.asignaturas.collectAsState()
    val materialesDb by viewModel.materiales.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }

    // NUEVO: El rol ya no es un botón manual, se define por el usuario logueado
    val isTeacher = rolDocente

    var forceOffline by remember { mutableStateOf(store.isForceOffline()) }
    var networkAvailable by remember { mutableStateOf(isInternetAvailable(context)) }
    var readIds by remember { mutableStateOf(store.readIds()) }
    var downloadedIds by remember { mutableStateOf(store.downloadedIds()) }

    var materials by remember(materialesDb) { mutableStateOf(materialesDb + store.loadCustomMaterials()) }
    var consultas by remember { mutableStateOf(store.loadQueries()) }

    var selectedSubjectCode by remember(asignaturasDb) { mutableStateOf(asignaturasDb.firstOrNull()?.codigo ?: "") }

    var showCourseDetail by remember { mutableStateOf(false) }
    var selectedUnitId by remember { mutableStateOf<String?>(null) }
    var selectedMaterial by remember { mutableStateOf<MaterialEstudio?>(null) }
    var showMaterialDialog by remember { mutableStateOf(false) }
    var showConsultaDialog by remember { mutableStateOf(false) }
    var queryContextMaterial by remember { mutableStateOf<MaterialEstudio?>(null) }
    var lastSync by remember { mutableStateOf(store.lastSync()) }
    val snackbarHostState = remember { androidx.compose.material3.SnackbarHostState() }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { }
    )
    LaunchedEffect(materials, downloadedIds) {
        val seededMaterial = materials.firstOrNull { it.id == "ADM-M1" }
        val savedFile = File(context.filesDir, "materiales/ADM-M1.txt")
        if (seededMaterial != null && downloadedIds.contains("ADM-M1") && !savedFile.exists()) {
            saveMaterialToDevice(context, seededMaterial)
        }
    }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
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
    val progress = if (materials.isEmpty()) 0f else totalRead.toFloat() / materials.size.toFloat()

    fun updateRead(materialId: String) {
        readIds = readIds + materialId
        store.saveReadIds(readIds)
    }

    fun updateDownload(material: MaterialEstudio) {
        saveMaterialToDevice(context, material)
        downloadedIds = downloadedIds + material.id
        store.saveDownloadedIds(downloadedIds)
    }

    val scope = androidx.compose.runtime.rememberCoroutineScope()

    fun requireInternet(actionName: String): Boolean {
        networkAvailable = isInternetAvailable(context)
        return if (networkAvailable && !forceOffline) true else {
            scope.launch { snackbarHostState.showSnackbar("Conéctate a internet para $actionName.") }
            false
        }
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
                    materials = materials,
                    consultas = consultas,
                    readIds = readIds,
                    downloadedIds = downloadedIds,
                    lastSync = lastSync,
                    online = online,
                    onOpenMaterial = { material ->
                        if (online || downloadedIds.contains(material.id)) selectedMaterial = material
                        else scope.launch { snackbarHostState.showSnackbar("Este recurso no está guardado para uso sin conexión.") }
                    },
                    onDownloadMaterial = { material ->
                        if (requireInternet("guardar el material")) {
                            updateDownload(material)
                            scope.launch { snackbarHostState.showSnackbar("Guardado en el dispositivo para estudiar sin conexión.") }
                        }
                    },
                    onSync = {
                        if (requireInternet("sincronizar materiales")) {
                            lastSync = currentDateTime()
                            store.saveLastSync(lastSync)
                            scope.launch { snackbarHostState.showSnackbar("Sincronización completada.") }
                        }
                    },
                    onGoMaterials = { codigo ->
                        selectedSubjectCode = codigo
                        showCourseDetail = true
                        selectedUnitId = null
                        selectedTab = 1
                    },
                    onGoConsultas = { selectedTab = 2 }
                )
                1 -> AsignaturasScreen(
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
                    onOpenMaterial = { material ->
                        if (online || downloadedIds.contains(material.id)) selectedMaterial = material
                        else scope.launch { snackbarHostState.showSnackbar("Este recurso no está guardado para uso sin conexión.") }
                    },
                    onDownload = { material ->
                        if (requireInternet("guardar el material")) {
                            updateDownload(material)
                            scope.launch { snackbarHostState.showSnackbar("Guardado en el dispositivo para estudiar sin conexión.") }
                        }
                    },
                    onMarkRead = { material ->
                        updateRead(material.id)
                        scope.launch { snackbarHostState.showSnackbar("Material marcado como estudiado.") }
                    },
                    onAsk = { material ->
                        queryContextMaterial = material
                        selectedSubjectCode = material.codigoAsignatura
                        showConsultaDialog = true
                        selectedTab = 2
                    },
                    onPublish = { showMaterialDialog = true }
                )
                2 -> ConsultasScreen(
                    isTeacher = isTeacher,
                    subjects = asignaturasDb,
                    materials = materials,
                    consultas = consultas,
                    online = online,
                    onNewConsulta = { queryContextMaterial = null; showConsultaDialog = true },
                    onReply = { consulta, respuesta ->
                        if (requireInternet("responder la consulta")) {
                            val updated = consulta.copy(respondida = true, respuesta = respuesta.trim(), fechaRespuesta = currentDateTime())
                            consultas = consultas.map { if (it.id == consulta.id) updated else it }
                            store.saveQueries(consultas)
                            postNotification(context, "Respuesta docente recibida", "Se respondió: ${consulta.asunto}")
                            scope.launch { snackbarHostState.showSnackbar("Respuesta registrada.") }
                        }
                    }
                )
                else -> {
                    Column(Modifier.fillMaxSize()) {
                        // NUEVO: Botón de cerrar sesión en la parte superior del perfil
                        Button(
                            onClick = onLogout,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 8.dp)
                        ) {
                            Text("Cerrar Sesión")
                        }

                        Box(Modifier.weight(1f)) {
                            PerfilScreen(
                                isTeacher = isTeacher,
                                onTeacherChange = { /* El rol ahora está bloqueado por el login */ },
                                forceOffline = forceOffline,
                                onForceOfflineChange = {
                                    forceOffline = it
                                    store.saveForceOffline(it)
                                },
                                downloadedCount = downloadedIds.size,
                                reviewedCount = totalRead,
                                totalCount = materials.size,
                                lastSync = lastSync,
                                online = online
                            )
                        }
                    }
                }
            }
        }
    }

    if (selectedMaterial != null) {
        MaterialDetailDialog(
            material = selectedMaterial!!,
            isRead = readIds.contains(selectedMaterial!!.id),
            isDownloaded = downloadedIds.contains(selectedMaterial!!.id),
            online = online,
            allowAsk = !isTeacher,
            onDismiss = { selectedMaterial = null },
            onMarkRead = {
                updateRead(selectedMaterial!!.id)
                scope.launch { snackbarHostState.showSnackbar("Material marcado como estudiado.") }
                selectedMaterial = null
            },
            onDownload = {
                if (requireInternet("guardar el material")) {
                    updateDownload(selectedMaterial!!)
                    scope.launch { snackbarHostState.showSnackbar("Material guardado para uso sin conexión.") }
                }
            },
            onAsk = {
                queryContextMaterial = selectedMaterial
                selectedSubjectCode = selectedMaterial!!.codigoAsignatura
                showConsultaDialog = true
                selectedMaterial = null
                selectedTab = 2
            }
        )
    }

    // AQUI ESTÁ EL PRIMER CAMBIO (Nuevo Material)
    if (showMaterialDialog) {
        NuevoMaterialDialog(
            subjects = asignaturasDb,
            initialSubjectCode = selectedSubjectCode,
            initialUnitId = selectedUnitId,
            onDismiss = { showMaterialDialog = false },
            onPublish = { nuevo ->
                if (requireInternet("publicar material")) {
                    materials = materials + nuevo
                    store.saveCustomMaterials(materials.filter { it.id.startsWith("DOC-") })
                    showMaterialDialog = false
                    postNotification(context, "Nuevo material publicado", nuevo.titulo)
                    scope.launch { snackbarHostState.showSnackbar("Para una futura actualización") }
                }
            }
        )
    }

    // AQUI ESTÁ EL SEGUNDO CAMBIO (Nueva Consulta)
    if (showConsultaDialog) {
        NuevaConsultaDialog(
            subjects = asignaturasDb,
            materials = materials,
            initialSubjectCode = selectedSubjectCode,
            initialUnitId = queryContextMaterial?.idUnidad,
            initialMaterialId = queryContextMaterial?.id,
            fixedContext = queryContextMaterial,
            onDismiss = { showConsultaDialog = false; queryContextMaterial = null },
            onSubmit = { codigo, unidadId, materialId, asunto, contenido ->
                if (requireInternet("enviar la consulta")) {
                    val nueva = ConsultaDocente(
                        id = "CONS-${System.currentTimeMillis()}",
                        emisor = if (isTeacher) "Docente" else "Estudiante",
                        receptor = asignaturasDb.firstOrNull { it.codigo == codigo }?.docente ?: "Docente",
                        codigoAsignatura = codigo,
                        idUnidad = unidadId,
                        idMaterial = materialId,
                        asunto = asunto.trim(),
                        contenido = contenido.trim(),
                        fechaHora = currentDateTime(),
                        respondida = false
                    )
                    consultas = listOf(nueva) + consultas
                    store.saveQueries(consultas)
                    showConsultaDialog = false
                    queryContextMaterial = null
                    scope.launch { snackbarHostState.showSnackbar("Para una futura actualización") }
                }
            }
        )
    }
}
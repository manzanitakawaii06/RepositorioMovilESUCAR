package cl.esucar.repositorio

import android.app.Application
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.esucar.repositorio.data.AppDatabase
import cl.esucar.repositorio.data.Asignatura
import cl.esucar.repositorio.data.ConsultaDocente
import cl.esucar.repositorio.data.LocalStore
import cl.esucar.repositorio.data.MaterialEstudio
import cl.esucar.repositorio.data.TipoMaterial
import cl.esucar.repositorio.data.UnidadTematica
import cl.esucar.repositorio.network.ApiClient
import cl.esucar.repositorio.network.AuthResponseApi
import cl.esucar.repositorio.network.LoginRequestApi
import cl.esucar.repositorio.network.NuevoMensajeApi
import cl.esucar.repositorio.network.RegistroRequestApi
import cl.esucar.repositorio.network.RespuestaApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import retrofit2.Response
import java.io.File
import java.io.IOException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class RepositorioViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).repositorioDao()
    private val sesion = ApiClient.sesion(application)
    private val api = ApiClient.api(application)
    private val localStore = LocalStore(application)

    private val tamanoMaximoBytes = 20L * 1024 * 1024
    private val mensajeSesionExpirada = "Tu sesión expiró. Inicia sesión nuevamente."

    val asignaturas: StateFlow<List<Asignatura>> = dao.obtenerAsignaturas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val materiales: StateFlow<List<MaterialEstudio>> = dao.obtenerMateriales()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val consultas: StateFlow<List<ConsultaDocente>> = dao.obtenerConsultas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Materiales que el estudiante ya marcó como estudiados (ids de MySQL, como texto)
    private val _estudiados = MutableStateFlow(localStore.readIds())
    val estudiados: StateFlow<Set<String>> = _estudiados.asStateFlow()

    // Materiales con PDF guardado en el teléfono (se deduce de los archivos que existen)
    private val _descargados = MutableStateFlow(leerDescargados())
    val descargados: StateFlow<Set<String>> = _descargados.asStateFlow()

    // Avisos para notificaciones (título, mensaje)
    private val _avisos = MutableSharedFlow<Pair<String, String>>(extraBufferCapacity = 4)
    val avisos: SharedFlow<Pair<String, String>> = _avisos.asSharedFlow()

    // --- SESIÓN ---
    private val _usuarioActual = MutableStateFlow(usuarioGuardado())
    val usuarioActual: StateFlow<AuthResponseApi?> = _usuarioActual.asStateFlow()

    private val _mensajeError = MutableStateFlow<String?>(null)
    val mensajeError: StateFlow<String?> = _mensajeError.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private fun usuarioGuardado(): AuthResponseApi? {
        if (!sesion.haySesion()) return null
        // Si el token ya venció, la sesión guardada no sirve
        if (!tokenVigente(sesion.token().orEmpty())) {
            sesion.cerrar()
            return null
        }
        return AuthResponseApi(
            token = sesion.token().orEmpty(),
            id = sesion.userId(),
            nombreUsuario = sesion.nombreUsuario(),
            nombreCompleto = sesion.nombreCompleto(),
            rol = sesion.rol()
        )
    }

    /** Lee la fecha de expiración (exp) que lleva el JWT, sin necesidad de internet. */
    private fun tokenVigente(token: String): Boolean {
        return try {
            val payload = token.split(".")[1]
            val json = String(Base64.decode(payload, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP))
            val exp = JSONObject(json).getLong("exp")
            exp * 1000 > System.currentTimeMillis()
        } catch (e: Exception) {
            false
        }
    }

    fun agregarMaterial(material: MaterialEstudio) {
        viewModelScope.launch { dao.insertarMateriales(listOf(material)) }
    }

    fun agregarConsulta(consulta: ConsultaDocente) {
        viewModelScope.launch { dao.insertarConsultas(listOf(consulta)) }
    }

    // --- ARCHIVOS DESCARGADOS (OFFLINE) ---

    private fun carpetaMateriales(): File = File(getApplication<Application>().filesDir, "materiales")

    fun archivoLocal(idMaterial: String): File {
        val seguro = idMaterial.replace(Regex("[^A-Za-z0-9_-]"), "_")
        return File(carpetaMateriales(), "$seguro.pdf")
    }

    private fun leerDescargados(): Set<String> {
        return carpetaMateriales().listFiles()
            ?.filter { it.isFile && it.name.endsWith(".pdf") }
            ?.map { it.name.removeSuffix(".pdf") }
            ?.toSet()
            ?: emptySet()
    }

    /** Descarga el PDF del servidor al teléfono. Devuelve null si salió bien, o el texto del error. */
    suspend fun descargarMaterial(idMaterial: String): String? {
        val destino = archivoLocal(idMaterial)
        val temporal = File(destino.parentFile, destino.name + ".tmp")
        try {
            val id = idMaterial.toIntOrNull() ?: return "El material no es válido."
            val respuesta = api.descargarArchivo(id)
            if (respuesta.code() == 401) {
                expirarSesion()
                return mensajeSesionExpirada
            }
            if (respuesta.code() == 404) return "Este material no tiene un archivo disponible en el servidor."
            if (!respuesta.isSuccessful) return ApiClient.mensajeDeError(respuesta)
            val cuerpo = respuesta.body() ?: return "El servidor no envió el archivo."

            withContext(Dispatchers.IO) {
                destino.parentFile?.mkdirs()
                cuerpo.use { c ->
                    c.byteStream().use { entrada ->
                        temporal.outputStream().use { salida -> entrada.copyTo(salida) }
                    }
                }
                // Comprueba que lo descargado sea realmente un PDF
                val cabecera = ByteArray(5)
                val leidos = temporal.inputStream().use { it.read(cabecera) }
                if (leidos < 5 || String(cabecera, Charsets.US_ASCII) != "%PDF-") {
                    throw IOException("El archivo descargado no es un PDF válido")
                }
                if (destino.exists()) destino.delete()
                if (!temporal.renameTo(destino)) throw IOException("No se pudo guardar el archivo")
            }
            _descargados.value = leerDescargados()
            return null
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            return "No se pudo descargar el archivo. Revisa tu conexión e intenta nuevamente."
        } catch (e: Exception) {
            return "Ocurrió un error al descargar el material."
        } finally {
            if (temporal.exists()) temporal.delete()
        }
    }

    // --- PROGRESO ---

    private fun aplicarProgreso(ids: List<Int>) {
        val conjunto = ids.map { it.toString() }.toSet()
        localStore.saveReadIds(conjunto)
        _estudiados.value = conjunto
    }

    /** El estudiante marca un material como estudiado. Devuelve null si salió bien, o el texto del error. */
    suspend fun marcarEstudiado(idMaterial: String): String? {
        try {
            val id = idMaterial.toIntOrNull() ?: return "El material no es válido."
            val respuesta = api.marcarEstudiado(id)
            if (respuesta.code() == 401) {
                expirarSesion()
                return mensajeSesionExpirada
            }
            if (!respuesta.isSuccessful) return ApiClient.mensajeDeError(respuesta)
            val cuerpo = respuesta.body()
            if (cuerpo != null) {
                aplicarProgreso(cuerpo.materialesEstudiados)
            } else {
                aplicarProgreso((_estudiados.value + idMaterial).mapNotNull { it.toIntOrNull() })
            }
            return null
        } catch (e: IOException) {
            return "No se pudo conectar con el servidor. Intenta nuevamente."
        } catch (e: Exception) {
            return "Ocurrió un error al registrar tu avance."
        }
    }

    // --- MENSAJES ---

    /** El estudiante envía una consulta. Devuelve null si salió bien, o el texto del error. */
    suspend fun enviarMensaje(idUnidad: String, idMaterial: String?, asunto: String, contenido: String): String? {
        try {
            val respuesta = api.enviarMensaje(
                NuevoMensajeApi(idUnidad, idMaterial?.toIntOrNull(), asunto.trim(), contenido.trim())
            )
            if (respuesta.code() == 401) {
                expirarSesion()
                return mensajeSesionExpirada
            }
            if (!respuesta.isSuccessful) return ApiClient.mensajeDeError(respuesta)
            sincronizar()
            return null
        } catch (e: IOException) {
            return "No se pudo conectar con el servidor. Intenta nuevamente."
        } catch (e: Exception) {
            return "Ocurrió un error al enviar la consulta."
        }
    }

    /** El docente responde una consulta. Devuelve null si salió bien, o el texto del error. */
    suspend fun responderMensaje(idMensaje: String, texto: String): String? {
        try {
            val id = idMensaje.toIntOrNull() ?: return "La consulta no es válida."
            val respuesta = api.responder(id, RespuestaApi(texto.trim()))
            if (respuesta.code() == 401) {
                expirarSesion()
                return mensajeSesionExpirada
            }
            if (!respuesta.isSuccessful) return ApiClient.mensajeDeError(respuesta)
            sincronizar()
            return null
        } catch (e: IOException) {
            return "No se pudo conectar con el servidor. Intenta nuevamente."
        } catch (e: Exception) {
            return "Ocurrió un error al enviar la respuesta."
        }
    }

    // --- PUBLICAR MATERIAL (DOCENTE) ---

    /** Devuelve null si todo salió bien, o el texto del error para mostrarlo. */
    suspend fun publicarMaterial(
        titulo: String,
        tipo: String,
        idUnidad: String,
        resumen: String,
        archivo: Uri?
    ): String? {
        try {
            var parteArchivo: MultipartBody.Part? = null

            if (archivo != null) {
                val resolver = getApplication<Application>().contentResolver
                var nombre = "material.pdf"
                var tamano = -1L
                resolver.query(archivo, null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val iNombre = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val iTamano = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (iNombre >= 0) nombre = cursor.getString(iNombre) ?: nombre
                        if (iTamano >= 0 && !cursor.isNull(iTamano)) tamano = cursor.getLong(iTamano)
                    }
                }
                if (tamano > tamanoMaximoBytes) return "El archivo supera el máximo de 20 MB."

                val bytes = withContext(Dispatchers.IO) {
                    resolver.openInputStream(archivo)?.use { it.readBytes() }
                } ?: return "No se pudo leer el archivo seleccionado."
                if (bytes.size > tamanoMaximoBytes) return "El archivo supera el máximo de 20 MB."

                parteArchivo = MultipartBody.Part.createFormData(
                    "archivo", nombre, bytes.toRequestBody("application/pdf".toMediaType())
                )
            }

            val texto = "text/plain".toMediaType()
            val respuesta = api.crearMaterial(
                titulo = titulo.toRequestBody(texto),
                tipo = tipo.toRequestBody(texto),
                idUnidad = idUnidad.toRequestBody(texto),
                resumen = if (resumen.isBlank()) null else resumen.toRequestBody(texto),
                archivo = parteArchivo
            )

            if (respuesta.code() == 401) {
                expirarSesion()
                return mensajeSesionExpirada
            }
            if (!respuesta.isSuccessful) return ApiClient.mensajeDeError(respuesta)

            sincronizar()
            return null
        } catch (e: IOException) {
            return "No se pudo conectar con el servidor. Intenta nuevamente."
        } catch (e: Exception) {
            return "Ocurrió un error al subir el material."
        }
    }

    // --- SINCRONIZACIÓN CON EL BACKEND ---

    /** Devuelve null si todo salió bien, o el texto del error para mostrarlo. */
    suspend fun sincronizar(): String? {
        try {
            val rAsignaturas = api.asignaturas()
            if (rAsignaturas.code() == 401) {
                expirarSesion()
                return mensajeSesionExpirada
            }
            if (!rAsignaturas.isSuccessful) return ApiClient.mensajeDeError(rAsignaturas)

            val rMateriales = api.materiales()
            if (rMateriales.code() == 401) {
                expirarSesion()
                return mensajeSesionExpirada
            }
            if (!rMateriales.isSuccessful) return ApiClient.mensajeDeError(rMateriales)

            val rMensajes = api.mensajes()
            if (rMensajes.code() == 401) {
                expirarSesion()
                return mensajeSesionExpirada
            }
            if (!rMensajes.isSuccessful) return ApiClient.mensajeDeError(rMensajes)

            // El progreso solo existe para estudiantes
            var idsProgreso: List<Int>? = null
            if (!sesion.esDocente()) {
                val rProgreso = api.progreso()
                if (rProgreso.code() == 401) {
                    expirarSesion()
                    return mensajeSesionExpirada
                }
                if (!rProgreso.isSuccessful) return ApiClient.mensajeDeError(rProgreso)
                idsProgreso = rProgreso.body()?.materialesEstudiados
            }

            val asignaturasApi = rAsignaturas.body().orEmpty()
            val materialesApi = rMateriales.body().orEmpty()
            val mensajesApi = rMensajes.body().orEmpty()

            val asignaturasRoom = asignaturasApi.map { a ->
                Asignatura(
                    codigo = a.codigo,
                    nombre = a.nombre,
                    unidades = a.unidades.map { UnidadTematica(it.id, it.titulo, it.descripcion ?: "") },
                    docente = a.docente
                )
            }

            val unidadACodigo = asignaturasApi
                .flatMap { a -> a.unidades.map { it.id to a.codigo } }
                .toMap()

            val materialesRoom = materialesApi.map { m ->
                MaterialEstudio(
                    id = m.id.toString(),
                    titulo = m.titulo,
                    tipo = TipoMaterial.desdeNombre(m.tipo),
                    codigoAsignatura = unidadACodigo[m.idUnidad] ?: "",
                    idUnidad = m.idUnidad,
                    resumen = m.resumen ?: "",
                    contenido = if (m.tieneArchivo)
                        "Este material tiene un archivo PDF adjunto. Descárgalo para estudiarlo aunque no tengas conexión a internet."
                    else
                        "Este material no tiene archivo adjunto.",
                    fechaPublicacion = formatearFecha(m.fechaPublicacion),
                    creadoPor = "Docente",
                    tieneArchivo = m.tieneArchivo
                )
            }

            val consultasRoom = mensajesApi.map { m ->
                ConsultaDocente(
                    id = m.id.toString(),
                    emisor = m.emisor,
                    receptor = m.receptor,
                    codigoAsignatura = unidadACodigo[m.idUnidad] ?: "",
                    idUnidad = m.idUnidad,
                    idMaterial = m.idMaterial?.toString(),
                    asunto = m.asunto,
                    contenido = m.contenido,
                    fechaHora = formatearFecha(m.fechaHora),
                    respondida = m.respondido,
                    respuesta = m.respuesta,
                    fechaRespuesta = m.fechaRespuesta?.let { formatearFecha(it) }
                )
            }

            // Comparación con lo que había antes, para avisar de novedades
            val previas = dao.obtenerConsultas().first()
            if (previas.isNotEmpty()) {
                if (sesion.esDocente()) {
                    val idsPrevios = previas.map { it.id }.toSet()
                    val nuevas = consultasRoom.filter { it.id !in idsPrevios }
                    if (nuevas.isNotEmpty()) {
                        _avisos.tryEmit("Nueva consulta de un estudiante" to nuevas.first().asunto)
                    }
                } else {
                    val respondidasPrevias = previas.filter { it.respondida }.map { it.id }.toSet()
                    val nuevas = consultasRoom.filter { it.respondida && it.id !in respondidasPrevias }
                    if (nuevas.isNotEmpty()) {
                        _avisos.tryEmit("Respuesta docente recibida" to "Se respondió: ${nuevas.first().asunto}")
                    }
                }
            }

            // Material nuevo publicado (aviso para el estudiante)
            val materialesPrevios = dao.obtenerMateriales().first()
            if (!sesion.esDocente() && materialesPrevios.isNotEmpty()) {
                val idsMaterialesPrevios = materialesPrevios.map { it.id }.toSet()
                val nuevos = materialesRoom.filter { it.id !in idsMaterialesPrevios }
                if (nuevos.isNotEmpty()) {
                    _avisos.tryEmit("Nuevo material publicado" to nuevos.first().titulo)
                }
            }

            dao.borrarAsignaturas()
            dao.insertarAsignaturas(asignaturasRoom)
            dao.borrarMateriales()
            dao.insertarMateriales(materialesRoom)
            dao.borrarConsultas()
            dao.insertarConsultas(consultasRoom)
            if (idsProgreso != null) aplicarProgreso(idsProgreso)

            // Borra del teléfono los PDF de materiales que ya no existen en el servidor
            withContext(Dispatchers.IO) {
                val vigentes = materialesRoom.map { it.id }.toSet()
                carpetaMateriales().listFiles()?.forEach { f ->
                    if (!f.isFile) return@forEach
                    val huerfanoPdf = f.name.endsWith(".pdf") && f.name.removeSuffix(".pdf") !in vigentes
                    val archivoViejoDemo = f.name.endsWith(".txt")
                    if (huerfanoPdf || archivoViejoDemo) f.delete()
                }
            }
            _descargados.value = leerDescargados()
            return null
        } catch (e: IOException) {
            return "No se pudo conectar con el servidor. Se muestran los datos guardados."
        } catch (e: Exception) {
            return "Ocurrió un error al sincronizar. Intenta nuevamente."
        }
    }

    private fun formatearFecha(iso: String?): String {
        if (iso == null) return ""
        return try {
            LocalDateTime.parse(iso).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
        } catch (e: Exception) {
            iso
        }
    }

    // --- LOGIN Y REGISTRO ---

    fun limpiarError() {
        _mensajeError.value = null
    }

    fun verificarLogin(nombreUsuario: String, clave: String) {
        _mensajeError.value = null
        if (nombreUsuario.isBlank() || clave.isBlank()) {
            _mensajeError.value = "Ingresa usuario y contraseña"
            return
        }
        autenticar { api.login(LoginRequestApi(nombreUsuario.trim(), clave)) }
    }

    fun registrarUsuario(nombreUsuario: String, nombreCompleto: String, clave: String, rol: String) {
        _mensajeError.value = null
        val usuario = nombreUsuario.trim()
        val nombre = nombreCompleto.trim()
        when {
            usuario.length < 4 || usuario.length > 50 ->
                _mensajeError.value = "El usuario debe tener entre 4 y 50 caracteres"
            nombre.isBlank() || nombre.length > 100 ->
                _mensajeError.value = "Ingresa tu nombre completo (máximo 100 caracteres)"
            clave.length < 6 || clave.length > 72 ->
                _mensajeError.value = "La contraseña debe tener entre 6 y 72 caracteres"
            else -> autenticar { api.registrar(RegistroRequestApi(usuario, nombre, clave, rol)) }
        }
    }

    private fun autenticar(llamada: suspend () -> Response<AuthResponseApi>) {
        viewModelScope.launch {
            _cargando.value = true
            try {
                val respuesta = llamada()
                val cuerpo = respuesta.body()
                if (respuesta.isSuccessful && cuerpo != null) {
                    // Datos de otro usuario del mismo teléfono no deben mezclarse con los nuevos
                    localStore.saveReadIds(emptySet())
                    _estudiados.value = emptySet()
                    dao.borrarConsultas()
                    sesion.guardar(cuerpo)
                    _usuarioActual.value = cuerpo
                } else {
                    _mensajeError.value = ApiClient.mensajeDeError(respuesta)
                }
            } catch (e: IOException) {
                _mensajeError.value = "No se pudo conectar con el servidor. Verifica que el backend esté encendido."
            } catch (e: Exception) {
                _mensajeError.value = "Ocurrió un error inesperado. Intenta nuevamente."
            } finally {
                _cargando.value = false
            }
        }
    }

    /** Cierra la sesión y deja el aviso en la pantalla de Login. */
    private fun expirarSesion() {
        cerrarSesion()
        _mensajeError.value = mensajeSesionExpirada
    }

    fun cerrarSesion() {
        sesion.cerrar()
        localStore.saveReadIds(emptySet())
        _estudiados.value = emptySet()
        viewModelScope.launch { dao.borrarConsultas() }
        _usuarioActual.value = null
        _mensajeError.value = null
    }
}
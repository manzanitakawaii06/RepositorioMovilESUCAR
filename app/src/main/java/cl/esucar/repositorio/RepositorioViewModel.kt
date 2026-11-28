package cl.esucar.repositorio

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.esucar.repositorio.data.AppDatabase
import cl.esucar.repositorio.data.Asignatura
import cl.esucar.repositorio.data.ConsultaDocente
import cl.esucar.repositorio.data.MaterialEstudio
import cl.esucar.repositorio.data.TipoMaterial
import cl.esucar.repositorio.data.UnidadTematica
import cl.esucar.repositorio.network.ApiClient
import cl.esucar.repositorio.network.AuthResponseApi
import cl.esucar.repositorio.network.LoginRequestApi
import cl.esucar.repositorio.network.RegistroRequestApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.Response
import java.io.IOException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class RepositorioViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).repositorioDao()
    private val sesion = ApiClient.sesion(application)
    private val api = ApiClient.api(application)

    val asignaturas: StateFlow<List<Asignatura>> = dao.obtenerAsignaturas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val materiales: StateFlow<List<MaterialEstudio>> = dao.obtenerMateriales()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val consultas: StateFlow<List<ConsultaDocente>> = dao.obtenerConsultas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- SESIÓN ---
    private val _usuarioActual = MutableStateFlow(usuarioGuardado())
    val usuarioActual: StateFlow<AuthResponseApi?> = _usuarioActual.asStateFlow()

    private val _mensajeError = MutableStateFlow<String?>(null)
    val mensajeError: StateFlow<String?> = _mensajeError.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private fun usuarioGuardado(): AuthResponseApi? {
        if (!sesion.haySesion()) return null
        return AuthResponseApi(
            token = sesion.token().orEmpty(),
            id = sesion.userId(),
            nombreUsuario = sesion.nombreUsuario(),
            nombreCompleto = sesion.nombreCompleto(),
            rol = sesion.rol()
        )
    }

    fun agregarMaterial(material: MaterialEstudio) {
        viewModelScope.launch { dao.insertarMateriales(listOf(material)) }
    }

    fun agregarConsulta(consulta: ConsultaDocente) {
        viewModelScope.launch { dao.insertarConsultas(listOf(consulta)) }
    }

    // --- SINCRONIZACIÓN CON EL BACKEND ---

    /** Devuelve null si todo salió bien, o el texto del error para mostrarlo. */
    suspend fun sincronizar(): String? {
        try {
            val rAsignaturas = api.asignaturas()
            if (rAsignaturas.code() == 401) {
                cerrarSesion()
                return "Tu sesión expiró. Inicia sesión nuevamente."
            }
            if (!rAsignaturas.isSuccessful) return ApiClient.mensajeDeError(rAsignaturas)

            val rMateriales = api.materiales()
            if (rMateriales.code() == 401) {
                cerrarSesion()
                return "Tu sesión expiró. Inicia sesión nuevamente."
            }
            if (!rMateriales.isSuccessful) return ApiClient.mensajeDeError(rMateriales)

            val asignaturasApi = rAsignaturas.body().orEmpty()
            val materialesApi = rMateriales.body().orEmpty()

            val asignaturasRoom = asignaturasApi.map { a ->
                Asignatura(
                    codigo = a.codigo,
                    nombre = a.nombre,
                    unidades = a.unidades.map { UnidadTematica(it.id, it.titulo, it.descripcion ?: "") },
                    docente = a.docente
                )
            }

            // El material solo trae el id de la unidad; de ahí se deduce la asignatura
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
                        "Este material tiene un archivo PDF adjunto. La descarga para verlo sin conexión se habilita en la siguiente etapa."
                    else
                        "Este material no tiene archivo adjunto.",
                    fechaPublicacion = formatearFecha(m.fechaPublicacion),
                    creadoPor = "Docente"
                )
            }

            dao.borrarAsignaturas()
            dao.insertarAsignaturas(asignaturasRoom)
            dao.borrarMateriales()
            dao.insertarMateriales(materialesRoom)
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

    fun cerrarSesion() {
        sesion.cerrar()
        _usuarioActual.value = null
        _mensajeError.value = null
    }
}
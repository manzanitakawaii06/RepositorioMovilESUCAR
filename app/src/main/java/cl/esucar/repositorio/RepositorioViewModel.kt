package cl.esucar.repositorio

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.esucar.repositorio.data.AppDatabase
import cl.esucar.repositorio.data.Asignatura
import cl.esucar.repositorio.data.ConsultaDocente
import cl.esucar.repositorio.data.DemoData
import cl.esucar.repositorio.data.MaterialEstudio
import cl.esucar.repositorio.network.ApiClient
import cl.esucar.repositorio.network.AuthResponseApi
import cl.esucar.repositorio.network.LoginRequestApi
import cl.esucar.repositorio.network.RegistroRequestApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.Response
import java.io.IOException

class RepositorioViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).repositorioDao()
    private val sesion = ApiClient.sesion(application)
    private val api = ApiClient.api(application)

    val asignaturas: StateFlow<List<Asignatura>> = dao.obtenerAsignaturas()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val materiales: StateFlow<List<MaterialEstudio>> = dao.obtenerMateriales()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val consultas: StateFlow<List<ConsultaDocente>> = dao.obtenerConsultas()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- ESTADOS DE SESIÓN ---

    // Si ya había una sesión guardada en el teléfono, se recupera al abrir la app
    private val _usuarioActual = MutableStateFlow(usuarioGuardado())
    val usuarioActual: StateFlow<AuthResponseApi?> = _usuarioActual.asStateFlow()

    private val _mensajeError = MutableStateFlow<String?>(null)
    val mensajeError: StateFlow<String?> = _mensajeError.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    init {
        viewModelScope.launch {
            if (dao.obtenerAsignaturas().first().isEmpty()) {
                dao.insertarAsignaturas(DemoData.asignaturas)
                dao.insertarMateriales(DemoData.materiales)
                dao.insertarConsultas(DemoData.consultasIniciales)
            }
        }
    }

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

    // --- LOGIN Y REGISTRO CONTRA EL BACKEND ---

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
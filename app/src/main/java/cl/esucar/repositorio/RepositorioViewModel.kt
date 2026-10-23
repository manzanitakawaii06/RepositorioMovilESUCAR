package cl.esucar.repositorio

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.esucar.repositorio.data.AppDatabase
import cl.esucar.repositorio.data.Asignatura
import cl.esucar.repositorio.data.ConsultaDocente
import cl.esucar.repositorio.data.DemoData
import cl.esucar.repositorio.data.MaterialEstudio
import cl.esucar.repositorio.data.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RepositorioViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).repositorioDao()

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

    // --- ESTADOS PARA EL LOGIN ---

    // Guarda el usuario que inició sesión (null significa que nadie ha entrado)
    private val _usuarioActual = MutableStateFlow<Usuario?>(null)
    val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()

    // Guarda mensajes de error ("Contraseña incorrecta", etc.)
    private val _mensajeError = MutableStateFlow<String?>(null)
    val mensajeError: StateFlow<String?> = _mensajeError.asStateFlow()

    init {
        viewModelScope.launch {
            if (dao.obtenerAsignaturas().first().isEmpty()) {
                dao.insertarAsignaturas(DemoData.asignaturas)
                dao.insertarMateriales(DemoData.materiales)
                dao.insertarConsultas(DemoData.consultasIniciales)
            }
        }
    }

    fun agregarMaterial(material: MaterialEstudio) {
        viewModelScope.launch {
            dao.insertarMateriales(listOf(material))
        }
    }

    fun agregarConsulta(consulta: ConsultaDocente) {
        viewModelScope.launch {
            dao.insertarConsultas(listOf(consulta))
        }
    }

    // --- FUNCIONES DE LOGIN Y REGISTRO ---

    fun verificarLogin(nombreUsuario: String, clave: String) {
        viewModelScope.launch {
            _mensajeError.value = null // Limpiamos errores previos

            if (nombreUsuario.isBlank() || clave.isBlank()) {
                _mensajeError.value = "Ingresa usuario y contraseña"
                return@launch
            }

            // Llamamos a SQLite
            val usuarioDb = dao.verificarLogin(nombreUsuario, clave)

            if (usuarioDb != null) {
                _usuarioActual.value = usuarioDb // Login exitoso
            } else {
                _mensajeError.value = "Usuario o contraseña incorrectos"
            }
        }
    }

    fun registrarUsuario(nombreUsuario: String, clave: String, rol: String) {
        viewModelScope.launch {
            _mensajeError.value = null

            if (nombreUsuario.isBlank() || clave.isBlank()) {
                _mensajeError.value = "Debes llenar todos los campos"
                return@launch
            }

            val nuevoUsuario = Usuario(nombreUsuario, clave, rol)
            try {
                // Guardamos en SQLite
                dao.registrarUsuario(nuevoUsuario)
                // Hacemos que entre automáticamente después de registrarse
                _usuarioActual.value = nuevoUsuario
            } catch (e: Exception) {
                _mensajeError.value = "Error al registrar. Intenta con otro nombre."
            }
        }
    }

    fun cerrarSesion() {
        _usuarioActual.value = null
    }
}
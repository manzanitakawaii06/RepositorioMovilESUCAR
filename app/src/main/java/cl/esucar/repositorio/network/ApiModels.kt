package cl.esucar.repositorio.network

data class LoginRequestApi(val nombreUsuario: String, val contrasena: String)

data class RegistroRequestApi(
    val nombreUsuario: String,
    val nombreCompleto: String,
    val contrasena: String,
    val rol: String
)

data class AuthResponseApi(
    val token: String,
    val id: Int,
    val nombreUsuario: String,
    val nombreCompleto: String,
    val rol: String
)

data class UnidadApi(val id: String, val titulo: String, val descripcion: String?)

data class AsignaturaApi(
    val codigo: String,
    val nombre: String,
    val docente: String,
    val unidades: List<UnidadApi>
)

data class MaterialApi(
    val id: Int,
    val titulo: String,
    val tipo: String,
    val idUnidad: String,
    val resumen: String?,
    val tieneArchivo: Boolean,
    val fechaPublicacion: String?
)

data class NuevoMensajeApi(
    val idUnidad: String,
    val idMaterial: Int?,
    val asunto: String,
    val contenido: String
)

data class RespuestaApi(val respuesta: String)

data class MensajeApi(
    val id: Int,
    val emisor: String,
    val receptor: String,
    val idUnidad: String,
    val idMaterial: Int?,
    val asunto: String,
    val contenido: String,
    val fechaHora: String?,
    val respondido: Boolean,
    val respuesta: String?,
    val fechaRespuesta: String?
)

data class ProgresoResumenApi(
    val totalMateriales: Long,
    val estudiados: Long,
    val porcentaje: Int,
    val materialesEstudiados: List<Int>
)

data class ErrorApi(val mensaje: String?)
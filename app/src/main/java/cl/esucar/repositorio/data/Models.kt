package cl.esucar.repositorio.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TipoMaterial(val etiqueta: String) {
    GUIA("Guía"),
    LECTURA("Lectura"),
    PRESENTACION("Presentación"),
    VIDEO("Video enlace");

    companion object {
        fun desdeNombre(nombre: String): TipoMaterial =
            entries.firstOrNull { it.name == nombre } ?: GUIA
    }
}


data class UnidadTematica(
    val id: String,
    val titulo: String,
    val descripcion: String
)

@Entity(tableName = "asignaturas")
data class Asignatura(
    @PrimaryKey val codigo: String,
    val nombre: String,
    val unidades: List<UnidadTematica>,
    val docente: String = "Equipo docente de demostración"
)

@Entity(tableName = "materiales")
data class MaterialEstudio(
    @PrimaryKey val id: String,
    val titulo: String,
    val tipo: TipoMaterial, // Room guardará automáticamente el Enum como texto
    val codigoAsignatura: String,
    val idUnidad: String,
    val resumen: String,
    val contenido: String,
    val fechaPublicacion: String = "Material de demostración",
    val creadoPor: String = "Equipo docente"
)

@Entity(tableName = "consultas")
data class ConsultaDocente(
    @PrimaryKey val id: String, // El ID de la consulta será el ID único
    val emisor: String,
    val receptor: String,
    val codigoAsignatura: String,
    val idUnidad: String,
    val idMaterial: String?,
    val asunto: String,
    val contenido: String,
    val fechaHora: String,
    val respondida: Boolean,
    val respuesta: String? = null,
    val fechaRespuesta: String? = null
)
@Entity(tableName = "usuarios")
data class Usuario(
    @PrimaryKey val nombreUsuario: String,
    val contrasena: String,
    val rol: String // Aquí guardaremos "DOCENTE" o "ESTUDIANTE"
)
package cl.esucar.repositorio.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RepositorioDao {

    // --- ASIGNATURAS ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarAsignaturas(asignaturas: List<Asignatura>)

    @Query("SELECT * FROM asignaturas")
    fun obtenerAsignaturas(): Flow<List<Asignatura>>

    // --- MATERIALES ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarMateriales(materiales: List<MaterialEstudio>)

    @Query("SELECT * FROM materiales")
    fun obtenerMateriales(): Flow<List<MaterialEstudio>>

    @Query("SELECT * FROM materiales WHERE codigoAsignatura = :codigo")
    fun obtenerMaterialesPorAsignatura(codigo: String): Flow<List<MaterialEstudio>>

    // --- CONSULTAS ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarConsultas(consultas: List<ConsultaDocente>)

    @Query("SELECT * FROM consultas")
    fun obtenerConsultas(): Flow<List<ConsultaDocente>>

    // --- USUARIOS (LOGIN) ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun registrarUsuario(usuario: Usuario)

    @Query("SELECT * FROM usuarios WHERE nombreUsuario = :usuario AND contrasena = :clave")
    suspend fun verificarLogin(usuario: String, clave: String): Usuario?
}

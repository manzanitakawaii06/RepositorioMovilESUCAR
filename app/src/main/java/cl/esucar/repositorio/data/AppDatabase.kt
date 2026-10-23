package cl.esucar.repositorio.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

// 1. Declaramos qué clases son tablas
@Database(
    entities = [Asignatura::class, MaterialEstudio::class, ConsultaDocente::class, Usuario::class],
    version = 1,
    exportSchema = false

)
// 2. Le decimos que use el conversor de listas que creamos antes
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    // 3. Vinculamos el DAO
    abstract fun repositorioDao(): RepositorioDao

    // 4. Creamos una única instancia de la base de datos (Singleton)
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "esucar_database" // Nombre del archivo SQLite interno
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
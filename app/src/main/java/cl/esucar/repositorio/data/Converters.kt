package cl.esucar.repositorio.data

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    @TypeConverter
    fun fromUnidadesList(value: List<UnidadTematica>): String {
        val gson = Gson()
        return gson.toJson(value)
    }

    @TypeConverter
    fun toUnidadesList(value: String): List<UnidadTematica> {
        val listType = object : TypeToken<List<UnidadTematica>>() {}.type
        return Gson().fromJson(value, listType)
    }
}
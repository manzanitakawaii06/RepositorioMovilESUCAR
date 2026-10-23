package cl.esucar.repositorio.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class LocalStore(context: Context) {
    private val prefs = context.getSharedPreferences("repositorio_esucar_local", Context.MODE_PRIVATE)

    fun isTeacher(): Boolean = prefs.getBoolean("is_teacher", false)
    fun saveTeacher(value: Boolean) { prefs.edit().putBoolean("is_teacher", value).apply() }
    fun isForceOffline(): Boolean = prefs.getBoolean("force_offline", false)
    fun saveForceOffline(value: Boolean) { prefs.edit().putBoolean("force_offline", value).apply() }

    fun readIds(): Set<String> = prefs.getStringSet("read_ids", emptySet())?.toSet() ?: emptySet()
    fun saveReadIds(ids: Set<String>) { prefs.edit().putStringSet("read_ids", ids.toSet()).apply() }

    fun downloadedIds(): Set<String> = prefs.getStringSet("download_ids", setOf("ADM-M1"))?.toSet() ?: setOf("ADM-M1")
    fun saveDownloadedIds(ids: Set<String>) { prefs.edit().putStringSet("download_ids", ids.toSet()).apply() }

    fun lastSync(): String = prefs.getString("last_sync", "Aún no sincronizado") ?: "Aún no sincronizado"
    fun saveLastSync(value: String) { prefs.edit().putString("last_sync", value).apply() }

    fun loadCustomMaterials(): List<MaterialEstudio> {
        val raw = prefs.getString("custom_materials", null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    add(
                        MaterialEstudio(
                            id = item.optString("id"),
                            titulo = item.optString("titulo"),
                            tipo = TipoMaterial.desdeNombre(item.optString("tipo")),
                            codigoAsignatura = item.optString("codigoAsignatura"),
                            idUnidad = item.optString("idUnidad"),
                            resumen = item.optString("resumen"),
                            contenido = item.optString("contenido"),
                            fechaPublicacion = item.optString("fechaPublicacion"),
                            creadoPor = item.optString("creadoPor", "Docente")
                        )
                    )
                }
            }
        } catch (_: Exception) { emptyList() }
    }

    fun saveCustomMaterials(items: List<MaterialEstudio>) {
        val array = JSONArray()
        items.forEach { material ->
            array.put(JSONObject().apply {
                put("id", material.id)
                put("titulo", material.titulo)
                put("tipo", material.tipo.name)
                put("codigoAsignatura", material.codigoAsignatura)
                put("idUnidad", material.idUnidad)
                put("resumen", material.resumen)
                put("contenido", material.contenido)
                put("fechaPublicacion", material.fechaPublicacion)
                put("creadoPor", material.creadoPor)
            })
        }
        prefs.edit().putString("custom_materials", array.toString()).apply()
    }

    fun loadQueries(): List<ConsultaDocente> {
        val raw = prefs.getString("queries", null)
        if (raw == null) {
            saveQueries(DemoData.consultasIniciales)
            return DemoData.consultasIniciales
        }
        return try {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    add(
                        ConsultaDocente(
                            id = item.optString("id"),
                            emisor = item.optString("emisor"),
                            receptor = item.optString("receptor"),
                            codigoAsignatura = item.optString("codigoAsignatura"),
                            idUnidad = item.optString("idUnidad"),
                            idMaterial = if (item.isNull("idMaterial")) null else item.optString("idMaterial"),
                            asunto = item.optString("asunto"),
                            contenido = item.optString("contenido"),
                            fechaHora = item.optString("fechaHora"),
                            respondida = item.optBoolean("respondida"),
                            respuesta = if (item.isNull("respuesta")) null else item.optString("respuesta"),
                            fechaRespuesta = if (item.isNull("fechaRespuesta")) null else item.optString("fechaRespuesta")
                        )
                    )
                }
            }
        } catch (_: Exception) { DemoData.consultasIniciales }
    }

    fun saveQueries(items: List<ConsultaDocente>) {
        val array = JSONArray()
        items.forEach { consulta ->
            array.put(JSONObject().apply {
                put("id", consulta.id)
                put("emisor", consulta.emisor)
                put("receptor", consulta.receptor)
                put("codigoAsignatura", consulta.codigoAsignatura)
                put("idUnidad", consulta.idUnidad)
                put("idMaterial", consulta.idMaterial)
                put("asunto", consulta.asunto)
                put("contenido", consulta.contenido)
                put("fechaHora", consulta.fechaHora)
                put("respondida", consulta.respondida)
                put("respuesta", consulta.respuesta)
                put("fechaRespuesta", consulta.fechaRespuesta)
            })
        }
        prefs.edit().putString("queries", array.toString()).apply()
    }
}

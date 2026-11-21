package cl.esucar.repositorio.network

import android.content.Context

class SessionStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("esucar_sesion", Context.MODE_PRIVATE)

    fun guardar(auth: AuthResponseApi) {
        prefs.edit()
            .putString("token", auth.token)
            .putInt("id", auth.id)
            .putString("usuario", auth.nombreUsuario)
            .putString("nombre", auth.nombreCompleto)
            .putString("rol", auth.rol)
            .apply()
    }

    fun token(): String? = prefs.getString("token", null)
    fun userId(): Int = prefs.getInt("id", -1)
    fun nombreUsuario(): String = prefs.getString("usuario", "") ?: ""
    fun nombreCompleto(): String = prefs.getString("nombre", "") ?: ""
    fun rol(): String = prefs.getString("rol", "") ?: ""
    fun esDocente(): Boolean = rol() == "DOCENTE"
    fun haySesion(): Boolean = !token().isNullOrBlank()

    fun cerrar() {
        prefs.edit().clear().apply()
    }
}
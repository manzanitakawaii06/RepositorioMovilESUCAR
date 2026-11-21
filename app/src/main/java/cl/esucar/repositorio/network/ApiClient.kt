package cl.esucar.repositorio.network

import android.content.Context
import com.google.gson.Gson
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    // 10.0.2.2 es el "localhost" de tu PC visto desde el emulador
    const val BASE_URL = "http://10.0.2.2:8080/"

    private var retrofit: Retrofit? = null
    private var sesion: SessionStore? = null

    fun sesion(context: Context): SessionStore {
        val actual = sesion
        if (actual != null) return actual
        val nueva = SessionStore(context)
        sesion = nueva
        return nueva
    }

    fun api(context: Context): ApiService {
        val store = sesion(context)
        val actual = retrofit
        if (actual != null) return actual.create(ApiService::class.java)

        val agregarToken = Interceptor { chain ->
            val token = store.token()
            val peticion = if (token.isNullOrBlank()) {
                chain.request()
            } else {
                chain.request().newBuilder()
                    .header("Authorization", "Bearer $token")
                    .build()
            }
            chain.proceed(peticion)
        }

        val log = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        val cliente = OkHttpClient.Builder()
            .addInterceptor(agregarToken)
            .addInterceptor(log)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        val nuevo = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        retrofit = nuevo
        return nuevo.create(ApiService::class.java)
    }

    /** Extrae el texto "mensaje" que devuelve el backend cuando hay un error. */
    fun mensajeDeError(respuesta: Response<*>): String {
        return try {
            val cuerpo = respuesta.errorBody()?.string()
            val msg = Gson().fromJson(cuerpo, ErrorApi::class.java)?.mensaje
            msg ?: when (respuesta.code()) {
                401 -> "Sesión no válida. Inicia sesión nuevamente"
                403 -> "No tienes permiso para esta acción"
                else -> "Error del servidor (${respuesta.code()})"
            }
        } catch (e: Exception) {
            "Error del servidor (${respuesta.code()})"
        }
    }
}
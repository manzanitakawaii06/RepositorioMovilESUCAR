package cl.esucar.repositorio.network

import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming

interface ApiService {

    @POST("api/auth/login")
    suspend fun login(@Body req: LoginRequestApi): Response<AuthResponseApi>

    @POST("api/auth/register")
    suspend fun registrar(@Body req: RegistroRequestApi): Response<AuthResponseApi>

    @GET("api/asignaturas")
    suspend fun asignaturas(): Response<List<AsignaturaApi>>

    @GET("api/materiales")
    suspend fun materiales(@Query("unidad") unidad: String? = null): Response<List<MaterialApi>>

    @Multipart
    @POST("api/materiales")
    suspend fun crearMaterial(
        @Part("titulo") titulo: RequestBody,
        @Part("tipo") tipo: RequestBody,
        @Part("idUnidad") idUnidad: RequestBody,
        @Part("resumen") resumen: RequestBody?,
        @Part archivo: MultipartBody.Part?
    ): Response<MaterialApi>

    @Streaming
    @GET("api/materiales/{id}/archivo")
    suspend fun descargarArchivo(@Path("id") id: Int): Response<ResponseBody>

    @GET("api/mensajes")
    suspend fun mensajes(): Response<List<MensajeApi>>

    @POST("api/mensajes")
    suspend fun enviarMensaje(@Body req: NuevoMensajeApi): Response<MensajeApi>

    @POST("api/mensajes/{id}/respuesta")
    suspend fun responder(@Path("id") id: Int, @Body req: RespuestaApi): Response<MensajeApi>

    @GET("api/progreso")
    suspend fun progreso(): Response<ProgresoResumenApi>

    @POST("api/progreso/{materialId}")
    suspend fun marcarEstudiado(@Path("materialId") materialId: Int): Response<ProgresoResumenApi>
}
package com.example.dsy1105_007d_2026.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import com.google.gson.JsonParser
import retrofit2.HttpException
import retrofit2.http.PUT
import retrofit2.http.Path
import com.example.dsy1105_007d_2026.data.model.EstadoOportunidad
import com.example.dsy1105_007d_2026.data.model.PotencialComercial
import com.example.dsy1105_007d_2026.data.model.Prioridad
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import com.example.dsy1105_007d_2026.domain.AppException
import com.example.dsy1105_007d_2026.domain.CredencialesInvalidasException
import com.example.dsy1105_007d_2026.domain.ErrorServidorException
import com.example.dsy1105_007d_2026.domain.SinConexionException
import java.io.IOException

// Respuestas y peticiones (mismos nombres que el JSON del backend)
data class LoginRequest(val usuario: String, val clave: String)
data class RegistroRequest(val usuario: String, val nombre: String, val correo: String, val clave: String)
data class RecuperarRequest(val correo: String)
data class RecuperarResponse(val claveTemporal: String, val mensaje: String)
data class PerfilRequest(val nombre: String, val correo: String, val clave: String? = null)
data class UsuarioResponse(
    val id: Long,
    val usuario: String,
    val nombre: String,
    val correo: String,
    val rol: String
)

interface UsuariosApi {
    @POST("api/usuarios/login")
    suspend fun login(@Body request: LoginRequest): UsuarioResponse

    @POST("api/usuarios/registro")
    suspend fun registro(@Body request: RegistroRequest): UsuarioResponse

    @POST("api/usuarios/recuperar")
    suspend fun recuperar(@Body request: RecuperarRequest): RecuperarResponse

    @PUT("api/usuarios/{id}")
    suspend fun perfil(@Path("id") id: Long, @Body request: PerfilRequest): UsuarioResponse
}
data class OportunidadDto(
    val id: Long = 0,
    val nombreOportunidad: String,
    val tipo: String,
    val descripcion: String,
    val fuenteDeDescripcion: String,
    val prioridad: Prioridad,
    val potencialComercial: PotencialComercial,
    val observaciones: String,
    val estado: EstadoOportunidad,
    val fecha: String,
    val comuna: String,
    val organizacion: String,
    val contacto: String,
    val publicoEsperado: String,
    val responsable: String
)
data class FeriadoDto(val date: String, val localName: String, val name: String)

interface FeriadosApi {
    @GET("api/v3/PublicHolidays/{anio}/CL")
    suspend fun feriados(@Path("anio") anio: Int): List<FeriadoDto>
}

data class HistorialDto(
    val id: Long,
    val oportunidadId: Long,
    val descripcion: String,
    val fecha: String,
    val usuario: String
)

interface OportunidadesApi {
    @GET("api/oportunidades")
    suspend fun listar(): List<OportunidadDto>

    @POST("api/oportunidades")
    suspend fun crear(
        @Body o: OportunidadDto,
        @Header("X-Usuario") usuario: String
    ): OportunidadDto

    @PUT("api/oportunidades/{id}")
    suspend fun actualizar(
        @Path("id") id: Long,
        @Body o: OportunidadDto,
        @Header("X-Usuario") usuario: String
    ): OportunidadDto

    @DELETE("api/oportunidades/{id}")
    suspend fun eliminar(@Path("id") id: Long)

    @GET("api/oportunidades/{id}/historial")
    suspend fun historial(@Path("id") id: Long): List<HistorialDto>
}

object ApiClient {
    // Celular real: la IP de tu PC. Emulador: "10.0.2.2"
    private const val IP = "192.168.1.16"

    private fun retrofit(puerto: Int) = Retrofit.Builder()
        .baseUrl("http://$IP:$puerto/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val usuarios: UsuariosApi by lazy { retrofit(8081).create(UsuariosApi::class.java) }

    val oportunidades: OportunidadesApi by lazy { retrofit(8082).create(OportunidadesApi::class.java) }
    // API externa pública (feriados de Chile), por https
    val feriados: FeriadosApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://date.nager.at/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FeriadosApi::class.java)
    }
}
fun Throwable.mensajeApi(): String = when (this) {
    is HttpException -> try {
        JsonParser.parseString(response()?.errorBody()?.string())
            .asJsonObject.get("mensaje").asString
    } catch (e: Exception) {
        "Error del servidor (${code()})"
    }
    else -> "No se pudo conectar con el servidor"
}

// Traduce cualquier error de red a una excepción de la aplicación
fun Throwable.aAppException(): AppException = when (this) {
    is AppException -> this
    is HttpException ->
        if (code() == 401) CredencialesInvalidasException() else ErrorServidorException(mensajeApi())
    is IOException -> SinConexionException()
    else -> ErrorServidorException(message ?: "Error inesperado")
}
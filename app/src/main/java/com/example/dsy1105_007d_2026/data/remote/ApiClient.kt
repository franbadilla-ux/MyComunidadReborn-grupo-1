package com.example.dsy1105_007d_2026.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import com.google.gson.JsonParser
import retrofit2.HttpException
import retrofit2.http.PUT
import retrofit2.http.Path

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

object ApiClient {
    // Celular real: la IP de tu PC. Emulador: "10.0.2.2"
    private const val IP = "192.168.1.16"

    val usuarios: UsuariosApi by lazy {
        Retrofit.Builder()
            .baseUrl("http://$IP:8081/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(UsuariosApi::class.java)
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
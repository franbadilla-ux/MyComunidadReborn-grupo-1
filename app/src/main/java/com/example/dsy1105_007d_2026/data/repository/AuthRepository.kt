package com.example.dsy1105_007d_2026.data.repository

import com.example.dsy1105_007d_2026.data.remote.ApiClient
import com.example.dsy1105_007d_2026.data.remote.LoginRequest
import com.example.dsy1105_007d_2026.data.remote.UsuarioResponse
import com.example.dsy1105_007d_2026.data.remote.UsuariosApi
import com.example.dsy1105_007d_2026.data.remote.aAppException

class AuthRepository(
    private val api: UsuariosApi = ApiClient.usuarios
) {

    // Valida contra el backend. Si falla, lanza una AppException.
    suspend fun login(username: String, password: String): UsuarioResponse =
        try {
            api.login(LoginRequest(username.trim(), password))
        } catch (e: Exception) {
            throw e.aAppException()
        }
}
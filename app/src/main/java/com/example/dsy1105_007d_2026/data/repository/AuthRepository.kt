package com.example.dsy1105_007d_2026.data.repository

import com.example.dsy1105_007d_2026.data.remote.ApiClient
import com.example.dsy1105_007d_2026.data.remote.LoginRequest
import com.example.dsy1105_007d_2026.data.remote.UsuarioResponse

class AuthRepository {

    // Ahora valida contra el backend. Si falla, lanza una excepción (401, sin red, etc.)
    suspend fun login(username: String, password: String): UsuarioResponse =
        ApiClient.usuarios.login(LoginRequest(username.trim(), password))
}
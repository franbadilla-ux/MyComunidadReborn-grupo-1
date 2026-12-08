package com.example.dsy1105_007d_2026.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dsy1105_007d_2026.data.remote.ApiClient
import com.example.dsy1105_007d_2026.data.remote.PerfilRequest
import com.example.dsy1105_007d_2026.data.remote.Sesion
import com.example.dsy1105_007d_2026.data.remote.mensajeApi
import kotlinx.coroutines.launch
import com.example.dsy1105_007d_2026.data.remote.UsuariosApi

class PerfilViewModel(
    private val api: UsuariosApi = ApiClient.usuarios
) : ViewModel() {

    var nombre by mutableStateOf(Sesion.usuario?.nombre ?: "")
        private set
    var correo by mutableStateOf(Sesion.usuario?.correo ?: "")
        private set
    var clave by mutableStateOf("")
        private set

    var errorNombre by mutableStateOf<String?>(null)
        private set
    var errorCorreo by mutableStateOf<String?>(null)
        private set
    var errorClave by mutableStateOf<String?>(null)
        private set
    var errorServidor by mutableStateOf<String?>(null)
        private set
    var mensaje by mutableStateOf<String?>(null)
        private set
    var cargando by mutableStateOf(false)
        private set

    fun onNombreChange(v: String) { nombre = v; errorNombre = null; mensaje = null }
    fun onCorreoChange(v: String) { correo = v; errorCorreo = null; mensaje = null }
    fun onClaveChange(v: String) { clave = v; errorClave = null; mensaje = null }

    fun guardar() {
        val actual = Sesion.usuario ?: return

        errorNombre = if (nombre.isBlank()) "Campo obligatorio" else null
        errorCorreo = if (!correo.contains("@")) "Correo inválido" else null
        errorClave = if (clave.isNotEmpty() && clave.length < 6)
            "Debe tener al menos 6 caracteres" else null
        if (errorNombre != null || errorCorreo != null || errorClave != null) return

        cargando = true
        mensaje = null
        errorServidor = null
        viewModelScope.launch {
            try {
                val nuevo = api.perfil(
                    actual.id,
                    PerfilRequest(nombre.trim(), correo.trim(), clave.ifBlank { null })
                )
                Sesion.usuario = nuevo
                clave = ""
                mensaje = "Perfil actualizado"
            } catch (e: Exception) {
                errorServidor = e.mensajeApi()
            }
            cargando = false
        }
    }
}
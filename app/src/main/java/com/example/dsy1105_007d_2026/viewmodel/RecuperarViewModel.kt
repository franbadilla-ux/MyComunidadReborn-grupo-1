package com.example.dsy1105_007d_2026.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dsy1105_007d_2026.data.remote.ApiClient
import com.example.dsy1105_007d_2026.data.remote.RecuperarRequest
import com.example.dsy1105_007d_2026.data.remote.mensajeApi
import kotlinx.coroutines.launch
import com.example.dsy1105_007d_2026.data.remote.UsuariosApi

class RecuperarViewModel(
    private val api: UsuariosApi = ApiClient.usuarios
) : ViewModel() {

    var correo by mutableStateOf("")
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var resultado by mutableStateOf<String?>(null)
        private set
    var cargando by mutableStateOf(false)
        private set

    fun onCorreoChange(valor: String) {
        correo = valor
        error = null
        resultado = null
    }

    fun enviar() {
        if (!correo.contains("@")) {
            error = "Correo inválido"
            return
        }
        cargando = true
        viewModelScope.launch {
            try {
                val r = api.recuperar(RecuperarRequest(correo.trim()))
                resultado = "Tu clave temporal es: ${r.claveTemporal}"
            } catch (e: Exception) {
                error = e.mensajeApi()
            }
            cargando = false
        }
    }
}
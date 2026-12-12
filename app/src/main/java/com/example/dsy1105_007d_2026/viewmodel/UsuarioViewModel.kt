package com.example.dsy1105_007d_2026.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dsy1105_007d_2026.data.local.UsuarioDatabase
import com.example.dsy1105_007d_2026.data.local.UsuarioEntity
import com.example.dsy1105_007d_2026.data.model.UsuarioErrores
import com.example.dsy1105_007d_2026.data.model.UsuarioUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.dsy1105_007d_2026.data.remote.ApiClient
import com.example.dsy1105_007d_2026.data.remote.RegistroRequest
import com.example.dsy1105_007d_2026.data.remote.mensajeApi
import com.example.dsy1105_007d_2026.data.remote.UsuariosApi


// Agregar
class UsuarioViewModel(
    private val api: UsuariosApi = ApiClient.usuarios
) : ViewModel() {





    // Estado interno mutable
    private val _estado = MutableStateFlow(UsuarioUiState())

    // Estado expuesto para la UI
    val estado: StateFlow<UsuarioUiState> = _estado

    // Actualiza el campo nombre y limpia su error
    fun onNombreChange(valor: String) {
        _estado.update {
            it.copy(
                nombre = valor,
                errores = it.errores.copy(nombre = null)
            )
        }
    }

    fun onUsuarioChange(valor: String) {
        _estado.update { it.copy(usuario = valor,
            errores = it.errores.copy(usuario = null)) }
    }

    // Actualiza el campo correo
    fun onCorreoChange(valor: String) {
        _estado.update {
            it.copy(
                correo = valor,
                errores = it.errores.copy(correo = null)
            )
        }
    }

    // Actualiza el campo clave
    fun onClaveChange(valor: String) {
        _estado.update {
            it.copy(
                clave = valor,
                errores = it.errores.copy(clave = null)
            )
        }
    }

    // Actualiza el campo dirección
    fun onDireccionChange(valor: String) {
        _estado.update {
            it.copy(
                direccion = valor,
                errores = it.errores.copy(direccion = null)
            )
        }
    }

    // Actualiza checkbox de aceptación
    fun onAceptarTerminosChange(valor: Boolean) {
        _estado.update {
            it.copy(
                aceptaTerminos = valor,
                errores = it.errores.copy(terminos = null)
            )
        }
    }

    // Validación global del formulario
    fun validarFormulario(): Boolean {
        val e = _estado.value
        val errores = UsuarioErrores(
            usuario = if (e.usuario.isBlank()) "Campo obligatorio" else null,
            nombre = if (e.nombre.isBlank()) "Campo obligatorio" else null,
            correo = if (!e.correo.contains("@")) "Correo inválido" else null,
            clave = if (e.clave.length < 6) "Debe tener al menos 6 caracteres" else null,
            direccion = if (e.direccion.isBlank()) "Campo obligatorio" else null,
            terminos = if (!e.aceptaTerminos) "Debes aceptar los términos" else null
        )
        val hayErrores = listOfNotNull(
            errores.usuario, errores.nombre, errores.correo,
            errores.clave, errores.direccion, errores.terminos
        ).isNotEmpty()

        _estado.update { it.copy(errores = errores) }
        return !hayErrores
    }

    // Agregar
    // Guarda en Room
    fun guardar(onListo: () -> Unit) {
        if (!validarFormulario()) return
        val a = _estado.value
        _estado.update { it.copy(cargando = true, errorServidor = null) }
        viewModelScope.launch {
            try {
                api.registro(
                    RegistroRequest(a.usuario.trim(), a.nombre.trim(), a.correo.trim(), a.clave)
                )
                _estado.value = UsuarioUiState()   // limpia el formulario
                onListo()
            } catch (e: Exception) {
                _estado.update { it.copy(cargando = false, errorServidor = e.mensajeApi()) }
            }
        }
    }
//Hasta aqui

}//fin viewmodel
package com.example.dsy1105_007d_2026.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.dsy1105_007d_2026.data.model.LoginUiState
import com.example.dsy1105_007d_2026.data.repository.AuthRepository
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import retrofit2.HttpException

class LoginViewModel (
    private val repo: AuthRepository= AuthRepository()
): ViewModel(){

    var uiState by mutableStateOf(LoginUiState())
        private set

    fun onUsernameChange(value:String){
        uiState=uiState.copy(username=value, error=null)
    }

    fun onPaswwordChange(value:String){
        uiState=uiState.copy(password = value, error=null)
    }

    fun submit(onSucess: (String) -> Unit ){

        uiState = uiState.copy(isLoading = true, error = null)

        viewModelScope.launch {
            try {
                val usuario = repo.login(uiState.username.trim(), uiState.password)
                uiState = uiState.copy(isLoading = false)
                onSucess(usuario.rol.lowercase())   // admin, ejecutivo, supervisor, coordinador
            } catch (e: HttpException) {
                uiState = uiState.copy(isLoading = false, error = "Usuario o contraseña incorrectos")
            } catch (e: Exception) {
                uiState = uiState.copy(isLoading = false, error = "No se pudo conectar con el servidor")
            }
        }
    }
}// fin view model
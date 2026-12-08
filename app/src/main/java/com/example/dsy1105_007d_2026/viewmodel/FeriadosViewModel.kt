package com.example.dsy1105_007d_2026.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dsy1105_007d_2026.data.remote.ApiClient
import com.example.dsy1105_007d_2026.data.remote.FeriadoDto
import kotlinx.coroutines.launch
import java.util.Calendar

class FeriadosViewModel : ViewModel() {

    var feriados by mutableStateOf<List<FeriadoDto>>(emptyList())
        private set
    var cargando by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    init { cargar() }

    fun cargar() {
        cargando = true
        error = null
        viewModelScope.launch {
            try {
                val anio = Calendar.getInstance().get(Calendar.YEAR)
                feriados = ApiClient.feriados.feriados(anio)
            } catch (e: Exception) {
                error = "No se pudieron cargar los feriados. Revisa tu conexión a internet."
            }
            cargando = false
        }
    }
}

package com.example.dsy1105_007d_2026

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import retrofit2.HttpException
import retrofit2.Response

// Reemplaza el hilo principal de Android por uno de prueba.
// Así las corrutinas de los ViewModel (viewModelScope) se ejecutan al instante en los tests.
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    private val dispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestWatcher() {

    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

// Crea un error HTTP como el que devuelve el backend: {"mensaje": "..."}
fun errorHttp(codigo: Int, mensaje: String): HttpException {
    val cuerpo = "{\"mensaje\":\"$mensaje\"}".toResponseBody("application/json".toMediaType())
    return HttpException(Response.error<Any>(codigo, cuerpo))
}

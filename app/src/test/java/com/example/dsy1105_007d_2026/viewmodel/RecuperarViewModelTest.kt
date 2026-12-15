package com.example.dsy1105_007d_2026.viewmodel

import com.example.dsy1105_007d_2026.MainDispatcherRule
import com.example.dsy1105_007d_2026.data.remote.RecuperarRequest
import com.example.dsy1105_007d_2026.data.remote.RecuperarResponse
import com.example.dsy1105_007d_2026.data.remote.UsuariosApi
import com.example.dsy1105_007d_2026.errorHttp
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class RecuperarViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val api = mockk<UsuariosApi>()
    private val vm = RecuperarViewModel(api)

    @Test
    fun `un correo sin arroba muestra error y no llama al servidor`() {
        vm.onCorreoChange("correo-malo")

        vm.enviar()

        assertEquals("Correo inválido", vm.error)
        coVerify(exactly = 0) { api.recuperar(any()) }
    }

    @Test
    fun `un correo valido muestra la clave temporal`() {
        coEvery { api.recuperar(RecuperarRequest("ana@correo.cl")) } returns
            RecuperarResponse("AbC12345", "Clave temporal generada")
        vm.onCorreoChange("  ana@correo.cl ")

        vm.enviar()

        assertEquals("Tu clave temporal es: AbC12345", vm.resultado)
        assertNull(vm.error)
        assertFalse(vm.cargando)
    }

    @Test
    fun `si el correo no existe muestra el mensaje del servidor`() {
        coEvery { api.recuperar(any()) } throws errorHttp(404, "No existe una cuenta con ese correo")
        vm.onCorreoChange("nadie@correo.cl")

        vm.enviar()

        assertEquals("No existe una cuenta con ese correo", vm.error)
        assertNull(vm.resultado)
        assertFalse(vm.cargando)
    }

    @Test
    fun `sin conexion muestra el mensaje de conexion`() {
        coEvery { api.recuperar(any()) } throws IOException("sin red")
        vm.onCorreoChange("ana@correo.cl")

        vm.enviar()

        assertEquals("No se pudo conectar con el servidor", vm.error)
    }

    @Test
    fun `escribir de nuevo borra el resultado y el error`() {
        coEvery { api.recuperar(any()) } returns RecuperarResponse("AbC12345", "ok")
        vm.onCorreoChange("ana@correo.cl")
        vm.enviar()

        vm.onCorreoChange("ana@correo.cl.")

        assertNull(vm.resultado)
        assertNull(vm.error)
    }
}

package com.example.dsy1105_007d_2026.viewmodel

import com.example.dsy1105_007d_2026.MainDispatcherRule
import com.example.dsy1105_007d_2026.data.remote.RegistroRequest
import com.example.dsy1105_007d_2026.data.remote.UsuarioResponse
import com.example.dsy1105_007d_2026.data.remote.UsuariosApi
import com.example.dsy1105_007d_2026.errorHttp
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class UsuarioViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val api = mockk<UsuariosApi>()
    private val vm = UsuarioViewModel(api)

    private fun llenarFormulario() {
        vm.onUsuarioChange("prueba")
        vm.onNombreChange("Prueba Uno")
        vm.onCorreoChange("prueba@correo.cl")
        vm.onClaveChange("123456")
        vm.onDireccionChange("Calle 1")
        vm.onAceptarTerminosChange(true)
    }

    @Test
    fun `un formulario vacio no es valido y marca cada campo`() {
        val valido = vm.validarFormulario()

        val errores = vm.estado.value.errores
        assertFalse(valido)
        assertEquals("Campo obligatorio", errores.usuario)
        assertEquals("Campo obligatorio", errores.nombre)
        assertEquals("Correo inválido", errores.correo)
        assertEquals("Debe tener al menos 6 caracteres", errores.clave)
        assertEquals("Campo obligatorio", errores.direccion)
        assertEquals("Debes aceptar los términos", errores.terminos)
    }

    @Test
    fun `un formulario completo es valido`() {
        llenarFormulario()

        assertTrue(vm.validarFormulario())
    }

    @Test
    fun `escribir en un campo borra su error`() {
        vm.validarFormulario()

        vm.onNombreChange("Ana")

        assertNull(vm.estado.value.errores.nombre)
        assertEquals("Ana", vm.estado.value.nombre)
    }

    @Test
    fun `aceptar los terminos borra su error`() {
        vm.validarFormulario()

        vm.onAceptarTerminosChange(true)

        assertNull(vm.estado.value.errores.terminos)
        assertTrue(vm.estado.value.aceptaTerminos)
    }

    @Test
    fun `guardar con errores no llama al servidor ni navega`() {
        var navego = false

        vm.guardar { navego = true }

        assertFalse(navego)
        coVerify(exactly = 0) { api.registro(any()) }
    }

    @Test
    fun `guardar correcto registra en el servidor, navega y limpia el formulario`() {
        coEvery { api.registro(RegistroRequest("prueba", "Prueba Uno", "prueba@correo.cl", "123456")) } returns
            UsuarioResponse(5, "prueba", "Prueba Uno", "prueba@correo.cl", "EJECUTIVO")
        llenarFormulario()

        var navego = false
        vm.guardar { navego = true }

        assertTrue(navego)
        assertEquals("", vm.estado.value.usuario)
        assertFalse(vm.estado.value.cargando)
    }

    @Test
    fun `si el usuario ya existe muestra el mensaje del servidor y no navega`() {
        coEvery { api.registro(any()) } throws errorHttp(409, "El usuario ya existe")
        llenarFormulario()

        var navego = false
        vm.guardar { navego = true }

        assertFalse(navego)
        assertEquals("El usuario ya existe", vm.estado.value.errorServidor)
        assertFalse(vm.estado.value.cargando)
        assertEquals("prueba", vm.estado.value.usuario)
    }
}

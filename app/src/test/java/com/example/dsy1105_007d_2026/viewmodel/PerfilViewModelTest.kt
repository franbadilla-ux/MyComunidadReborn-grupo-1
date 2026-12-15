package com.example.dsy1105_007d_2026.viewmodel

import com.example.dsy1105_007d_2026.MainDispatcherRule
import com.example.dsy1105_007d_2026.data.remote.PerfilRequest
import com.example.dsy1105_007d_2026.data.remote.Sesion
import com.example.dsy1105_007d_2026.data.remote.UsuarioResponse
import com.example.dsy1105_007d_2026.data.remote.UsuariosApi
import com.example.dsy1105_007d_2026.errorHttp
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class PerfilViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val api = mockk<UsuariosApi>()
    private val actual = UsuarioResponse(1, "ana", "Ana Perez", "ana@correo.cl", "EJECUTIVO")
    private lateinit var vm: PerfilViewModel

    @Before
    fun setUp() {
        Sesion.usuario = actual
        vm = PerfilViewModel(api)
    }

    @After
    fun tearDown() {
        Sesion.usuario = null
    }

    @Test
    fun `al abrir carga los datos del usuario de la sesion`() {
        assertEquals("Ana Perez", vm.nombre)
        assertEquals("ana@correo.cl", vm.correo)
        assertEquals("", vm.clave)
    }

    @Test
    fun `un nombre vacio da error y no llama al servidor`() {
        vm.onNombreChange("  ")

        vm.guardar()

        assertEquals("Campo obligatorio", vm.errorNombre)
        coVerify(exactly = 0) { api.perfil(any(), any()) }
    }

    @Test
    fun `un correo sin arroba da error`() {
        vm.onCorreoChange("correo-malo")

        vm.guardar()

        assertEquals("Correo inválido", vm.errorCorreo)
        coVerify(exactly = 0) { api.perfil(any(), any()) }
    }

    @Test
    fun `una clave corta da error`() {
        vm.onClaveChange("123")

        vm.guardar()

        assertEquals("Debe tener al menos 6 caracteres", vm.errorClave)
        coVerify(exactly = 0) { api.perfil(any(), any()) }
    }

    @Test
    fun `guardar sin clave nueva envia la clave como nula y actualiza la sesion`() {
        val nuevo = actual.copy(nombre = "Ana Maria")
        coEvery { api.perfil(eq(1L), eq(PerfilRequest("Ana Maria", "ana@correo.cl", null))) } returns nuevo
        vm.onNombreChange("Ana Maria")

        vm.guardar()

        assertEquals("Perfil actualizado", vm.mensaje)
        assertEquals(nuevo, Sesion.usuario)
        assertFalse(vm.cargando)
        assertNull(vm.errorServidor)
    }

    @Test
    fun `guardar con clave nueva la envia y luego la limpia`() {
        coEvery { api.perfil(eq(1L), eq(PerfilRequest("Ana Perez", "ana@correo.cl", "nueva123"))) } returns actual
        vm.onClaveChange("nueva123")

        vm.guardar()

        coVerify { api.perfil(1L, PerfilRequest("Ana Perez", "ana@correo.cl", "nueva123")) }
        assertEquals("", vm.clave)
        assertEquals("Perfil actualizado", vm.mensaje)
    }

    @Test
    fun `si el correo ya existe muestra el mensaje del servidor`() {
        coEvery { api.perfil(any(), any()) } throws errorHttp(409, "El correo ya está registrado")
        vm.onCorreoChange("otro@correo.cl")

        vm.guardar()

        assertEquals("El correo ya está registrado", vm.errorServidor)
        assertNull(vm.mensaje)
        assertFalse(vm.cargando)
    }

    @Test
    fun `sin sesion no llama al servidor`() {
        Sesion.usuario = null

        vm.guardar()

        coVerify(exactly = 0) { api.perfil(any(), any()) }
    }
}

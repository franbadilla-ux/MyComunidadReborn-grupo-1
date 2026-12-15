package com.example.dsy1105_007d_2026.viewmodel

import com.example.dsy1105_007d_2026.MainDispatcherRule
import com.example.dsy1105_007d_2026.data.remote.Sesion
import com.example.dsy1105_007d_2026.data.remote.UsuarioResponse
import com.example.dsy1105_007d_2026.data.repository.AuthRepository
import com.example.dsy1105_007d_2026.domain.CredencialesInvalidasException
import com.example.dsy1105_007d_2026.domain.SinConexionException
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

class LoginViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repo = mockk<AuthRepository>()
    private lateinit var vm: LoginViewModel

    private val usuario = UsuarioResponse(1, "ejecutivo", "Eje", "e@c.cl", "EJECUTIVO")

    @Before
    fun setUp() {
        Sesion.usuario = null
        vm = LoginViewModel(repo)
    }

    @After
    fun tearDown() {
        Sesion.usuario = null
    }

    @Test
    fun `login correcto guarda la sesion y entrega el rol en minuscula`() {
        coEvery { repo.login("ejecutivo", "2662") } returns usuario
        vm.onUsernameChange("ejecutivo")
        vm.onPaswwordChange("2662")

        var rolRecibido: String? = null
        vm.submit { rolRecibido = it }

        assertEquals("ejecutivo", rolRecibido)
        assertEquals(usuario, Sesion.usuario)
        assertFalse(vm.uiState.isLoading)
        assertNull(vm.uiState.error)
    }

    @Test
    fun `el nombre de usuario se envia sin espacios`() {
        coEvery { repo.login(any(), any()) } returns usuario
        vm.onUsernameChange("  ejecutivo  ")
        vm.onPaswwordChange("2662")

        vm.submit { }

        coVerify { repo.login("ejecutivo", "2662") }
    }

    @Test
    fun `credenciales invalidas muestran el mensaje y no guardan sesion`() {
        coEvery { repo.login(any(), any()) } throws CredencialesInvalidasException()
        vm.onUsernameChange("ejecutivo")
        vm.onPaswwordChange("mala")

        var navego = false
        vm.submit { navego = true }

        assertFalse(navego)
        assertEquals("Usuario o contraseña incorrectos", vm.uiState.error)
        assertNull(Sesion.usuario)
        assertFalse(vm.uiState.isLoading)
    }

    @Test
    fun `sin conexion muestra el mensaje de conexion`() {
        coEvery { repo.login(any(), any()) } throws SinConexionException()
        vm.onUsernameChange("ejecutivo")
        vm.onPaswwordChange("2662")

        vm.submit { }

        assertEquals("No se pudo conectar con el servidor", vm.uiState.error)
        assertFalse(vm.uiState.isLoading)
    }

    @Test
    fun `escribir en un campo borra el error anterior`() {
        coEvery { repo.login(any(), any()) } throws CredencialesInvalidasException()
        vm.onUsernameChange("a")
        vm.onPaswwordChange("b")
        vm.submit { }

        vm.onUsernameChange("ab")

        assertNull(vm.uiState.error)
        assertEquals("ab", vm.uiState.username)
    }

    @Test
    fun `cambiar la contrasena actualiza el estado y borra el error`() {
        vm.onPaswwordChange("123456")

        assertEquals("123456", vm.uiState.password)
        assertNull(vm.uiState.error)
    }
}

package com.example.dsy1105_007d_2026.data.repository

import com.example.dsy1105_007d_2026.data.remote.LoginRequest
import com.example.dsy1105_007d_2026.data.remote.UsuarioResponse
import com.example.dsy1105_007d_2026.data.remote.UsuariosApi
import com.example.dsy1105_007d_2026.domain.CredencialesInvalidasException
import com.example.dsy1105_007d_2026.domain.ErrorServidorException
import com.example.dsy1105_007d_2026.domain.SinConexionException
import com.example.dsy1105_007d_2026.errorHttp
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class AuthRepositoryTest {

    private val api = mockk<UsuariosApi>()
    private val repo = AuthRepository(api)

    private val usuario = UsuarioResponse(1, "ejecutivo", "Eje", "e@c.cl", "EJECUTIVO")

    @Test
    fun `login correcto devuelve el usuario y limpia espacios del nombre`() = runTest {
        coEvery { api.login(LoginRequest("ejecutivo", "2662")) } returns usuario

        val resultado = repo.login("  ejecutivo ", "2662")

        assertEquals(usuario, resultado)
        coVerify { api.login(LoginRequest("ejecutivo", "2662")) }
    }

    @Test
    fun `un 401 se traduce a CredencialesInvalidasException`() = runTest {
        coEvery { api.login(any()) } throws errorHttp(401, "Credenciales inválidas")

        val error = runCatching { repo.login("a", "b") }.exceptionOrNull()

        assertTrue(error is CredencialesInvalidasException)
        assertEquals("Usuario o contraseña incorrectos", error?.message)
    }

    @Test
    fun `otro error del servidor conserva el mensaje del backend`() = runTest {
        coEvery { api.login(any()) } throws errorHttp(500, "Falla interna")

        val error = runCatching { repo.login("a", "b") }.exceptionOrNull()

        assertTrue(error is ErrorServidorException)
        assertEquals("Falla interna", error?.message)
    }

    @Test
    fun `un error de red se traduce a SinConexionException`() = runTest {
        coEvery { api.login(any()) } throws IOException("sin red")

        val error = runCatching { repo.login("a", "b") }.exceptionOrNull()

        assertTrue(error is SinConexionException)
        assertEquals("No se pudo conectar con el servidor", error?.message)
    }
}

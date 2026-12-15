package com.example.dsy1105_007d_2026.data.repository

import com.example.dsy1105_007d_2026.data.local.HistorialDao
import com.example.dsy1105_007d_2026.data.local.OportunidadDao
import com.example.dsy1105_007d_2026.data.local.OportunidadEntity
import com.example.dsy1105_007d_2026.data.model.EstadoOportunidad
import com.example.dsy1105_007d_2026.data.model.PotencialComercial
import com.example.dsy1105_007d_2026.data.model.Prioridad
import com.example.dsy1105_007d_2026.data.remote.HistorialDto
import com.example.dsy1105_007d_2026.data.remote.OportunidadDto
import com.example.dsy1105_007d_2026.data.remote.OportunidadesApi
import com.example.dsy1105_007d_2026.data.remote.Sesion
import com.example.dsy1105_007d_2026.data.remote.UsuarioResponse
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class OportunidadRepositoryTest {

    private val dao = mockk<OportunidadDao>(relaxed = true)
    private val historialDao = mockk<HistorialDao>(relaxed = true)
    private val api = mockk<OportunidadesApi>()
    private lateinit var repo: OportunidadRepository

    private fun dto(id: Long) = OportunidadDto(
        id = id,
        nombreOportunidad = "Feria andina",
        tipo = "Feria",
        descripcion = "Stand",
        fuenteDeDescripcion = "Web",
        prioridad = Prioridad.ALTA,
        potencialComercial = PotencialComercial.MEDIO,
        observaciones = "",
        estado = EstadoOportunidad.EVENTO_IDENTIFICADO,
        fecha = "",
        comuna = "",
        organizacion = "",
        contacto = "",
        publicoEsperado = "",
        responsable = ""
    )

    private fun entidad(id: Long = 0) = OportunidadEntity(
        id = id,
        nombreOportunidad = "Feria andina",
        tipo = "Feria",
        descripcion = "Stand",
        fuente_de_descripcion = "Web",
        prioridad = Prioridad.ALTA,
        potencialComercial = PotencialComercial.MEDIO,
        observaciones = ""
    )

    @Before
    fun setUp() {
        Sesion.usuario = null
        every { dao.getAll() } returns flowOf(emptyList<OportunidadEntity?>())
        repo = OportunidadRepository(dao, historialDao, api)
    }

    @After
    fun tearDown() {
        Sesion.usuario = null
    }

    @Test
    fun `refrescar guarda la lista del servidor y borra las que ya no estan`() = runTest {
        coEvery { api.listar() } returns listOf(dto(1), dto(2))

        repo.refrescar()

        coVerify { dao.guardarTodas(match { lista -> lista.map { it.id } == listOf(1L, 2L) }) }
        coVerify { dao.borrarQueNoEstan(listOf(1L, 2L)) }
    }

    @Test
    fun `refrescar convierte los campos del servidor a la entidad local`() = runTest {
        val capturada = slot<List<OportunidadEntity>>()
        coEvery { api.listar() } returns listOf(dto(7))
        coEvery { dao.guardarTodas(capture(capturada)) } just Runs

        repo.refrescar()

        val e = capturada.captured.first()
        assertEquals(7L, e.id)
        assertEquals("Feria andina", e.nombreOportunidad)
        assertEquals("Web", e.fuente_de_descripcion)
        assertEquals(Prioridad.ALTA, e.prioridad)
    }

    @Test
    fun `insertar envia la oportunidad con el usuario de la sesion y refresca`() = runTest {
        Sesion.usuario = UsuarioResponse(1, "ejecutivo", "Eje", "e@c.cl", "EJECUTIVO")
        coEvery { api.crear(any(), any()) } returns dto(1)
        coEvery { api.listar() } returns emptyList()

        repo.insertar(entidad())

        coVerify { api.crear(match { it.fuenteDeDescripcion == "Web" && it.nombreOportunidad == "Feria andina" }, "ejecutivo") }
        coVerify { api.listar() }
    }

    @Test
    fun `sin sesion el usuario del cambio es sistema`() = runTest {
        coEvery { api.crear(any(), any()) } returns dto(1)
        coEvery { api.listar() } returns emptyList()

        repo.insertar(entidad())

        coVerify { api.crear(any(), "sistema") }
    }

    @Test
    fun `actualizar llama al servidor con el id y refresca`() = runTest {
        coEvery { api.actualizar(any(), any(), any()) } returns dto(5)
        coEvery { api.listar() } returns emptyList()

        repo.actualizar(entidad(5))

        coVerify { api.actualizar(5L, any(), "sistema") }
        coVerify { api.listar() }
    }

    @Test
    fun `eliminar llama al servidor con el id y refresca`() = runTest {
        coEvery { api.eliminar(any()) } just Runs
        coEvery { api.listar() } returns emptyList()

        repo.eliminar(entidad(3))

        coVerify { api.eliminar(3L) }
        coVerify { api.listar() }
    }

    @Test
    fun `refrescarHistorial guarda el historial del servidor y borra el sobrante`() = runTest {
        coEvery { api.historial(1L) } returns listOf(
            HistorialDto(10, 1, "Oportunidad creada", "01/01/2026 10:00", "ejecutivo")
        )

        repo.refrescarHistorial(1L)

        coVerify {
            historialDao.insertarTodos(match { it.size == 1 && it[0].descripcion == "Oportunidad creada" })
        }
        coVerify { historialDao.borrarQueNoEstan(1L, listOf(10L)) }
    }

    @Test
    fun `obtenerPorId consulta la copia local`() = runTest {
        coEvery { dao.obtenerPorId(9L) } returns entidad(9)

        val resultado = repo.obtenerPorId(9L)

        assertEquals(9L, resultado?.id)
    }
}

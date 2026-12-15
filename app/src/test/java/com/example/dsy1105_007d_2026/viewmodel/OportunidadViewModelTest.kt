package com.example.dsy1105_007d_2026.viewmodel

import android.app.Application
import com.example.dsy1105_007d_2026.MainDispatcherRule
import com.example.dsy1105_007d_2026.data.local.OportunidadEntity
import com.example.dsy1105_007d_2026.data.model.EstadoOportunidad
import com.example.dsy1105_007d_2026.data.model.PotencialComercial
import com.example.dsy1105_007d_2026.data.model.Prioridad
import com.example.dsy1105_007d_2026.data.repository.OportunidadRepository
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class OportunidadViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val app = mockk<Application>(relaxed = true)
    private val repo = mockk<OportunidadRepository>(relaxed = true)
    private lateinit var vm: OportunidadViewModel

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

    private fun llenarFormulario() {
        vm.onNombreChange("Feria andina")
        vm.onTipoChange("Feria")
        vm.onDescripcionChange("Stand")
        vm.onFuenteInfoChange("Web")
        vm.onPrioridadChange(Prioridad.ALTA)
        vm.onPotencialChange(PotencialComercial.MEDIO)
    }

    @Before
    fun setUp() {
        every { repo.oportunidades } returns flowOf(emptyList<OportunidadEntity?>())
        coEvery { repo.refrescar() } just Runs
        vm = OportunidadViewModel(app, repo)
    }

    // ---- Al abrir ----

    @Test
    fun `al crearse baja la lista del servidor`() {
        coVerify { repo.refrescar() }
    }

    // ---- Validacion ----

    @Test
    fun `un formulario vacio no se guarda y marca los campos obligatorios`() {
        var guardo = false

        vm.saveUrSoul { guardo = true }

        val errores = vm.estado.value.errores
        assertFalse(guardo)
        assertEquals("Debe ingresar el nombre", errores.errorNombre)
        assertEquals("Debe ingresar el tipo", errores.errorTipo)
        assertEquals("Debe ingresar la descripción", errores.errorDescripcion)
        assertEquals("Debe ingresar la fuente de información", errores.errorFuenteInformacion)
        assertEquals("Debe seleccionar una prioridad", errores.errorPrioridad)
        assertEquals("Debe seleccionar el potencial comercial", errores.errorPotencialComercial)
        coVerify(exactly = 0) { repo.insertar(any()) }
    }

    @Test
    fun `escribir en un campo borra su error`() {
        vm.saveUrSoul { }

        vm.onTipoChange("Feria")

        assertNull(vm.estado.value.errores.errorTipo)
    }

    // ---- Guardar ----

    @Test
    fun `un formulario nuevo valido se inserta y avisa que termino`() {
        coEvery { repo.insertar(any()) } just Runs
        llenarFormulario()

        var guardo = false
        vm.saveUrSoul { guardo = true }

        assertTrue(guardo)
        coVerify {
            repo.insertar(match { it.nombreOportunidad == "Feria andina" && it.prioridad == Prioridad.ALTA })
        }
        coVerify(exactly = 0) { repo.actualizar(any()) }
    }

    @Test
    fun `una oportunidad cargada para editar se actualiza en vez de insertarse`() {
        coEvery { repo.obtenerPorId(7L) } returns entidad(7)
        coEvery { repo.actualizar(any()) } just Runs

        vm.cargarParaEditar(7L)
        var guardo = false
        vm.saveUrSoul { guardo = true }

        assertTrue(guardo)
        coVerify { repo.actualizar(match { it.id == 7L }) }
        coVerify(exactly = 0) { repo.insertar(any()) }
    }

    @Test
    fun `cargarParaEditar llena el formulario con los datos de la oportunidad`() {
        coEvery { repo.obtenerPorId(7L) } returns entidad(7)

        vm.cargarParaEditar(7L)

        assertEquals(7L, vm.estado.value.id)
        assertEquals("Feria andina", vm.estado.value.nombreOportunidad)
        assertEquals(Prioridad.ALTA, vm.estado.value.prioridad)
    }

    // ---- Acciones de gestion ----

    @Test
    fun `cambiarEstado actualiza solo el estado`() {
        vm.cambiarEstado(entidad(5), EstadoOportunidad.CONTACTO_REALIZADO)

        coVerify {
            repo.actualizar(match {
                it.id == 5L && it.estado == EstadoOportunidad.CONTACTO_REALIZADO &&
                    it.prioridad == Prioridad.ALTA
            })
        }
    }

    @Test
    fun `cambiarPrioridad actualiza solo la prioridad`() {
        vm.cambiarPrioridad(entidad(5), Prioridad.BAJA)

        coVerify { repo.actualizar(match { it.id == 5L && it.prioridad == Prioridad.BAJA }) }
    }

    @Test
    fun `guardarResultado actualiza las observaciones`() {
        vm.guardarResultado(entidad(5), "Confirmaron asistencia")

        coVerify { repo.actualizar(match { it.id == 5L && it.observaciones == "Confirmaron asistencia" }) }
    }

    @Test
    fun `reasignar cambia el responsable`() {
        vm.reasignar(entidad(5), "ejecutivo")

        coVerify { repo.actualizar(match { it.id == 5L && it.responsable == "ejecutivo" }) }
    }

    @Test
    fun `eliminar borra la oportunidad`() {
        vm.eliminar(entidad(5))

        coVerify { repo.eliminar(match { it.id == 5L }) }
    }

    @Test
    fun `guardarDesdeQr inserta y avisa que termino`() {
        var guardo = false

        vm.guardarDesdeQr(entidad()) { guardo = true }

        assertTrue(guardo)
        coVerify { repo.insertar(any()) }
    }

    @Test
    fun `cargarHistorial pide el historial al repositorio`() {
        vm.cargarHistorial(3L)

        coVerify { repo.refrescarHistorial(3L) }
    }

    // ---- Prioridad sugerida (usa el polimorfismo de TipoOportunidad) ----

    @Test
    fun `la prioridad sugerida depende del tipo y del publico`() {
        vm.onTipoChange("Feria")
        vm.onPublicoChange("400")
        assertEquals(Prioridad.MEDIA, vm.prioridadSugerida(vm.estado.value))

        vm.onTipoChange("Concierto")
        assertEquals(Prioridad.BAJA, vm.prioridadSugerida(vm.estado.value))
    }

    @Test
    fun `sin un publico numerico no hay sugerencia`() {
        vm.onTipoChange("Feria")

        vm.onPublicoChange("")
        assertNull(vm.prioridadSugerida(vm.estado.value))

        vm.onPublicoChange("abc")
        assertNull(vm.prioridadSugerida(vm.estado.value))
    }

    // ---- Cambios de campos ----

    @Test
    fun `los campos opcionales se guardan en el estado`() {
        vm.onComunaChange("Providencia")
        vm.onFechaChange("10/12/2026")
        vm.onOrganizacionChange("Municipalidad")
        vm.onContactoChange("contacto@org.cl")
        vm.onEstadoChange(EstadoOportunidad.PROPUESTA_ENVIADA)

        val e = vm.estado.value
        assertEquals("Providencia", e.comuna)
        assertEquals("10/12/2026", e.fecha)
        assertEquals("Municipalidad", e.organizacion)
        assertEquals("contacto@org.cl", e.contacto)
        assertEquals(EstadoOportunidad.PROPUESTA_ENVIADA, e.estado)
    }
}

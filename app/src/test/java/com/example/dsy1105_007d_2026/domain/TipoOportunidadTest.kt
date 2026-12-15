package com.example.dsy1105_007d_2026.domain

import com.example.dsy1105_007d_2026.data.model.Prioridad
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TipoOportunidadTest {

    // ---- Elección de la subclase según el texto ----

    @Test
    fun `desde reconoce una feria sin importar mayusculas`() {
        assertTrue(TipoOportunidad.desde("Feria gastronomica") is Feria)
        assertTrue(TipoOportunidad.desde("FERIA") is Feria)
    }

    @Test
    fun `desde reconoce un concierto`() {
        assertTrue(TipoOportunidad.desde("Concierto de rock") is Concierto)
    }

    @Test
    fun `desde reconoce una activacion`() {
        assertTrue(TipoOportunidad.desde("Activacion de marca") is Activacion)
    }

    @Test
    fun `desde usa Otro cuando no reconoce el texto`() {
        assertTrue(TipoOportunidad.desde("Taller") is Otro)
        assertTrue(TipoOportunidad.desde("") is Otro)
    }

    // ---- Prioridad sugerida de cada tipo (limites) ----

    @Test
    fun `feria sugiere prioridad segun el publico`() {
        val feria = Feria()
        assertEquals(Prioridad.BAJA, feria.prioridadSugerida(299))
        assertEquals(Prioridad.MEDIA, feria.prioridadSugerida(300))
        assertEquals(Prioridad.MEDIA, feria.prioridadSugerida(999))
        assertEquals(Prioridad.ALTA, feria.prioridadSugerida(1000))
    }

    @Test
    fun `concierto sugiere prioridad segun el publico`() {
        val concierto = Concierto()
        assertEquals(Prioridad.BAJA, concierto.prioridadSugerida(499))
        assertEquals(Prioridad.MEDIA, concierto.prioridadSugerida(500))
        assertEquals(Prioridad.ALTA, concierto.prioridadSugerida(2000))
    }

    @Test
    fun `activacion sugiere prioridad segun el publico`() {
        val activacion = Activacion()
        assertEquals(Prioridad.BAJA, activacion.prioridadSugerida(99))
        assertEquals(Prioridad.MEDIA, activacion.prioridadSugerida(100))
        assertEquals(Prioridad.ALTA, activacion.prioridadSugerida(500))
    }

    @Test
    fun `otro sugiere prioridad segun el publico`() {
        val otro = Otro()
        assertEquals(Prioridad.BAJA, otro.prioridadSugerida(199))
        assertEquals(Prioridad.MEDIA, otro.prioridadSugerida(200))
        assertEquals(Prioridad.ALTA, otro.prioridadSugerida(1000))
    }

    // ---- Polimorfismo ----

    @Test
    fun `el mismo publico da prioridades distintas segun el tipo`() {
        val tipos: List<TipoOportunidad> = listOf(Feria(), Concierto())
        val resultados = tipos.map { it.prioridadSugerida(400) }

        // Feria con 400 personas es MEDIA, concierto con 400 es BAJA
        assertEquals(listOf(Prioridad.MEDIA, Prioridad.BAJA), resultados)
        assertNotEquals(resultados[0], resultados[1])
    }

    // ---- Herencia: descripcion() base y sobrescrita ----

    @Test
    fun `descripcion base usa el nombre del tipo`() {
        assertEquals("Tipo de oportunidad: Feria", Feria().descripcion())
    }

    @Test
    fun `concierto sobrescribe la descripcion`() {
        assertEquals("Concierto: requiere coordinar acceso y seguridad", Concierto().descripcion())
    }
}

package com.example.dsy1105_007d_2026.data.repository

import com.example.dsy1105_007d_2026.data.local.HistorialDao
import com.example.dsy1105_007d_2026.data.local.HistorialEntity
import com.example.dsy1105_007d_2026.data.local.OportunidadDao
import com.example.dsy1105_007d_2026.data.local.OportunidadEntity
import com.example.dsy1105_007d_2026.data.remote.ApiClient
import com.example.dsy1105_007d_2026.data.remote.OportunidadDto
import com.example.dsy1105_007d_2026.data.remote.OportunidadesApi
import com.example.dsy1105_007d_2026.data.remote.Sesion

// El servidor (microservicio) es la fuente de verdad. Room guarda una copia local.
class OportunidadRepository(
    private val dao: OportunidadDao,
    private val historialDao: HistorialDao,
    private val api: OportunidadesApi = ApiClient.oportunidades
) {

    // Las pantallas leen de Room (copia local)
    val oportunidades = dao.getAll()

    fun historial(id: Long) = historialDao.getPorOportunidad(id)

    private fun usuario() = Sesion.usuario?.usuario ?: "sistema"

    // Baja la lista del servidor y actualiza la copia local
    suspend fun refrescar() {
        val lista = api.listar().map { it.aEntity() }
        dao.guardarTodas(lista)
        dao.borrarQueNoEstan(lista.map { it.id })
    }

    // Baja el historial de una oportunidad
    suspend fun refrescarHistorial(id: Long) {
        val lista = api.historial(id).map {
            HistorialEntity(it.id, it.oportunidadId, it.descripcion, it.fecha)
        }
        historialDao.insertarTodos(lista)
        historialDao.borrarQueNoEstan(id, lista.map { it.id })
    }

    suspend fun insertar(oportunidad: OportunidadEntity) {
        api.crear(oportunidad.aDto(), usuario())
        refrescar()
    }

    // El servidor compara lo anterior con lo nuevo y anota el historial
    suspend fun actualizar(nueva: OportunidadEntity) {
        api.actualizar(nueva.id, nueva.aDto(), usuario())
        refrescar()
    }

    suspend fun eliminar(oportunidad: OportunidadEntity) {
        api.eliminar(oportunidad.id)
        refrescar()
    }

    suspend fun obtenerPorId(id: Long) = dao.obtenerPorId(id)
}

private fun OportunidadEntity.aDto() = OportunidadDto(
    id = id,
    nombreOportunidad = nombreOportunidad,
    tipo = tipo,
    descripcion = descripcion,
    fuenteDeDescripcion = fuente_de_descripcion,
    prioridad = prioridad,
    potencialComercial = potencialComercial,
    observaciones = observaciones,
    estado = estado,
    fecha = fecha,
    comuna = comuna,
    organizacion = organizacion,
    contacto = contacto,
    publicoEsperado = publicoEsperado,
    responsable = responsable
)

private fun OportunidadDto.aEntity() = OportunidadEntity(
    id = id,
    nombreOportunidad = nombreOportunidad,
    tipo = tipo,
    descripcion = descripcion,
    fuente_de_descripcion = fuenteDeDescripcion,
    prioridad = prioridad,
    potencialComercial = potencialComercial,
    observaciones = observaciones,
    estado = estado,
    fecha = fecha,
    comuna = comuna,
    organizacion = organizacion,
    contacto = contacto,
    publicoEsperado = publicoEsperado,
    responsable = responsable
)
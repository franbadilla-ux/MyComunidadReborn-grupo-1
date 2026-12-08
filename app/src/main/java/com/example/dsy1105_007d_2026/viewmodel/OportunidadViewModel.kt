package com.example.dsy1105_007d_2026.viewmodel
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dsy1105_007d_2026.data.local.OportunidadDatabase
import com.example.dsy1105_007d_2026.data.local.OportunidadEntity
import com.example.dsy1105_007d_2026.data.model.EstadoOportunidad
import com.example.dsy1105_007d_2026.data.model.OportunidadUiState
import com.example.dsy1105_007d_2026.data.model.OportunidadesErrores
import com.example.dsy1105_007d_2026.data.model.PotencialComercial
import com.example.dsy1105_007d_2026.data.model.Prioridad
import com.example.dsy1105_007d_2026.data.repository.OportunidadRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import android.widget.Toast
import com.example.dsy1105_007d_2026.data.remote.mensajeApi
import com.example.dsy1105_007d_2026.domain.TipoOportunidad

class OportunidadViewModel(
    app: Application,
    private val repository: OportunidadRepository
) : AndroidViewModel(app) {

    // Constructor que usa la app real (es el que usa viewModel())
    constructor(app: Application) : this(app, crearRepositorio(app))

    private val _estado = MutableStateFlow(OportunidadUiState())

    val estado = _estado.asStateFlow()

    val oportunidades: StateFlow<List<OportunidadEntity?>> = repository.oportunidades
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    // Al abrir, baja la lista del servidor. Si no hay conexión, queda la copia local.
    init {
        viewModelScope.launch {
            try { repository.refrescar() } catch (e: Exception) { }
        }
    }

    // Ejecuta una operación de red; si falla, muestra el mensaje del servidor
    private fun llamar(bloque: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                bloque()
            } catch (e: Exception) {
                Toast.makeText(getApplication<Application>(), e.mensajeApi(), Toast.LENGTH_LONG).show()
            }
        }
    }

    fun cargarHistorial(id: Long) {
        viewModelScope.launch {
            try { repository.refrescarHistorial(id) } catch (e: Exception) { }
        }
    }

    fun onNombreChange(valor: String) {
        _estado.update {
            it.copy(
                nombreOportunidad = valor,
                errores = it.errores.copy(errorNombre = null)
            )
        }
    }

    fun onTipoChange(valor: String) {
        _estado.update {
            it.copy(
                tipo = valor,
                errores = it.errores.copy(errorTipo = null)
            )
        }
    }

    fun onDescripcionChange(valor: String) {
        _estado.update {
            it.copy(
                descripcion = valor,
                errores = it.errores.copy(errorDescripcion = null)
            )
        }
    }

    fun onFuenteInfoChange(valor: String) {
        _estado.update {
            it.copy(
                fuente_de_descripcion = valor,
                errores = it.errores.copy(errorFuenteInformacion = null)
            )
        }
    }

    fun onPrioridadChange(valor: Prioridad) {
        _estado.update {
            it.copy(
                prioridad = valor,
                errores = it.errores.copy(errorPrioridad = null)
            )
        }
    }

    fun onPotencialChange(valor: PotencialComercial) {
        _estado.update {
            it.copy(
                potencialComercial = valor,
                errores = it.errores.copy(errorPotencialComercial = null)
            )
        }
    }

    fun onObservacionesChange(valor: String) {
        _estado.update {
            it.copy(
                observaciones = valor,
                errores = it.errores.copy(errorObservaciones = null)
            )
        }
    }

    private fun validarFormulario(): Boolean {

        val datos = _estado.value

        val errores = OportunidadesErrores(
            errorNombre = if (datos.nombreOportunidad.isBlank())
                "Debe ingresar el nombre" else null,

            errorTipo = if (datos.tipo.isBlank())
                "Debe ingresar el tipo" else null,

            errorDescripcion = if (datos.descripcion.isBlank())
                "Debe ingresar la descripción" else null,

            errorFuenteInformacion =
                if (datos.fuente_de_descripcion.isBlank())
                    "Debe ingresar la fuente de información"
                else null,

            errorPrioridad = if (datos.prioridad == null)
                "Debe seleccionar una prioridad" else null,

            errorPotencialComercial =
                if (datos.potencialComercial == null)
                    "Debe seleccionar el potencial comercial"
                else null,
            errorObservaciones =
                if (datos.observaciones == null)
                    "Debe seleccionar las observaciones"
                else null
        )

        // Comprobar si existe algún error
        val hayErrores = listOfNotNull(
            errores.errorNombre,
            errores.errorTipo,
            errores.errorDescripcion,
            errores.errorFuenteInformacion,
            errores.errorPrioridad,
            errores.errorPotencialComercial
        ).isNotEmpty()

        // Actualizar errores en el UiState
        _estado.update {
            it.copy(errores = errores)
        }

        return !hayErrores
    }

    fun saveUrSoul(onListo: () -> Unit) {
        if (!validarFormulario()) return

        val x = _estado.value
        val prioridad = x.prioridad ?: return
        val potencialComercial = x.potencialComercial ?: return
        llamar {
            val oportunidad = OportunidadEntity(
                id = x.id,
                nombreOportunidad = x.nombreOportunidad.trim(),
                tipo = x.tipo.trim(),
                descripcion = x.descripcion.trim(),
                fuente_de_descripcion = x.fuente_de_descripcion.trim(),
                prioridad = prioridad,
                potencialComercial = potencialComercial,
                observaciones = x.observaciones.trim(),
                estado = x.estado,
                fecha = x.fecha.trim(),
                comuna = x.comuna.trim(),
                organizacion = x.organizacion.trim(),
                contacto = x.contacto.trim(),
                publicoEsperado = x.publicoEsperado.trim(),
                responsable = x.responsable
            )

            if (x.id == 0L) {
                repository.insertar(oportunidad)
            } else {
                repository.actualizar(oportunidad)
            }
            onListo()
        }
    }
    // Carga una oportunidad existente en el formulario (modo editar)
    fun cargarParaEditar(id: Long) {
        if (_estado.value.id == id) return   // ya está cargada (evita pisar lo que el usuario escribió)

        viewModelScope.launch {
            val e = repository.obtenerPorId(id) ?: return@launch
            _estado.value = OportunidadUiState(
                nombreOportunidad = e.nombreOportunidad,
                tipo = e.tipo,
                descripcion = e.descripcion,
                fuente_de_descripcion = e.fuente_de_descripcion,
                prioridad = e.prioridad,
                potencialComercial = e.potencialComercial,
                observaciones = e.observaciones,
                id = e.id,
                estado = e.estado,
                fecha = e.fecha,
                comuna = e.comuna,
                organizacion = e.organizacion,
                contacto = e.contacto,
                publicoEsperado = e.publicoEsperado,
                responsable = e.responsable
            )
        }
    }


    // Elimina una oportunidad
    fun eliminar(oportunidad: OportunidadEntity) {
        llamar { repository.eliminar(oportunidad) }
    }

    fun cambiarEstado(oportunidad: OportunidadEntity, nuevo: EstadoOportunidad) {
        llamar { repository.actualizar(oportunidad.copy(estado = nuevo)) }
    }

    fun guardarResultado(oportunidad: OportunidadEntity, resultado: String) {
        llamar { repository.actualizar(oportunidad.copy(observaciones = resultado)) }
    }

    fun cambiarPrioridad(oportunidad: OportunidadEntity, nueva: Prioridad) {
        llamar { repository.actualizar(oportunidad.copy(prioridad = nueva)) }
    }

    fun reasignar(oportunidad: OportunidadEntity, nuevo: String) {
        llamar { repository.actualizar(oportunidad.copy(responsable = nuevo)) }
    }

    // Guarda directamente una oportunidad leída desde un código QR
    fun guardarDesdeQr(oportunidad: OportunidadEntity, onListo: () -> Unit) {
        llamar {
            repository.insertar(oportunidad)
            onListo()
        }
    }


    fun onEstadoChange(valor: EstadoOportunidad) {
        _estado.update { it.copy(estado = valor) }
    }
    fun onFechaChange(valor: String) { _estado.update { it.copy(fecha = valor) } }

    fun onComunaChange(valor: String) { _estado.update { it.copy(comuna = valor) } }

    fun onOrganizacionChange(valor: String) { _estado.update { it.copy(organizacion = valor) } }

    fun onContactoChange(valor: String) { _estado.update { it.copy(contacto = valor) } }

    fun onPublicoChange(valor: String) { _estado.update { it.copy(publicoEsperado = valor) } }

    // Sugiere una prioridad según el tipo y el público esperado (null si falta el número)
    fun prioridadSugerida(e: OportunidadUiState): Prioridad? {
        val publico = e.publicoEsperado.trim().toIntOrNull() ?: return null
        return TipoOportunidad.desde(e.tipo).prioridadSugerida(publico)
    }


    //Historial
    fun historial(id: Long) = repository.historial(id)
}

private fun crearRepositorio(app: Application): OportunidadRepository {
    val db = OportunidadDatabase.getDatabase(app)
    return OportunidadRepository(db.oportunidadDao(), db.historialDao())
}
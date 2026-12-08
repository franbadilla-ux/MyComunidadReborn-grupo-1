package com.example.dsy1105_007d_2026.domain

import com.example.dsy1105_007d_2026.data.model.Prioridad

// Clase base. Cada tipo hereda y define su propio criterio (polimorfismo).
sealed class TipoOportunidad(val nombre: String) {

    // Cada subclase la sobrescribe con sus propios umbrales de público
    abstract fun prioridadSugerida(publicoEsperado: Int): Prioridad

    open fun descripcion(): String = "Tipo de oportunidad: $nombre"

    companion object {
        // Elige la subclase según el texto que escribe el usuario
        fun desde(texto: String): TipoOportunidad = when {
            texto.contains("feria", ignoreCase = true) -> Feria()
            texto.contains("concierto", ignoreCase = true) -> Concierto()
            texto.contains("activ", ignoreCase = true) -> Activacion()
            else -> Otro()
        }
    }
}

class Feria : TipoOportunidad("Feria") {
    override fun prioridadSugerida(publicoEsperado: Int) = when {
        publicoEsperado >= 1000 -> Prioridad.ALTA
        publicoEsperado >= 300 -> Prioridad.MEDIA
        else -> Prioridad.BAJA
    }
}

class Concierto : TipoOportunidad("Concierto") {
    override fun prioridadSugerida(publicoEsperado: Int) = when {
        publicoEsperado >= 2000 -> Prioridad.ALTA
        publicoEsperado >= 500 -> Prioridad.MEDIA
        else -> Prioridad.BAJA
    }

    override fun descripcion() = "Concierto: requiere coordinar acceso y seguridad"
}

class Activacion : TipoOportunidad("Activación") {
    override fun prioridadSugerida(publicoEsperado: Int) = when {
        publicoEsperado >= 500 -> Prioridad.ALTA
        publicoEsperado >= 100 -> Prioridad.MEDIA
        else -> Prioridad.BAJA
    }
}

class Otro : TipoOportunidad("Otro") {
    override fun prioridadSugerida(publicoEsperado: Int) = when {
        publicoEsperado >= 1000 -> Prioridad.ALTA
        publicoEsperado >= 200 -> Prioridad.MEDIA
        else -> Prioridad.BAJA
    }
}

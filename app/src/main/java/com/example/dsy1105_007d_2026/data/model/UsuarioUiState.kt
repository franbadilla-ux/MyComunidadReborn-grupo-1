package com.example.dsy1105_007d_2026.data.model

// Modelo principal que representa el estado del formulario del usuario
data class UsuarioUiState(
    val nombre: String = "",              // Nombre del usuario
    val correo: String = "",              // Correo electrónico
    val clave: String = "",               // Contraseña
    val direccion: String = "",           // Dirección del usuario
    val aceptaTerminos: Boolean = false,  // Confirmación de términos
    val usuario: String = "",
    val cargando: Boolean = false,
    val errorServidor: String? = null,
    val errores: UsuarioErrores = UsuarioErrores() // Objeto que contiene los errores por campo
)
package com.example.dsy1105_007d_2026.domain

// Excepción base de la aplicación; las demás heredan de ella
open class AppException(mensaje: String) : Exception(mensaje)

class CredencialesInvalidasException : AppException("Usuario o contraseña incorrectos")

class SinConexionException : AppException("No se pudo conectar con el servidor")

class ErrorServidorException(mensaje: String) : AppException(mensaje)
package com.pizzeriaapp.data.model

/**
 * Modelo simple para representar una cuenta autorizada del sistema.
 * La contraseña es var porque la pantalla de recuperación permite actualizarla en memoria.
 */
data class CuentaUsuario(
    val email: String,
    var password: String,
    val nombre: String
)
package com.pizzeriaapp.data.repository

import com.pizzeriaapp.data.model.CuentaUsuario

/**
 * Implementación en memoria de la autenticación.
 * Mantiene una lista de cuentas de prueba y permite validar login o cambiar la clave.
 */
object AuthRepositoryImpl : AuthRepository {

    private val cuentas = mutableListOf(
        CuentaUsuario("admin@pizzeria.cl", "123456", "Administrador Pizzería"),
        CuentaUsuario("abdul@duocuc.cl", "123456", "Abdul")
    )

    // Busca el correo (sin importar mayúsculas) y verifica que la contraseña coincida
    override fun iniciarSesion(email: String, password: String): Result<CuentaUsuario> {
        val cuenta = cuentas.find { it.email.equals(email.trim(), ignoreCase = true) }
            ?: return Result.failure(IllegalArgumentException("El correo no está registrado."))

        return if (cuenta.password == password) {
            Result.success(cuenta)
        } else {
            Result.failure(IllegalArgumentException("Contraseña incorrecta."))
        }
    }

    // Permite restablecer la contraseña si la cuenta existe y cumple el largo mínimo
    override fun recuperarPassword(email: String, nuevaPassword: String): Result<Unit> {
        val cuenta = cuentas.find { it.email.equals(email.trim(), ignoreCase = true) }
            ?: return Result.failure(IllegalArgumentException("No existe una cuenta con ese correo."))

        if (nuevaPassword.length < 6) {
            return Result.failure(IllegalArgumentException("La nueva contraseña debe tener al menos 6 caracteres."))
        }

        cuenta.password = nuevaPassword
        return Result.success(Unit)
    }
}
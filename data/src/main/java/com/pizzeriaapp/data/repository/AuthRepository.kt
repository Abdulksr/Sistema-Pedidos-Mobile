package com.pizzeriaapp.data.repository

import com.pizzeriaapp.data.model.CuentaUsuario

interface AuthRepository {
    fun iniciarSesion(email: String, password: String): Result<CuentaUsuario>
    fun recuperarPassword(email: String, nuevaPassword: String): Result<Unit>
}
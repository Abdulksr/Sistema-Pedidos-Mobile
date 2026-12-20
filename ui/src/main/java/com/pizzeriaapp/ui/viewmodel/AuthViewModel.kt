package com.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.pizzeriaapp.data.model.CuentaUsuario
import com.pizzeriaapp.data.repository.AuthRepository
import com.pizzeriaapp.utils.Validacion

/**
 * ViewModel para la pantalla de inicio de sesión y recuperación de contraseña.
 * Valida los datos antes de consultar AuthRepository y expone mensajes de feedback a la UI.
 */
class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _mensaje = MutableLiveData("")
    val mensaje: LiveData<String> = _mensaje

    // Valida formato de correo/clave y dispara onExito solo si las credenciales coinciden
    fun iniciarSesion(email: String, password: String, onExito: (CuentaUsuario) -> Unit) {
        if (!Validacion.esEmailValido(email)) {
            _mensaje.value = "Error: Ingresa un correo válido."
            return
        }
        if (password.isBlank()) {
            _mensaje.value = "Error: Ingresa tu contraseña."
            return
        }

        authRepository.iniciarSesion(email, password)
            .onSuccess { cuenta ->
                _mensaje.value = ""
                onExito(cuenta)
            }
            .onFailure { error ->
                _mensaje.value = "Error: ${error.message}"
            }
    }

    fun recuperarPassword(email: String, nuevaPassword: String, onExito: () -> Unit) {
        if (!Validacion.esEmailValido(email)) {
            _mensaje.value = "Error: Ingresa un correo válido."
            return
        }
        authRepository.recuperarPassword(email, nuevaPassword)
            .onSuccess {
                _mensaje.value = "Contraseña actualizada. Ya puedes iniciar sesión."
                onExito()
            }
            .onFailure { error ->
                _mensaje.value = "Error: ${error.message}"
            }
    }

    fun limpiarMensaje() {
        _mensaje.value = ""
    }
}

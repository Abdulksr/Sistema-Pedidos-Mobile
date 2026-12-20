package com.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.pizzeriaapp.data.repository.AuthRepository
import com.pizzeriaapp.data.repository.PizzeriaRepository

/**
 * Factory para inyectar los repositorios por interfaz a cada ViewModel (principio DIP de SOLID).
 * Así los ViewModels no dependen directo de las implementaciones concretas.
 */
class PizzeriaViewModelFactory(
    private val repository: PizzeriaRepository,
    private val authRepository: AuthRepository? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(MainViewModel::class.java) -> MainViewModel(repository) as T
            modelClass.isAssignableFrom(RegistroViewModel::class.java) -> RegistroViewModel(
                repository
            ) as T

            modelClass.isAssignableFrom(ConsultaViewModel::class.java) -> ConsultaViewModel(
                repository
            ) as T

            modelClass.isAssignableFrom(AuthViewModel::class.java) -> AuthViewModel(authRepository!!) as T

            else -> throw IllegalArgumentException("ViewModel desconocido:${modelClass.name}")
        }
    }
}
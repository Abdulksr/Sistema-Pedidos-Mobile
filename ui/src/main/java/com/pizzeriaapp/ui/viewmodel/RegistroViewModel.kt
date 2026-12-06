package com.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pizzeriaapp.data.model.Cliente
import com.pizzeriaapp.data.model.Producto
import com.pizzeriaapp.data.repository.PizzeriaRepository
import com.pizzeriaapp.data.repository.PizzeriaRepositoryImpl
import com.pizzeriaapp.utils.Validacion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class RegistroViewModel(
    private val repository: PizzeriaRepository = PizzeriaRepositoryImpl
) : ViewModel() {

    val catalogo: List<Producto> = repository.obtenerCatalogo()

    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    private val _mensajeProgreso = MutableLiveData("")
    val mensajeProgreso: LiveData<String> = _mensajeProgreso

    private val _mensajeEstado = MutableLiveData("")
    val mensajeEstado: LiveData<String> = _mensajeEstado

    fun registrarClienteYPedido(
        nombre: String,
        direccion: String,
        telefono: String,
        email: String,
        producto: Producto,
        cantidad: Int,
        onExito: () -> Unit = {}
    ) {
        if (_cargando.value == true) return
        viewModelScope.launch {
            if (nombre.isBlank()) {
                _mensajeEstado.value = "Error: Ingresa el nombre del cliente."
                return@launch
            }
            if (direccion.isBlank()) {
                _mensajeEstado.value = "Error: Ingresa la dirección de entrega."
                return@launch
            }
            val telFormateado = Validacion.formatearTelefonoSiValido(telefono)
            if (telFormateado == null) {
                _mensajeEstado.value =
                    "Error: Ingresa un teléfono válido (mínimo 11 dígitos, ej. 56912345678)."
                return@launch
            }
            if (!Validacion.esEmailValido(email)) {
                _mensajeEstado.value = "Error: Correo inválido (ej. nombre@dominio.com)."
                return@launch
            }
            if (!Validacion.esCantidadValida(cantidad)) {
                _mensajeEstado.value = "Error: La cantidad debe ser un número entre 1 y 100."
                return@launch
            }

            _cargando.value = true
            try {
                _mensajeProgreso.value = "Guardando nuevo pedido..."
                delay(900)

                val nuevoCliente = Cliente(
                    nombre = nombre.trim(),
                    contacto = telFormateado,
                    direccion = direccion.trim(),
                    email = email.trim()
                )

                val resultado = repository.registrarClienteYPedido(nuevoCliente, producto, cantidad)
                resultado.onSuccess { pedido ->
                    _mensajeEstado.value =
                        "Pedido #${pedido.idPedido} (${producto.nombre}) registrado para ${nuevoCliente.nombre}."
                    onExito() // Solo limpia el formulario si se guardó bien
                }.onFailure { error ->
                    _mensajeEstado.value = "Error: ${error.message}"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _mensajeEstado.value = "Error inesperado al guardar el pedido."
            } finally {
                _cargando.value = false
                _mensajeProgreso.value = ""
            }
        }
    }
}
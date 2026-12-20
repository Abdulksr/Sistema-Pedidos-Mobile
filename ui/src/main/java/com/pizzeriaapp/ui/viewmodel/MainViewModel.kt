package com.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pizzeriaapp.data.model.Cliente
import com.pizzeriaapp.data.model.Pedido
import com.pizzeriaapp.data.repository.PizzeriaRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class PantallaApp(val titulo: String) {
    RESUMEN("Resumen General"),
    CLIENTES("Gestión de Clientes"),
    PRODUCTOS("Catálogo de Productos"),
    PEDIDOS("Registro y Pedidos"),

    HISTORIAL("Historial de Eventos")
}


/**
 * ViewModel principal de la app: controla la navegación entre pantallas,
 * los estados de carga con corrutinas y las acciones rápidas sobre pedidos.
 */
class MainViewModel(
    private val repository: PizzeriaRepository
) : ViewModel() {

    val clientes: LiveData<List<Cliente>> = repository.clientes
    val pedidos: LiveData<List<Pedido>> = repository.pedidos
    val ultimoCliente: LiveData<String> = repository.ultimoCliente

    val historialEventos = repository.historialEventos

    private val _pantallaActual = MutableLiveData(PantallaApp.RESUMEN)
    val pantallaActual: LiveData<PantallaApp> = _pantallaActual

    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    private val _mensajeProgreso = MutableLiveData("")
    val mensajeProgreso: LiveData<String> = _mensajeProgreso

    init {
        recargarResumen()
    }

    fun recargarResumen() {
        if (_cargando.value == true) return
        viewModelScope.launch {
            _cargando.value = true
            try {
                _mensajeProgreso.value = "Generando resumen del sistema..."
                delay(1000)
            } catch (e: CancellationException) {
                throw e
            } finally {
                _cargando.value = false
                _mensajeProgreso.value = ""
            }
        }
    }

    // Cambia de pantalla mostrando un indicador de carga breve.
    // Se bloquea si ya estamos cargando y se relanza CancellationException por buena práctica.
    fun navegarA(destino: PantallaApp) {
        if (_pantallaActual.value == destino || _cargando.value == true) return
        viewModelScope.launch {
            _cargando.value = true
            try {
                _mensajeProgreso.value = "Cargando ${destino.titulo.lowercase()}..."
                delay(700)
                _pantallaActual.value = destino
            } catch (e: CancellationException) {
                throw e
            } finally {
                _cargando.value = false
                _mensajeProgreso.value = ""
            }
        }
    }

    fun calcularTotalPedido(pedido: Pedido): Double = pedido.calcularTotal()

    // Avanza el ciclo de vida del pedido: En preparación -> En camino -> Entregado
    fun avanzarEstadoPedido(pedido: Pedido): Pedido? {
        val siguiente = when (pedido.estado) {
            "En preparación" -> "En camino"
            "En camino" -> "Entregado"
            else -> return null
        }
        return repository.actualizarEstadoPedido(pedido.idPedido, siguiente)
    }

    fun cancelarPedido(idPedido: Int) {
        repository.cancelarPedido(idPedido)
    }

}
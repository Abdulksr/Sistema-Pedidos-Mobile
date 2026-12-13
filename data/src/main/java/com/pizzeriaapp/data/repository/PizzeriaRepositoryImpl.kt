package com.pizzeriaapp.data.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.pizzeriaapp.data.model.Cliente
import com.pizzeriaapp.data.model.Pedido
import com.pizzeriaapp.data.model.Producto
import com.pizzeriaapp.data.model.Repartidor
import com.pizzeriaapp.data.model.promociones.ComboFamiliar
import com.pizzeriaapp.data.model.promociones.PizzaPromocional
import com.pizzeriaapp.data.service.PizzeriaService

object PizzeriaRepositoryImpl : PizzeriaRepository {

    private val servicio = PizzeriaService()

    private val catalogoProductos: List<Producto> = listOf(
        Producto(
            "Pizza Pepperoni",
            8500.0,
            listOf("Masa", "Salsa de Tomate", "Queso Mozzarella", "Pepperoni")
        ),
        Producto(
            "Pizza Jamón",
            8000.0,
            listOf("Masa", "Salsa de Tomate", "Queso Mozzarella", "Jamón")
        ),
        PizzaPromocional(
            "Pizza Promo Suprema",
            9500.0,
            listOf("Masa", "Salsa de Tomate", "Queso Mozzarella", "Pepperoni", "Champiñones")
        ),
        ComboFamiliar(
            "Mega Combo Familiar",
            14000.0,
            listOf("Masa", "Salsa de Tomate", "Queso Mozzarella", "Jamón", "Pepperoni")
        )
    )

    private val clienteInicial =
        Cliente("Abdul", "+56 (912) 345-678", "Av. Apoquindo 123", "abdul@duocuc.cl")
    private val pedidoInicial = Pedido(
        idPedido = 101,
        cliente = clienteInicial,
        productos = listOf(catalogoProductos[0], catalogoProductos[2]),
        estado = "En preparación",
        repartidor = servicio.asignarRepartidor()
    )

    private val _clientes = MutableLiveData<List<Cliente>>(listOf(clienteInicial))
    override val clientes: LiveData<List<Cliente>> = _clientes

    private val _pedidos = MutableLiveData<List<Pedido>>(listOf(pedidoInicial))
    override val pedidos: LiveData<List<Pedido>> = _pedidos

    private val _ultimoCliente = MutableLiveData<String>(clienteInicial.nombre)
    override val ultimoCliente: LiveData<String> = _ultimoCliente

    override fun obtenerCatalogo(): List<Producto> = catalogoProductos

    override fun registrarClienteYPedido(
        cliente: Cliente,
        producto: Producto,
        cantidad: Int
    ): Result<Pedido> {
        if (cantidad <= 0) {
            return Result.failure(IllegalArgumentException("La cantidad debe ser mayor a cero."))
        }

        val clientesActuales = _clientes.value.orEmpty()
        val pedidosActuales = _pedidos.value.orEmpty()

        val nuevoPedido = Pedido(
            idPedido = 101 + pedidosActuales.size,
            cliente = cliente,
            productos = List(cantidad) { producto },
            estado = "En preparación",
            repartidor = servicio.asignarRepartidor()
        )

        // Evita duplicados usando equals() de Cliente
        _clientes.value =
            if (cliente !in clientesActuales) clientesActuales + cliente else clientesActuales
        _pedidos.value = pedidosActuales + nuevoPedido
        _ultimoCliente.value = cliente.nombre

        return Result.success(nuevoPedido)
    }

    override fun obtenerRepartidores(): List<Repartidor> = servicio.repartidores
    override fun actualizarEstadoPedido(idPedido: Int, nuevoEstado: String): Pedido? {
        val listaActual = _pedidos.value.orEmpty()
        var pedidoActualizado: Pedido? = null
        val nuevaLista = listaActual.map { pedido ->
            if (nuevoEstado == "Entregado") {
                pedido.repartidor?.disponible = true
            }
            if (pedido.idPedido == idPedido) {
                val copia = Pedido(
                    idPedido = pedido.idPedido,
                    cliente = pedido.cliente,
                    productos = pedido.productos,
                    estado = nuevoEstado,
                    notas = pedido.notas,
                    repartidor = pedido.repartidor,
                )
                pedidoActualizado = copia
                copia
            } else {
                pedido
            }
        }
        _pedidos.value = nuevaLista
        return pedidoActualizado
    }

    override fun cancelarPedido(idPedido: Int): Boolean {
        val listaActual = _pedidos.value.orEmpty()
        val nuevaLista = listaActual.filterNot { it.idPedido == idPedido }
        if (nuevaLista.size == listaActual.size) return false
        _pedidos.value = nuevaLista
        return true
    }
}
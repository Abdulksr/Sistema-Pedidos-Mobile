package com.pizzeriaapp.data.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.pizzeriaapp.data.model.Cliente
import com.pizzeriaapp.data.model.EventoSistema
import com.pizzeriaapp.data.model.Pedido
import com.pizzeriaapp.data.model.Producto
import com.pizzeriaapp.data.model.Repartidor
import com.pizzeriaapp.data.model.promociones.ComboFamiliar
import com.pizzeriaapp.data.model.promociones.PizzaPromocional
import com.pizzeriaapp.data.service.PizzeriaService

/**
 * Repositorio principal de PizzeriaApp (en memoria, usando Singleton).
 * Aquí centralizamos todo el estado reactivo con LiveData: clientes, pedidos,
 * historial de eventos y catálogo, así todas las pantallas se mantienen al día.
 */
object PizzeriaRepositoryImpl : PizzeriaRepository {

    private val servicio = PizzeriaService()

    // Contador incremental para que nunca se repita un idPedido aunque se cancelen pedidos
    // (evita crashes de key duplicada en LazyColumn)
    private var siguienteIdPedido = 102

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

    private val _historialEventos = MutableLiveData<List<EventoSistema>>(
        listOf(EventoSistema(1, "Inicio", "Sistema PizzeriaApp iniciado correctamente."))
    )
    override val historialEventos: LiveData<List<EventoSistema>> = _historialEventos

    override fun registrarEvento(descripcion: String) {
        val actual = _historialEventos.value.orEmpty()
        val hora = java.text.SimpleDateFormat(
            "HH:mm:ss",
            java.util.Locale.getDefault()
        ).format(java.util.Date())
        val nuevo = EventoSistema(actual.size + 1, hora, descripcion)
        _historialEventos.value = listOf(nuevo) + actual
    }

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
        cantidad: Int,
        tamano: String,
        preferenciaEntrega: String
    ): Result<Pedido> {
        if (cantidad <= 0) {
            return Result.failure(IllegalArgumentException("La cantidad debe ser mayor a cero."))
        }

        val clientesActuales = _clientes.value.orEmpty()
        val pedidosActuales = _pedidos.value.orEmpty()

        val nuevoPedido = Pedido(
            idPedido = siguienteIdPedido++,
            cliente = cliente,
            productos = List(cantidad) { producto },
            estado = "En preparación",
            tamano = tamano,
            preferencias = preferenciaEntrega,
            repartidor = servicio.asignarRepartidor()
        )

        // Evita duplicados usando equals() de Cliente
        _clientes.value =
            if (cliente !in clientesActuales) clientesActuales + cliente else clientesActuales
        _pedidos.value = pedidosActuales + nuevoPedido
        _ultimoCliente.value = cliente.nombre

        registrarEvento(
            "Nuevo Pedido #${nuevoPedido.idPedido}: ${cliente.nombre} pidió $cantidad x ${producto.nombre} " +
                "($tamano, $preferenciaEntrega) — Total: $${nuevoPedido.calcularTotal()}."
        )
        return Result.success(nuevoPedido)
    }

    override fun obtenerRepartidores(): List<Repartidor> = servicio.repartidores
    override fun actualizarEstadoPedido(idPedido: Int, nuevoEstado: String): Pedido? {
        val listaActual = _pedidos.value.orEmpty()
        var pedidoActualizado: Pedido? = null
        val nuevaLista = listaActual.map { pedido ->
            if (pedido.idPedido == idPedido) {
                if (nuevoEstado == "Entregado") {
                    pedido.repartidor?.disponible = true
                }
                val copia = Pedido(
                    idPedido = pedido.idPedido,
                    cliente = pedido.cliente,
                    productos = pedido.productos,
                    estado = nuevoEstado,
                    notas = pedido.notas,
                    repartidor = pedido.repartidor,
                    tamano = pedido.tamano,
                    preferencias = pedido.preferencias
                )
                pedidoActualizado = copia
                copia
            } else {
                pedido
            }
        }
        _pedidos.value = nuevaLista
        val nombreCliente = pedidoActualizado?.cliente?.nombre ?: "Cliente"
        registrarEvento("Pedido #$idPedido ($nombreCliente) actualizado a estado: $nuevoEstado.")
        return pedidoActualizado
    }

    // Elimina el pedido y libera al repartidor si no tiene otros pedidos activos
    override fun cancelarPedido(idPedido: Int): Boolean {
        val listaActual = _pedidos.value.orEmpty()
        val pedidoEliminado = listaActual.find { it.idPedido == idPedido }
        val nuevaLista = listaActual.filterNot { it.idPedido == idPedido }
        if (nuevaLista.size == listaActual.size) return false

        val repartidor = pedidoEliminado?.repartidor
        if (repartidor != null) {
            val sigueConPedidosActivos = nuevaLista.any {
                it.repartidor == repartidor && it.estado != "Entregado"
            }
            if (!sigueConPedidosActivos) {
                repartidor.disponible = true
            }
        }

        _pedidos.value = nuevaLista
        val clienteTxt = pedidoEliminado?.cliente?.nombre ?: "Cliente"
        registrarEvento("Pedido #$idPedido de $clienteTxt fue cancelado y eliminado del listado.")
        return true
    }


    override fun agregarCliente(cliente: Cliente): Result<Cliente> {
        val actuales = _clientes.value.orEmpty()
        if (cliente in actuales) {
            return Result.failure(IllegalArgumentException("Ya existe un cliente con ese nombre y correo."))
        }
        _clientes.value = actuales + cliente
        _ultimoCliente.value = cliente.nombre
        registrarEvento("Cliente registrado: ${cliente.nombre} (${cliente.email})")
        return Result.success(cliente)
    }

    override fun actualizarCliente(emailOriginal: String, clienteActualizado: Cliente): Boolean {
        val actuales = _clientes.value.orEmpty()
        var encontrado = false
        val nuevaLista = actuales.map { c ->
            if (c.email.equals(emailOriginal, ignoreCase = true)) {
                encontrado = true
                clienteActualizado
            } else c
        }
        if (encontrado) {
            _clientes.value = nuevaLista
            registrarEvento("Cliente actualizado: ${clienteActualizado.nombre}")
        }
        return encontrado
    }

    override fun eliminarCliente(email: String): Boolean {
        val actuales = _clientes.value.orEmpty()
        val nuevaLista = actuales.filterNot { it.email.equals(email, ignoreCase = true) }
        if (nuevaLista.size == actuales.size) return false
        _clientes.value = nuevaLista
        registrarEvento("Cliente eliminado: $email")
        return true
    }
}
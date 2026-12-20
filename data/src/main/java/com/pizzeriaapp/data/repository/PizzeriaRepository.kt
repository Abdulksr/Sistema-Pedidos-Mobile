package com.pizzeriaapp.data.repository

import androidx.lifecycle.LiveData
import com.pizzeriaapp.data.model.Cliente
import com.pizzeriaapp.data.model.EventoSistema
import com.pizzeriaapp.data.model.Pedido
import com.pizzeriaapp.data.model.Producto
import com.pizzeriaapp.data.model.Repartidor

interface PizzeriaRepository {
    val clientes: LiveData<List<Cliente>>
    val pedidos: LiveData<List<Pedido>>
    val ultimoCliente: LiveData<String>

    val historialEventos: LiveData<List<EventoSistema>>

    fun obtenerCatalogo(): List<Producto>
    fun registrarClienteYPedido(
        cliente: Cliente,
        producto: Producto,
        cantidad: Int,
        tamano: String = "Mediana",
        preferenciaEntrega: String = "Entrega en puerta"
    ): Result<Pedido>

    fun obtenerRepartidores(): List<Repartidor>
    fun actualizarEstadoPedido(idPedido: Int, nuevoEstado: String): Pedido?
    fun cancelarPedido(idPedido: Int): Boolean

    fun agregarCliente(cliente: Cliente): Result<Cliente>

    fun actualizarCliente(emailOriginal: String, clienteActualizado: Cliente): Boolean

    fun eliminarCliente(email: String): Boolean

    fun registrarEvento(descripcion: String)
}
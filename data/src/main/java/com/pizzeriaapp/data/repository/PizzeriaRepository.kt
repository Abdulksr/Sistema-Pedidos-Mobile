package com.pizzeriaapp.data.repository

import androidx.lifecycle.LiveData
import com.pizzeriaapp.data.model.Cliente
import com.pizzeriaapp.data.model.Pedido
import com.pizzeriaapp.data.model.Producto
import com.pizzeriaapp.data.model.Repartidor

interface PizzeriaRepository {
    val clientes: LiveData<List<Cliente>>
    val pedidos: LiveData<List<Pedido>>
    val ultimoCliente: LiveData<String>

    fun obtenerCatalogo(): List<Producto>
    fun registrarClienteYPedido(
        cliente: Cliente,
        producto: Producto,
        cantidad: Int
    ): Result<Pedido>

    fun obtenerRepartidores(): List<Repartidor>
    fun actualizarEstadoPedido(idPedido: Int, nuevoEstado: String): Pedido?
    fun cancelarPedido(idPedido: Int): Boolean
}
package com.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import  com.pizzeriaapp.data.model.Cliente
import com.pizzeriaapp.data.model.Producto
import com.pizzeriaapp.data.repository.PizzeriaRepository

class ConsultaViewModel(
    private val repository: PizzeriaRepository
) : ViewModel() {

    val productos: List<Producto> = repository.obtenerCatalogo()
    val clientes: LiveData<List<Cliente>> = repository.clientes

    fun filtrarProductos(busqueda: String): List<Producto> {
        if (busqueda.isBlank()) return productos
        val q = busqueda.trim().lowercase()
        return productos.filter {
            it.nombre.lowercase().contains(q) || it.categoria.lowercase().contains(q)
        }
    }

    val repartidores = repository.obtenerRepartidores()
}
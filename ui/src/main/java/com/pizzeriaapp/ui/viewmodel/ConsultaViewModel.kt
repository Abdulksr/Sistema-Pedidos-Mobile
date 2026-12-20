package com.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.pizzeriaapp.data.model.Cliente
import com.pizzeriaapp.data.model.Producto
import com.pizzeriaapp.data.repository.PizzeriaRepository
import com.pizzeriaapp.utils.Validacion

/**
 * ViewModel encargado de las consultas y el CRUD de clientes,
 * además del filtro del catálogo de productos y el listado de repartidores.
 */
class ConsultaViewModel(
    private val repository: PizzeriaRepository
) : ViewModel() {

    val productos: List<Producto> = repository.obtenerCatalogo()
    val clientes: LiveData<List<Cliente>> = repository.clientes

    // Filtra el catálogo por nombre o categoría sin modificar la lista original
    fun filtrarProductos(busqueda: String): List<Producto> {
        if (busqueda.isBlank()) return productos
        val q = busqueda.trim().lowercase()
        return productos.filter {
            it.nombre.lowercase().contains(q) || it.categoria.lowercase().contains(q)
        }
    }

    // Valida nombre, dirección, correo y teléfono antes de guardar un cliente nuevo
    fun agregarCliente(
        nombre: String, direccion: String, telefono: String, email: String,
        preferencias: String
    ): String {
        if (nombre.isBlank() || direccion.isBlank()) return "Error: Completa nombre y dirección."
        if (!Validacion.esEmailValido(email)) return "Error: Correo inválido."
        val tel = Validacion.formatearTelefonoSiValido(telefono)
            ?: return "Error: Teléfono inválido (mín. 11 dígitos)."
        val nuevo = Cliente(
            nombre.trim(), tel, direccion.trim(), email.trim(),
            preferencias.ifBlank { "Sin preferencias" }
        )
        return repository.agregarCliente(nuevo).fold(
            onSuccess = { "Cliente ${it.nombre} agregado." },
            onFailure = { "Error: ${it.message}" }
        )
    }

    // Aplica las mismas validaciones que al crear (incluyendo el formato del teléfono)
    fun actualizarCliente(
        emailOriginal: String, nombre: String, direccion: String,
        telefono: String, email: String, preferencias: String
    ): String {
        if (nombre.isBlank() || direccion.isBlank()) return "Error: Completa nombre y dirección."
        if (!Validacion.esEmailValido(email)) return "Error: Correo inválido."
        val tel = Validacion.formatearTelefonoSiValido(telefono)
            ?: return "Error: Teléfono inválido (mín. 11 dígitos)."
        val actualizado = Cliente(
            nombre.trim(), tel, direccion.trim(), email.trim(),
            preferencias.ifBlank { "Sin preferencias" }
        )
        return if (repository.actualizarCliente(emailOriginal, actualizado)) "Cliente actualizado."
        else "Error: No encontrado."
    }

    fun eliminarCliente(email: String) {
        repository.eliminarCliente(email)
    }

    fun filtrarClientes(lista: List<Cliente>, busqueda: String): List<Cliente> {
        if (busqueda.isBlank()) return lista
        val q = busqueda.trim().lowercase()
        return lista.filter {
            it.nombre.lowercase().contains(q) || it.email.lowercase().contains(q)
        }
    }

    val repartidores = repository.obtenerRepartidores()
}
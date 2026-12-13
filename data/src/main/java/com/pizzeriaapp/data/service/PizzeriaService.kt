package com.pizzeriaapp.data.service

import com.pizzeriaapp.data.model.Producto
import com.pizzeriaapp.data.model.Repartidor

class PizzeriaService {

    private val inventario = mutableMapOf(
        "Masa" to 10,
        "Salsa de Tomate" to 10,
        "Queso Mozzarella" to 10,
        "Pepperoni" to 8,
        "Jamón" to 6,
        "Champiñones" to 5
    )

    val repartidores = listOf(
        Repartidor("Carlos Silva", "+56911112222", disponible = true),
        Repartidor("Pedro Morales", "+56933334444", disponible = false),
        Repartidor("Lucía Gómez", "+56955556666", disponible = true)
    )

    // Buscar el primer repartidor disponible
    fun obtenerRepartidorDisponible(): Repartidor? {
        return repartidores.find { it.disponible }
    }

    // Verificación de stock con 'when' y actualización de inventario
    fun verificarYActualizarInventario(producto: Producto, cantidad: Int): Boolean {
        if (cantidad
            <= 0
        ) return false

        val faltantes = producto.ingredientes.filter { (inventario[it] ?: 0) < cantidad }

        return when {

            faltantes.isEmpty() -> {
                for (ingrediente in producto.ingredientes) {
                    inventario[ingrediente] = (inventario[ingrediente] ?: 0) - cantidad
                }
                println("Stock verificado. Inventario descontado con éxito.")
                true
            }

            else -> {
                false
            }
        }
    }

    //Calculo del total
    fun calcularTotales(subtotal: Double, cantidadPizzas: Int): Map<String, Double> {
        val porcentajeDescuento = if (cantidadPizzas > 3) 0.10 else 0.0
        val montoDescuento = subtotal * porcentajeDescuento
        val baseConDescuento = subtotal - montoDescuento
        val impuestos = baseConDescuento * 0.19
        val totalFinal = baseConDescuento + impuestos

        return mapOf(
            "subtotal" to subtotal,
            "descuento" to montoDescuento,
            "impuestos" to impuestos,
            "totalFinal" to totalFinal
        )
    }

    fun asignarRepartidor(): Repartidor {
        val elegido = repartidores.find { it.disponible } ?: repartidores.random()
        elegido.disponible = false
        return elegido
    }

}
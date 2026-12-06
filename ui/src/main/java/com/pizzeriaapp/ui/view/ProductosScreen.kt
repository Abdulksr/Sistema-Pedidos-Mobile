package com.pizzeriaapp.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pizzeriaapp.ui.viewmodel.ConsultaViewModel

@Composable
fun ProductosScreen(consultaViewModel: ConsultaViewModel) {
    var busqueda by remember { mutableStateOf("") }
    val productosFiltrados = consultaViewModel.filtrarProductos(busqueda)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "🍕 Catálogo de Productos (${productosFiltrados.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        item {
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                label = { Text("Buscar producto o categoría...") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }
        items(productosFiltrados) { producto ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(producto.nombre, fontWeight = FontWeight.Bold)
                    Text("Categoría: ${producto.categoria} | Precio: $${producto.precio}")
                    Text("Ingredientes: ${producto.ingredientes.joinToString(", ")}")
                }
            }
        }
    }
}
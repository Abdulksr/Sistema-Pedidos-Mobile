package com.pizzeriaapp.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pizzeriaapp.ui.viewmodel.MainViewModel
import com.pizzeriaapp.ui.viewmodel.PantallaApp

@Composable
fun ResumenScreen(mainViewModel: MainViewModel) {
    val clientes by mainViewModel.clientes.observeAsState(emptyList())
    val pedidos by mainViewModel.pedidos.observeAsState(emptyList())
    val ultimoCliente by mainViewModel.ultimoCliente.observeAsState("Ninguno")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Bienvenidos a la mejor pizzería de la ciudad",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "📊 Resumen del Sistema",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("• Total de clientes registrados: ${clientes.size}")
                    Text("• Total de pedidos realizados: ${pedidos.size}")
                    Text("• Último cliente registrado: $ultimoCliente")
                }
            }
        }
        item {
            Button(
                onClick = { mainViewModel.navegarA(PantallaApp.PEDIDOS) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ir a Registrar Pedido")
            }
        }
        item {
            Text(
                "🧾 Pedidos Registrados (${pedidos.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        items(pedidos, key = { it.idPedido }) { pedido ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        "Pedido #${pedido.idPedido} — ${pedido.cliente.nombre}",
                        fontWeight = FontWeight.Bold
                    )
                    Text("Correo: ${pedido.cliente.email} | Tel: ${pedido.cliente.contacto}")
                    Text("Pizzas: ${pedido.productos.size} | Total: $${pedido.calcularTotal()} | Estado: ${pedido.estado}")
                }
            }
        }
    }
}
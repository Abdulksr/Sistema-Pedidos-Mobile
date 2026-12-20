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
import androidx.compose.foundation.Image
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import com.pizzeriaapp.ui.viewmodel.PantallaApp
import androidx.compose.ui.graphics.Color

@Composable
fun ResumenScreen(
    mainViewModel: MainViewModel,
    logoResId: Int? = null,
    estadoWifi: String = "",
    onAbrirPedidosActivity: () -> Unit = {},
    onAbrirRepartidoresActivity: () -> Unit = {},
    onProbarBroadcastWifi: () -> Unit = {},
    onEnviarPromo: () -> Unit = {}
) {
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (logoResId != null) {
                    Image(
                        painter = painterResource(id = logoResId),
                        contentDescription = "Logo PizzeriaApp",
                        modifier = Modifier.size(56.dp)
                    )
                }
                Column {
                    Text(
                        "PizzeriaApp", style = MaterialTheme.typography.titleLarge, fontWeight =
                            FontWeight.Bold
                    )
                    Text(
                        text = "Bienvenidos a la mejor pizzería de la ciudad",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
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
        if (estadoWifi.isNotBlank()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Text(text = estadoWifi, modifier = Modifier.padding(12.dp))
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onAbrirPedidosActivity, modifier =
                        Modifier.weight(1f)
                ) {
                    Text("Pedidos")
                }
                FilledTonalButton(
                    onClick = { mainViewModel.navegarA(PantallaApp.CLIENTES) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Clientes")
                }
                FilledTonalButton(
                    onClick = onAbrirRepartidoresActivity, modifier =
                        Modifier.weight(1f)
                ) {
                    Text("Repart.")
                }
            }
        }
        item {
            OutlinedButton(onClick = onProbarBroadcastWifi, modifier = Modifier.fillMaxWidth()) {
                Text("📶 Sincronizar Wi-Fi (BroadcastReceiver)")
            }
        }
        item {
            OutlinedButton(onClick = onEnviarPromo, modifier = Modifier.fillMaxWidth()) {
                Text("🎁 Enviar Notificación de Promoción")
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
            val colorEstado = when (pedido.estado) {
                "En preparación" -> Color(0xFFFFF8E1) // Ámbar suave
                "En camino" -> Color(0xFFE3F2FD) // Celeste suave
                "Entregado" -> Color(0xFFE8F5E9) // Verde menta suave
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = colorEstado)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        "Pedido #${pedido.idPedido} — ${pedido.cliente.nombre}",
                        fontWeight = FontWeight.Bold
                    )
                    Text("Correo: ${pedido.cliente.email} | Tel: ${pedido.cliente.contacto}")
                    Text(
                        "Pizzas: ${pedido.productos.size} | Total: $${
                            mainViewModel.calcularTotalPedido(
                                pedido
                            )
                        } | Estado: ${pedido.estado}"
                    )
                }
            }
        }
    }
}
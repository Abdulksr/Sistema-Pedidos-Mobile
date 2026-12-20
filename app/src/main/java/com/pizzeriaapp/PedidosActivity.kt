package com.pizzeriaapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pizzeriaapp.data.model.Pedido
import com.pizzeriaapp.data.repository.PizzeriaRepositoryImpl
import com.pizzeriaapp.service.NotificacionPedidoService
import com.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.pizzeriaapp.ui.view.RegistroPedidoScreen
import com.pizzeriaapp.ui.viewmodel.MainViewModel
import com.pizzeriaapp.ui.viewmodel.PizzeriaViewModelFactory
import com.pizzeriaapp.ui.viewmodel.RegistroViewModel

class PedidosActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val enlaceExterno = intent?.data?.toString()
        val factory = PizzeriaViewModelFactory(PizzeriaRepositoryImpl)

        setContent {
            PizzeriaAppTheme {
                val mainViewModel: MainViewModel = viewModel(factory = factory)
                val registroViewModel: RegistroViewModel = viewModel(factory = factory)
                val pedidos by mainViewModel.pedidos.observeAsState(emptyList())
                var tabSeleccionada by remember { mutableIntStateOf(0) }

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("🍕 Gestión de Pedidos") },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor =
                                    MaterialTheme.colorScheme.primaryContainer
                            ),
                            navigationIcon = {
                                IconButton(onClick = { finish() }) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Volver"
                                    )
                                }
                            }
                        )
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (enlaceExterno != null) {
                            Text(
                                text = "🔗 Abierto desde enlace externo: $enlaceExterno",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(
                                    horizontal = 16.dp, vertical =
                                        6.dp
                                )
                            )
                        }

                        TabRow(selectedTabIndex = tabSeleccionada) {
                            Tab(selected = tabSeleccionada == 0, onClick = {
                                tabSeleccionada = 0
                            }, text = { Text("Listado (${pedidos.size})") })
                            Tab(selected = tabSeleccionada == 1, onClick = {
                                tabSeleccionada = 1
                            }, text = { Text("Nuevo Pedido") })
                        }

                        if (tabSeleccionada == 0) {
                            var filtroEstado by remember { mutableStateOf("Todos") }
                            var ordenarPorTotal by remember { mutableStateOf(false) }

                            val pedidosFiltrados = pedidos
                                .filter { filtroEstado == "Todos" || it.estado == filtroEstado }
                                .let { lista ->
                                    if (ordenarPorTotal) lista.sortedByDescending {
                                        mainViewModel.calcularTotalPedido(
                                            it
                                        )
                                    }
                                    else lista.sortedByDescending { it.idPedido }
                                }
                            FlowRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf("Todos", "En preparación", "En camino", "Entregado").forEach { estado ->
                                    FilterChip(
                                        selected = filtroEstado == estado,
                                        onClick = { filtroEstado = estado },
                                        label = { Text(estado, color = Color(0xFF1A1A1A)) }
                                    )
                                }
                                AssistChip(
                                    onClick = { ordenarPorTotal = !ordenarPorTotal },
                                    label = {
                                        Text(
                                            if (ordenarPorTotal) "Orden: Mayor Total" else "Orden: Recientes",
                                            color = Color(0xFF1A365D),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                )
                            }

                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(pedidosFiltrados, key = { it.idPedido }) { pedido ->
                                    val total = mainViewModel.calcularTotalPedido(pedido)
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
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement =
                                                Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                "Pedido #${pedido.idPedido} — ${pedido.cliente.nombre}",
                                                fontWeight =
                                                    FontWeight.Bold
                                            )
                                            Text("Estado: ${pedido.estado} | Total: $$total")
                                            Text(
                                                "Pizzas: ${pedido.productos.size} |  Repartidor: ${
                                                    pedido.repartidor?.nombre ?: "Pendiente"
                                                }"
                                            )
                                            Text("Tamaño: ${pedido.tamano} | Entrega: ${pedido.preferencias}", style = MaterialTheme.typography.bodySmall)

                                            Row(
                                                horizontalArrangement =
                                                    Arrangement.spacedBy(8.dp)
                                            ) {
                                                Button(
                                                    onClick = {
                                                        val actualizado =
                                                            mainViewModel.avanzarEstadoPedido(pedido)
                                                        if (actualizado != null) {
                                                            lanzarNotificacionServicio(actualizado)
                                                        }
                                                    },
                                                    enabled = pedido.estado != "Entregado"
                                                ) {
                                                    Text(if (pedido.estado == "En preparación") "En camino" else "Entregado")
                                                }

                                                OutlinedButton(onClick = {
                                                    mainViewModel.cancelarPedido(pedido.idPedido)
                                                }) {
                                                    Text("Cancelar")
                                                }

                                                IconButton(onClick = {
                                                    compartirPedido(pedido, total)
                                                }) {
                                                    Icon(
                                                        Icons.Default.Share,
                                                        contentDescription = "Compartir pedido"
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            RegistroPedidoScreen(registroViewModel = registroViewModel)
                        }
                    }
                }
            }
        }
    }

    private fun lanzarNotificacionServicio(pedido: Pedido) {
        val intentServicio = Intent(this, NotificacionPedidoService::class.java).apply {
            putExtra(NotificacionPedidoService.EXTRA_PEDIDO_ID, pedido.idPedido)
            putExtra(NotificacionPedidoService.EXTRA_CLIENTE, pedido.cliente.nombre)
            putExtra(NotificacionPedidoService.EXTRA_ESTADO, pedido.estado)
        }
        startService(intentServicio)
    }

    // Intent Implícito (Paso 3): compartir resumen con otra app
    private fun compartirPedido(pedido: Pedido, total: Double) {
        val resumen = "🍕 PizzeriaApp - Pedido #${pedido.idPedido}\n" +
                "Cliente: ${pedido.cliente.nombre}\n" +
                "Estado: ${pedido.estado}\n" +
                "Pizzas: ${pedido.productos.size}\n" +
                "Total: $$total"
        val intentCompartir = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Confirmación Pedido #${pedido.idPedido}")
            putExtra(Intent.EXTRA_TEXT, resumen)
        }
        startActivity(Intent.createChooser(intentCompartir, "Compartir pedido mediante..."))
    }
}
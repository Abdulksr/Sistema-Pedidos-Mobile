package com.pizzeriaapp.ui.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pizzeriaapp.ui.viewmodel.ConsultaViewModel
import com.pizzeriaapp.ui.viewmodel.MainViewModel
import com.pizzeriaapp.ui.viewmodel.PantallaApp
import com.pizzeriaapp.ui.viewmodel.RegistroViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PizzeriaAppScreen(
    mainViewModel: MainViewModel,
    registroViewModel: RegistroViewModel,
    consultaViewModel: ConsultaViewModel,
    modifier: Modifier = Modifier,
    logoResId: Int? = null,
    estadoWifi: String = "",
    onAbrirPedidosActivity: () -> Unit = {},
    onAbrirRepartidoresActivity: () -> Unit = {},
    onProbarBroadcastWifi: () -> Unit = {},
    onEnviarPromo: () -> Unit = {},
    onCerrarSesion: () -> Unit = {}
) {
    val pantallaActual by mainViewModel.pantallaActual.observeAsState(PantallaApp.RESUMEN)
    val cargandoMain by mainViewModel.cargando.observeAsState(false)
    val msgMain by mainViewModel.mensajeProgreso.observeAsState("")
    val cargandoRegistro by registroViewModel.cargando.observeAsState(false)
    val msgRegistro by registroViewModel.mensajeProgreso.observeAsState("")

    val cargando = cargandoMain || cargandoRegistro
    val mensajeProgreso = msgRegistro.ifBlank { msgMain }

    var pantallaIniciada by remember { mutableStateOf(false) }
    var menuExpandido by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { pantallaIniciada = true }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("🍕 ${pantallaActual.titulo}") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                actions = {
                    IconButton(onClick = { mainViewModel.recargarResumen() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Recargar resumen")
                    }
                    Box {
                        IconButton(onClick = { menuExpandido = true }) {
                            Icon(Icons.Default.Menu, contentDescription = "Abrir menú")
                        }
                        DropdownMenu(
                            expanded = menuExpandido,
                            onDismissRequest = { menuExpandido = false }) {
                            DropdownMenuItem(
                                text = { Text("Resumen General") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Home,
                                        contentDescription = null
                                    )
                                },
                                onClick = {
                                    menuExpandido = false; mainViewModel.navegarA(
                                    PantallaApp.RESUMEN
                                )
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Gestión de Clientes") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Person,
                                        contentDescription = null
                                    )
                                },
                                onClick = {
                                    menuExpandido = false; mainViewModel.navegarA(
                                    PantallaApp.CLIENTES
                                )
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Catálogo de Productos") },
                                leadingIcon = {
                                    Icon(
                                        Icons.AutoMirrored.Filled.List,
                                        contentDescription = null
                                    )
                                },
                                onClick = {
                                    menuExpandido = false; mainViewModel.navegarA(
                                    PantallaApp.PRODUCTOS
                                )
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Registro y Pedidos") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.ShoppingCart,
                                        contentDescription = null
                                    )
                                },
                                onClick = {
                                    menuExpandido = false; onAbrirPedidosActivity()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Repartidores") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Face,
                                        contentDescription = null
                                    )
                                },
                                onClick = {
                                    menuExpandido = false; onAbrirRepartidoresActivity()
                                })

                            DropdownMenuItem(
                                text = { Text("Historial de Eventos") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Info,
                                        contentDescription = null
                                    )
                                },
                                onClick = {
                                    menuExpandido = false; mainViewModel.navegarA(
                                    PantallaApp.HISTORIAL
                                )
                                })
                            DropdownMenuItem(
                                text = { Text("Cerrar Sesión") },
                                leadingIcon = {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ExitToApp,
                                        contentDescription = null
                                    )
                                },
                                onClick = {
                                    menuExpandido = false
                                    onCerrarSesion()
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedVisibility(
                visible = cargando,
                enter = fadeIn(tween(300)),
                exit = fadeOut(tween(300)),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    CircularProgressIndicator()
                    Text(
                        text = mensajeProgreso.ifBlank { "Cargando datos..." },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            AnimatedVisibility(
                visible = pantallaIniciada && !cargando,
                enter = fadeIn(tween(600)),
                exit = fadeOut(tween(350))
            ) {
                when (pantallaActual) {
                    PantallaApp.RESUMEN -> ResumenScreen(
                        mainViewModel,
                        logoResId,
                        estadoWifi,
                        onAbrirPedidosActivity,
                        onAbrirRepartidoresActivity,
                        onProbarBroadcastWifi,
                        onEnviarPromo
                    )

                    PantallaApp.CLIENTES -> ClientesScreen(consultaViewModel)
                    PantallaApp.PRODUCTOS -> ProductosScreen(consultaViewModel)
                    PantallaApp.PEDIDOS -> RegistroPedidoScreen(registroViewModel)
                    PantallaApp.HISTORIAL -> HistorialScreen(mainViewModel)
                }
            }
        }
    }
}
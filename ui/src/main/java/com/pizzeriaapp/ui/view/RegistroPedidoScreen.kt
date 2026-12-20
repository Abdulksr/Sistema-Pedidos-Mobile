package com.pizzeriaapp.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pizzeriaapp.ui.viewmodel.RegistroViewModel

@Composable
fun RegistroPedidoScreen(registroViewModel: RegistroViewModel) {
    val mensajeEstado by registroViewModel.mensajeEstado.observeAsState("")
    val clientesExistentes by registroViewModel.clientes.observeAsState(emptyList())
    val catalogo = registroViewModel.catalogo

    var nombre by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var cantidadTexto by remember { mutableStateOf("1") }
    var productoSeleccionado by remember { mutableStateOf(catalogo.firstOrNull()) }
    var menuProductosAbierto by remember { mutableStateOf(false) }
    var menuClientesAbierto by remember { mutableStateOf(false) }
    var tamano by remember { mutableStateOf("Mediana") }
    var preferenciaEntrega by remember { mutableStateOf("Entrega en puerta") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(16.dp)
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "➕ Registrar Nuevo Cliente y Pedido",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    // Selector para autocompletar con un cliente ya existente
                    Box(modifier = Modifier.fillMaxWidth()) {
                        FilledTonalButton(
                            onClick = { menuClientesAbierto = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("👤 Seleccionar cliente existente (${clientesExistentes.size})")
                        }
                        DropdownMenu(
                            expanded = menuClientesAbierto,
                            onDismissRequest = { menuClientesAbierto = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("➕ Ingresar cliente nuevo (limpiar campos)") },
                                onClick = {
                                    nombre = ""; direccion = ""; telefono = ""; email = ""
                                    menuClientesAbierto = false
                                }
                            )
                            clientesExistentes.forEach { cli ->
                                DropdownMenuItem(
                                    text = { Text("${cli.nombre} — ${cli.email}") },
                                    onClick = {
                                        nombre = cli.nombre
                                        direccion = cli.direccion
                                        telefono = cli.contacto
                                        email = cli.email
                                        menuClientesAbierto = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre del cliente") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = direccion,
                        onValueChange = { direccion = it },
                        label = { Text("Dirección de entrega") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = telefono,
                        onValueChange = { telefono = it },
                        label = { Text("Teléfono (ej. 56912345678)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    val emailError =
                        email.isNotBlank() && !com.pizzeriaapp.utils.Validacion.esEmailValido(email)
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Correo (ej. cliente@correo.com)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        isError = emailError
                    )

                    // Selector de producto del catálogo (Feedback S6 del profe Miguel)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { menuProductosAbierto = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                productoSeleccionado?.let { "Producto: ${it.nombre} ($${it.precio})" }
                                    ?: "No hay productos disponibles")

                        }
                        DropdownMenu(
                            expanded = menuProductosAbierto,
                            onDismissRequest = { menuProductosAbierto = false }
                        ) {
                            catalogo.forEach { prod ->
                                DropdownMenuItem(
                                    text = { Text("${prod.nombre} — $${prod.precio}") },
                                    onClick = {
                                        productoSeleccionado = prod
                                        menuProductosAbierto = false
                                    }
                                )
                            }
                        }
                    }

                    val cantidadError =
                        cantidadTexto.isNotBlank() && !com.pizzeriaapp.utils.Validacion.esCantidadValida(
                            cantidadTexto.toIntOrNull() ?: 0
                        )

                    OutlinedTextField(
                        value = cantidadTexto,
                        onValueChange = { cantidadTexto = it },
                        label = { Text("Cantidad (1-100)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        isError = cantidadError
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Mediana", "Familiar", "XL").forEach { opcion ->
                            FilterChip(
                                selected = tamano == opcion,
                                onClick = { tamano = opcion },
                                label = { Text(opcion) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = preferenciaEntrega,
                        onValueChange = { preferenciaEntrega = it },
                        label = { Text("Preferencia de entrega") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )


                    if (mensajeEstado.isNotBlank()) {
                        Text(
                            text = mensajeEstado,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (mensajeEstado.startsWith("Error")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        enabled = productoSeleccionado != null,
                        onClick = {
                            productoSeleccionado?.let { prod ->
                                registroViewModel.registrarClienteYPedido(
                                    nombre = nombre,
                                    direccion = direccion,
                                    telefono = telefono,
                                    email = email,
                                    producto = prod,
                                    cantidad = cantidadTexto.toIntOrNull() ?: 0,
                                    tamano = tamano,
                                    preferenciaEntrega = preferenciaEntrega,
                                    onExito = {
                                        nombre = ""; direccion = ""; telefono = ""; email =
                                        ""; cantidadTexto = "1"
                                    }
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text("Guardar Pedido")
                    }
                }
            }
        }
    }
}
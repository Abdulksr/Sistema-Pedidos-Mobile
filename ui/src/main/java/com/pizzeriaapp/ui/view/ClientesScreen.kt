package com.pizzeriaapp.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Observer
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.pizzeriaapp.data.model.Cliente
import com.pizzeriaapp.ui.viewmodel.ConsultaViewModel

@Composable
fun ClientesScreen(consultaViewModel: ConsultaViewModel) {
    // Usamos referentialEqualityPolicy() porque Cliente.equals() compara solo nombre y correo
    // para evitar duplicados; así cualquier edición de dirección, teléfono o preferencias
    // refresca la pantalla al instante.
    val lifecycleOwner = LocalLifecycleOwner.current
    var clientes by remember {
        mutableStateOf(
            consultaViewModel.clientes.value.orEmpty(),
            policy = referentialEqualityPolicy()
        )
    }
    DisposableEffect(consultaViewModel.clientes, lifecycleOwner) {
        val observer = Observer<List<Cliente>> { nuevaLista ->
            clientes = nuevaLista
        }
        consultaViewModel.clientes.observe(lifecycleOwner, observer)
        onDispose { consultaViewModel.clientes.removeObserver(observer) }
    }
    var busqueda by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }

    var mostrarDialogo by remember { mutableStateOf(false) }
    var clienteEditando by remember { mutableStateOf<Cliente?>(null) }

    var nombre by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var preferencias by remember { mutableStateOf("") }

    val listaFiltrada = consultaViewModel.filtrarClientes(clientes, busqueda)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(), horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {
                Text(
                    "👥 Clientes (${listaFiltrada.size})", style =
                        MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
                )
                Button(onClick = {
                    clienteEditando = null
                    nombre = ""; direccion = ""; telefono = ""; email = ""; preferencias = ""
                    mostrarDialogo = true
                }) { Text("+ Nuevo") }
            }
        }
        item {
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                label = { Text("Buscar cliente por nombre o correo...") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }
        if (mensaje.isNotBlank()) {
            item {
                Text(
                    text = mensaje,
                    color = if (mensaje.startsWith("Error")) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.primary
                )
            }
        }
        items(
            items = listaFiltrada,
            key = { "${it.email}_${it.nombre}_${it.contacto}_${it.direccion}_${it.preferencias}" }
        ) { cliente ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(12.dp), verticalArrangement =
                        Arrangement.spacedBy(4.dp)
                ) {
                    Text(cliente.nombre, fontWeight = FontWeight.Bold, color = Color(0xFF111111))
                    Text("Correo: ${cliente.email} | Tel: ${cliente.contacto}", color = Color(0xFF222222))
                    Text("Dirección: ${cliente.direccion}", color = Color(0xFF222222))
                    Text(
                        "Preferencias: ${cliente.preferencias}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF1A365D),
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                clienteEditando = cliente
                                nombre = cliente.nombre; direccion = cliente.direccion
                                telefono = cliente.contacto; email = cliente.email
                                preferencias = cliente.preferencias
                                mostrarDialogo = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF1565C0),
                                contentColor = Color.White
                            )
                        ) { Text("Editar", fontWeight = FontWeight.SemiBold) }
                        Button(
                            onClick = {
                                consultaViewModel.eliminarCliente(cliente.email)
                                mensaje = "Cliente ${cliente.nombre} eliminado."
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFC62828),
                                contentColor = Color.White
                            )
                        ) { Text("Eliminar", fontWeight = FontWeight.SemiBold) }
                    }
                }
            }
        }
    }

    if (mostrarDialogo) {
        AlertDialog(
            onDismissRequest = { mostrarDialogo = false },
            title = {
                Text(if (clienteEditando == null) "Nuevo Cliente" else "Editar Cliente")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = {
                        Text("Nombre")
                    }, singleLine = true)
                    OutlinedTextField(
                        value = direccion, onValueChange = { direccion = it },
                        label = { Text("Dirección") }, singleLine = true
                    )
                    OutlinedTextField(
                        value = telefono, onValueChange = { telefono = it }, label
                    = { Text("Teléfono (11+ dígitos)") }, singleLine = true
                    )
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = {
                        Text("Correo")
                    }, singleLine = true)
                    OutlinedTextField(value = preferencias, onValueChange = {
                        preferencias = it
                    }, label = { Text("Preferencias (ej. Masa delgada)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val edit = clienteEditando
                    mensaje = if (edit == null) {
                        consultaViewModel.agregarCliente(
                            nombre,
                            direccion,
                            telefono,
                            email,
                            preferencias
                        )
                    } else {
                        consultaViewModel.actualizarCliente(
                            edit.email, nombre, direccion,
                            telefono, email, preferencias
                        )
                    }
                    if (!mensaje.startsWith("Error")) mostrarDialogo = false
                }) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogo = false }) { Text("Cancelar") }
            }
        )
    }
}
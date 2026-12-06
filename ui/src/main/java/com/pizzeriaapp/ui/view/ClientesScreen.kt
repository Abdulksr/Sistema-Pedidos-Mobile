package com.pizzeriaapp.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pizzeriaapp.ui.viewmodel.ConsultaViewModel

@Composable
fun ClientesScreen(consultaViewModel: ConsultaViewModel) {
    val clientes by consultaViewModel.clientes.observeAsState(emptyList())

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "👥 Clientes Registrados (${clientes.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        items(clientes) { cliente ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(cliente.nombre, fontWeight = FontWeight.Bold)
                    Text("Correo: ${cliente.email}")
                    Text("Teléfono: ${cliente.contacto}")
                    Text("Dirección: ${cliente.direccion}")
                }
            }
        }
    }
}
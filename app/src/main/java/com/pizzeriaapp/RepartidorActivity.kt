package com.pizzeriaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pizzeriaapp.data.repository.PizzeriaRepositoryImpl
import com.pizzeriaapp.provider.PedidosContentProvider
import com.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.pizzeriaapp.ui.viewmodel.ConsultaViewModel
import com.pizzeriaapp.ui.viewmodel.PizzeriaViewModelFactory

class RepartidoresActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val factory = PizzeriaViewModelFactory(PizzeriaRepositoryImpl)

        setContent {
            PizzeriaAppTheme {
                val consultaViewModel: ConsultaViewModel = viewModel(factory = factory)
                var resultadoProvider by remember { mutableStateOf("") }

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("🛵 Repartidores y Exportación") },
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
                    LazyColumn(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text(
                                "Repartidores de la Pizzería", style =
                                    MaterialTheme.typography.titleMedium, fontWeight =
                                    FontWeight.Bold
                            )
                        }
                        items(consultaViewModel.repartidores) { rep ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(rep.nombre, fontWeight = FontWeight.Bold)
                                    Text("Contacto: ${rep.contacto}")
                                    Text(
                                        text = if (rep.disponible) "Estado: Disponible"
                                        else "Estado: En reparto",
                                        color = if (rep.disponible)
                                            MaterialTheme.colorScheme.primary else
                                            MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                        item {
                            Button(
                                onClick = {
                                    resultadoProvider = consultarContentProvider()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Consultar ContentProvider de Pedidos")
                            }
                        }
                        if (resultadoProvider.isNotBlank()) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor =
                                            MaterialTheme.colorScheme.secondaryContainer
                                    )
                                ) {
                                    Text(
                                        resultadoProvider, modifier =
                                            Modifier.padding(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun consultarContentProvider(): String {
        val sb = StringBuilder("📦 Datos desde PedidosContentProvider:\n")
        contentResolver.query(
            PedidosContentProvider.CONTENT_URI, null, null, null,
            null
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow("_id"))
                val cli = cursor.getString(cursor.getColumnIndexOrThrow("cliente"))
                val est = cursor.getString(cursor.getColumnIndexOrThrow("estado"))
                val tot = cursor.getDouble(cursor.getColumnIndexOrThrow("total"))
                sb.append("• Pedido #$id | $cli | $est | $$tot\n")
            }
        }
        return sb.toString().trim()
    }
}
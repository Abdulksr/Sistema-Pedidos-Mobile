package com.pizzeriaapp

import android.Manifest
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pizzeriaapp.data.repository.PizzeriaRepositoryImpl
import com.pizzeriaapp.receiver.ConexionWifiReceiver
import com.pizzeriaapp.service.NotificacionPedidoService
import com.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.pizzeriaapp.ui.view.PizzeriaAppScreen
import com.pizzeriaapp.ui.viewmodel.ConsultaViewModel
import com.pizzeriaapp.ui.viewmodel.MainViewModel
import com.pizzeriaapp.ui.viewmodel.PizzeriaViewModelFactory
import com.pizzeriaapp.ui.viewmodel.RegistroViewModel

class MainActivity : ComponentActivity() {

    private val estadoWifi = mutableStateOf("")
    private lateinit var wifiReceiver: ConexionWifiReceiver

    private val pedirPermisoNotificaciones = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Permiso gestionado */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pedirPermisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        wifiReceiver = ConexionWifiReceiver { _, mensaje ->
            estadoWifi.value = mensaje
        }


        val factory = PizzeriaViewModelFactory(PizzeriaRepositoryImpl)

        setContent {
            PizzeriaAppTheme {
                val mainViewModel: MainViewModel = viewModel(factory = factory)
                val registroViewModel: RegistroViewModel = viewModel(factory = factory)
                val consultaViewModel: ConsultaViewModel = viewModel(factory = factory)

                PizzeriaAppScreen(
                    mainViewModel = mainViewModel,
                    registroViewModel = registroViewModel,
                    consultaViewModel = consultaViewModel,
                    logoResId = R.drawable.ic_pizza_logo,
                    estadoWifi = estadoWifi.value,
                    onAbrirPedidosActivity = {
                        startActivity(Intent(this, PedidosActivity::class.java))
                    },
                    onAbrirRepartidoresActivity = {
                        startActivity(Intent(this, RepartidoresActivity::class.java))
                    },
                    onProbarBroadcastWifi = {
                        val intentSync = Intent(ConexionWifiReceiver.ACTION_SYNC_PEDIDOS)
                            .setPackage(packageName)
                        sendBroadcast(intentSync)
                    },
                    onEnviarPromo = {
                        val intentPromo = Intent(this, NotificacionPedidoService::class.java).apply {
                            putExtra(NotificacionPedidoService.EXTRA_PEDIDO_ID, 999)
                            putExtra(NotificacionPedidoService.EXTRA_CLIENTE, "Cliente VIP")
                            putExtra(NotificacionPedidoService.EXTRA_ESTADO, "¡20% OFF hoy en Mega Combo Familiar!")
                        }
                        startService(intentPromo)
                        PizzeriaRepositoryImpl.registrarEvento("Notificación de promoción enviada a los clientes.")
                    },
                    onCerrarSesion = {
                        startActivity(Intent(this, LoginActivity::class.java))
                        finish()
                    }
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val filter = IntentFilter().apply {
            addAction(ConexionWifiReceiver.ACTION_SYNC_PEDIDOS)
            @Suppress("DEPRECATION")
            addAction(ConnectivityManager.CONNECTIVITY_ACTION)
        }
        ContextCompat.registerReceiver(
            this, wifiReceiver, filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onStop() {
        super.onStop()
        unregisterReceiver(wifiReceiver)
    }
}
package com.pizzeriaapp.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class NotificacionPedidoService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        const val CHANNEL_ID = "pizzeria_pedidos_channel"
        const val EXTRA_PEDIDO_ID = "extra_pedido_id"
        const val EXTRA_CLIENTE = "extra_cliente"
        const val EXTRA_ESTADO = "extra_estado"
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val idPedido = intent?.getIntExtra(EXTRA_PEDIDO_ID, 100) ?: 100
        val cliente = intent?.getStringExtra(EXTRA_CLIENTE) ?: "Cliente"
        val estado = intent?.getStringExtra(EXTRA_ESTADO) ?: "En camino"

        crearCanalDeNotificacion()

        serviceScope.launch {
            delay(1000) // Simula envío en segundo plano
            mostrarNotificacion(idPedido, cliente, estado)
            stopSelf(startId)
        }
        return START_NOT_STICKY
    }

    private fun crearCanalDeNotificacion() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Notificaciones de Pedidos",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Alertas automáticas cuando tu pedido está en camino o entregado"
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as
                    NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun mostrarNotificacion(idPedido: Int, cliente: String, estado: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permiso = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            )
            if (permiso != PackageManager.PERMISSION_GRANTED) return
        }

        val notificacion = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("🍕 PizzeriaApp — Pedido #$idPedido")
            .setContentText("Hola $cliente, tu pedido ahora está: $estado")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(idPedido, notificacion)
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
package com.pizzeriaapp.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.widget.Toast

class ConexionWifiReceiver(
    private val onEstadoWifi: ((Boolean, String) -> Unit)? = null
) : BroadcastReceiver() {

    companion object {
        const val ACTION_SYNC_PEDIDOS = "com.pizzeriaapp.ACTION_SYNC_PEDIDOS"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork
        val capabilities = cm.getNetworkCapabilities(network)
        val conectadoWifi = capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true

        val mensaje = if (conectadoWifi) {
            "📶 Wi-Fi conectado: sincronizando pedidos de PizzeriaApp..."
        } else {
            "⚠️ Sin Wi-Fi: los pedidos se sincronizarán al reconectar."
        }

        Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
        onEstadoWifi?.invoke(conectadoWifi, mensaje)
    }
}
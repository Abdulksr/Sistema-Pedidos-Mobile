package com.pizzeriaapp.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.widget.Toast
import com.pizzeriaapp.data.repository.PizzeriaRepositoryImpl

/**
 * BroadcastReceiver que escucha cambios de red y el evento ACTION_SYNC_PEDIDOS.
 * Revisa si el Wi-Fi está activo para avisar si se pueden sincronizar los pedidos.
 */
class ConexionWifiReceiver(
    private val onEstadoWifi: ((Boolean, String) -> Unit)? = null
) : BroadcastReceiver() {

    companion object {
        const val ACTION_SYNC_PEDIDOS = "com.pizzeriaapp.ACTION_SYNC_PEDIDOS"

        // Pequeño filtro temporal para no duplicar el Toast/evento cuando coinciden
        // el registro dinámico de MainActivity y el estático del AndroidManifest
        private var ultimoEventoMs: Long = 0L
    }

    override fun onReceive(context: Context, intent: Intent) {
        val ahora = System.currentTimeMillis()
        if (onEstadoWifi == null && (ahora - ultimoEventoMs) < 500L) return
        ultimoEventoMs = ahora

        // Verificamos red activa, todas las redes y el estado del adaptador Wi-Fi
        // (en el emulador Android suele priorizar datos móviles aunque el Wi-Fi esté encendido)
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val activeCaps = cm.getNetworkCapabilities(cm.activeNetwork)
        @Suppress("DEPRECATION")
        val redWifiActiva = activeCaps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true ||
            cm.allNetworks.any { net ->
                cm.getNetworkCapabilities(net)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
            }
        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        val wifiEncendido = wifiManager?.isWifiEnabled == true
        val conectadoWifi = redWifiActiva || wifiEncendido

        val mensaje = if (conectadoWifi) {
            "📶 Wi-Fi conectado: sincronizando pedidos de PizzeriaApp..."
        } else {
            "⚠️ Sin Wi-Fi: los pedidos se sincronizarán al reconectar."
        }

        PizzeriaRepositoryImpl.registrarEvento("Sincronización Wi-Fi: $mensaje")

        Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
        onEstadoWifi?.invoke(conectadoWifi, mensaje)
    }
}
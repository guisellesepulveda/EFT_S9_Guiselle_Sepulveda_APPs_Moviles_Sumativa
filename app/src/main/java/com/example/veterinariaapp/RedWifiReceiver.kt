package com.example.veterinariaapp

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

class RedWifiReceiver(
    private val onEstadoWifiCambiado: (conectadoWifi: Boolean, mensaje: String) -> Unit
) : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val conectadoWifi = estaConectadoAWifi(context)
        val mensaje = construirMensaje(conectadoWifi)
        onEstadoWifiCambiado(conectadoWifi, mensaje)
    }

    companion object {
        const val ACCION_ESTADO_WIFI = "com.example.veterinariaapp.ACTION_ESTADO_WIFI"

        fun construirMensaje(conectadoWifi: Boolean): String {
            return if (conectadoWifi) {
                "Wi-Fi activo: sincronización de pedidos habilitada."
            } else {
                "Sin conexión Wi-Fi: trabajando con datos locales."
            }
        }

        fun estaConectadoAWifi(context: Context): Boolean {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false

            val redActiva = cm.activeNetwork
            if (redActiva != null) {
                val capsActiva = cm.getNetworkCapabilities(redActiva)
                if (capsActiva != null && capsActiva.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                    return true
                }
            }

            @Suppress("DEPRECATION")
            for (red in cm.allNetworks) {
                val caps = cm.getNetworkCapabilities(red) ?: continue
                if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                    return true
                }
            }

            return false
        }
    }
}
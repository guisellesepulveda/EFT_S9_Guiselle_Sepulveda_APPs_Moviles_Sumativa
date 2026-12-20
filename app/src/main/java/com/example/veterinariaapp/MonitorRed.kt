package com.example.veterinariaapp

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class EstadoRed(
    val wifiConectado: Boolean = false,
    val mensaje: String = "Verificando conexión Wi-Fi..."
)

/**
 * Observa la red durante toda la vida del proceso (se inicia en [VeterinariaApplication]).
 *
 * - Registra [RedWifiReceiver] de forma dinámica con un IntentFilter
 *   (CONNECTIVITY_ACTION + acción propia) y un NetworkCallback.
 * - Expone el estado como StateFlow para el banner de todas las Activities.
 * - Cuando el dispositivo pasa de "sin Wi-Fi" a "con Wi-Fi" emite el broadcast
 *   [SincronizacionPedidosReceiver.ACCION_SINCRONIZAR_PEDIDOS], que recibe el receiver
 *   declarado en el manifest para sincronizar pedidos y alertar al usuario.
 */
object MonitorRed {

    private val _estado = MutableStateFlow(EstadoRed())
    val estado: StateFlow<EstadoRed> = _estado.asStateFlow()

    /** Momento (epoch ms) de la última sincronización realizada por el receiver. */
    private val _ultimaSincronizacion = MutableStateFlow<Long?>(null)
    val ultimaSincronizacion: StateFlow<Long?> = _ultimaSincronizacion.asStateFlow()

    private var iniciado = false

    fun registrarSincronizacion(momento: Long = System.currentTimeMillis()) {
        _ultimaSincronizacion.value = momento
    }

    @SuppressLint("WrongConstant")
    @Synchronized
    fun iniciar(context: Context) {
        if (iniciado) return
        iniciado = true
        val app = context.applicationContext

        // Estado inicial: no se considera una "transición", así que no dispara sincronización.
        actualizar(app, RedWifiReceiver.estaConectadoAWifi(app), permitirSincronizacion = false)

        val receiver = RedWifiReceiver { conectado, _ -> actualizar(app, conectado) }
        val filtro = IntentFilter().apply {
            addAction(RedWifiReceiver.ACCION_ESTADO_WIFI)
            @Suppress("DEPRECATION")
            addAction(ConnectivityManager.CONNECTIVITY_ACTION)
        }
        ContextCompat.registerReceiver(app, receiver, filtro, ContextCompat.RECEIVER_NOT_EXPORTED)

        // CONNECTIVITY_ACTION está obsoleto en APIs nuevas: el NetworkCallback reenvía el
        // cambio como broadcast propio para que lo procese el mismo RedWifiReceiver.
        val cm = app.getSystemService(ConnectivityManager::class.java)
        cm?.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) = reenviar(app)
            override fun onLost(network: Network) = reenviar(app)
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) != _estado.value.wifiConectado) {
                    reenviar(app)
                }
            }
        })
    }

    private fun reenviar(context: Context) {
        context.sendBroadcast(
            Intent(RedWifiReceiver.ACCION_ESTADO_WIFI).setPackage(context.packageName)
        )
    }

    @Synchronized
    private fun actualizar(context: Context, conectado: Boolean, permitirSincronizacion: Boolean = true) {
        val anterior = _estado.value.wifiConectado
        _estado.value = EstadoRed(conectado, RedWifiReceiver.construirMensaje(conectado))
        if (permitirSincronizacion && conectado && !anterior) {
            context.sendBroadcast(
                Intent(SincronizacionPedidosReceiver.ACCION_SINCRONIZAR_PEDIDOS)
                    .setPackage(context.packageName)
            )
        }
    }
}

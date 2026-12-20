package com.example.veterinariaapp

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.veterinariaapp.data.model.EstadoAtencion
import com.example.veterinariaapp.data.repository.VeterinariaServiceLocator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Broadcast Receiver declarado en el manifest con un intent-filter para
 * [ACCION_SINCRONIZAR_PEDIDOS]. [MonitorRed] lo dispara al conectarse a Wi-Fi:
 * sincroniza los pedidos pendientes y envía una alerta al usuario.
 */
class SincronizacionPedidosReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACCION_SINCRONIZAR_PEDIDOS) return

        // goAsync permite terminar el trabajo en segundo plano sin bloquear onReceive.
        val resultado = goAsync()
        val app = context.applicationContext
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val pendientes = VeterinariaServiceLocator.repositorioCompartido
                    .obtenerPedidos()
                    .count { it.estado == EstadoAtencion.PENDIENTE || it.estado == EstadoAtencion.EN_PROCESO }

                MonitorRed.registrarSincronizacion()
                app.contentResolver.notifyChange(VeterinariaContentProvider.CONTENT_URI, null)

                Notificaciones.mostrar(
                    app,
                    Notificaciones.ID_SINCRONIZACION,
                    Notificaciones.construir(
                        context = app,
                        canal = Notificaciones.CANAL_SINCRONIZACION,
                        titulo = "Wi-Fi conectado",
                        texto = "Pedidos sincronizados: $pendientes pedido(s) activo(s) actualizados."
                    )
                )
            } finally {
                resultado.finish()
            }
        }
    }

    companion object {
        const val ACCION_SINCRONIZAR_PEDIDOS = "com.example.veterinariaapp.ACTION_SINCRONIZAR_PEDIDOS"
    }
}

package com.example.veterinariaapp

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.veterinariaapp.data.model.EstadoAtencion
import com.example.veterinariaapp.data.repository.VeterinariaServiceLocator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Servicio en primer plano (foreground, tipo shortService) que gestiona el reparto de un pedido
 * y envía notificaciones automáticas al cliente:
 *
 * 1. PENDIENTE  → pasa a EN_PROCESO y notifica "en camino"; programa la llegada.
 * 2. EN_PROCESO → (al cumplirse la demora o por acción manual) pasa a COMPLETADA y notifica "ha llegado".
 *
 * Al ser foreground sigue ejecutándose aunque la app pase a segundo plano.
 * Tras cada cambio avisa al Content Provider (notifyChange) para que las pantallas se refresquen.
 */
class NotificacionAtencionService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val repositorio get() = VeterinariaServiceLocator.repositorioCompartido

    /** Repartos con llegada programada, por id de pedido. */
    private val llegadas = mutableMapOf<Int, Job>()

    /** Comandos aún en proceso; el servicio se detiene cuando llega a 0. */
    private var trabajosActivos = 0

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Debe pasar a primer plano de inmediato tras startForegroundService.
        entrarEnPrimerPlano()

        val pedidoId = intent?.getIntExtra(EXTRA_PEDIDO_ID, -1) ?: -1
        val demoraMs = intent?.getLongExtra(EXTRA_DEMORA_MS, DEMORA_LLEGADA_MS) ?: DEMORA_LLEGADA_MS
        if (pedidoId < 0) {
            detenerSiNoHayTrabajo()
            return START_NOT_STICKY
        }

        trabajosActivos++
        scope.launch {
            try {
                procesar(pedidoId, demoraMs)
            } finally {
                trabajosActivos--
                detenerSiNoHayTrabajo()
            }
        }
        return START_NOT_STICKY
    }

    private suspend fun procesar(pedidoId: Int, demoraMs: Long) {
        val pedido = repositorio.obtenerPedidoPorId(pedidoId) ?: return
        when (pedido.estado) {
            EstadoAtencion.PENDIENTE -> {
                cambiarEstado(pedidoId, EstadoAtencion.EN_PROCESO)
                notificarCliente(
                    pedidoId,
                    "Pedido #$pedidoId en camino",
                    "Hola ${pedido.cliente.nombreDueno}: el pedido de ${pedido.mascota.nombre} va en camino."
                )
                programarLlegada(pedidoId, demoraMs)
            }
            EstadoAtencion.EN_PROCESO -> {
                llegadas.remove(pedidoId)?.cancel()
                marcarLlegada(pedidoId)
            }
            else -> Unit
        }
    }

    private fun programarLlegada(pedidoId: Int, demoraMs: Long) {
        trabajosActivos++
        llegadas[pedidoId] = scope.launch {
            try {
                delay(demoraMs)
                // Si el pedido se canceló o ya se entregó entretanto, no se notifica.
                if (repositorio.obtenerPedidoPorId(pedidoId)?.estado == EstadoAtencion.EN_PROCESO) {
                    marcarLlegada(pedidoId)
                }
            } finally {
                llegadas.remove(pedidoId)
                trabajosActivos--
                detenerSiNoHayTrabajo()
            }
        }
    }

    private suspend fun marcarLlegada(pedidoId: Int) {
        val pedido = repositorio.obtenerPedidoPorId(pedidoId) ?: return
        cambiarEstado(pedidoId, EstadoAtencion.COMPLETADA)
        notificarCliente(
            pedidoId,
            "Pedido #$pedidoId ha llegado",
            "El pedido de ${pedido.mascota.nombre} fue entregado a ${pedido.cliente.nombreDueno}."
        )
    }

    private suspend fun cambiarEstado(pedidoId: Int, estado: EstadoAtencion) {
        repositorio.actualizarEstadoPedido(pedidoId, estado)
        contentResolver.notifyChange(VeterinariaContentProvider.uriPedido(pedidoId), null)
    }

    private fun notificarCliente(pedidoId: Int, titulo: String, texto: String) {
        Notificaciones.mostrar(
            this,
            pedidoId,
            Notificaciones.construir(this, Notificaciones.CANAL_PEDIDOS, titulo, texto, pedidoId)
        )
    }

    private fun entrarEnPrimerPlano() {
        val notificacion = Notificaciones.construir(
            context = this,
            canal = Notificaciones.CANAL_SERVICIO,
            titulo = "Pedidos y Resumen activo",
            texto = "Monitoreando el estado de los pedidos en camino.",
            enCurso = true
        )
        val tipo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SHORT_SERVICE
        } else {
            0
        }
        ServiceCompat.startForeground(this, Notificaciones.ID_SERVICIO_EN_CURSO, notificacion, tipo)
    }

    private fun detenerSiNoHayTrabajo() {
        if (trabajosActivos <= 0) {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    /** API 34: el sistema limita los shortService (~3 min); se detiene limpiamente. */
    override fun onTimeout(startId: Int) {
        stopSelf()
    }

    /** API 35+. */
    override fun onTimeout(startId: Int, fgsType: Int) {
        stopSelf()
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_PEDIDO_ID = "extra_pedido_id"
        const val EXTRA_DEMORA_MS = "extra_demora_ms"
        const val DEMORA_LLEGADA_MS = 15_000L

        /** Inicia (o avanza) el reparto de un pedido. Debe llamarse con la app en primer plano. */
        fun avanzarReparto(context: Context, pedidoId: Int, demoraMs: Long = DEMORA_LLEGADA_MS) {
            val intent = Intent(context, NotificacionAtencionService::class.java).apply {
                putExtra(EXTRA_PEDIDO_ID, pedidoId)
                putExtra(EXTRA_DEMORA_MS, demoraMs)
            }
            ContextCompat.startForegroundService(context, intent)
        }
    }
}

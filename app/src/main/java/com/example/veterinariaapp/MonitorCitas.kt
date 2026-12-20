package com.example.veterinariaapp

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.veterinariaapp.data.repository.ReglasNotificacion
import com.example.veterinariaapp.data.repository.VeterinariaServiceLocator
import com.example.veterinariaapp.utils.ValidacionesUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Notificaciones automáticas de "cita próxima" (se inicia en [VeterinariaApplication]).
 *
 * Revisa las atenciones cada [INTERVALO_REVISION_MS] y también cada vez que cambian
 * (ContentObserver sobre el Content Provider, por ejemplo al registrar una nueva atención).
 * La condición para avisar está en [ReglasNotificacion.citasProximasPorNotificar]:
 * atención "En espera" cuya cita es dentro de los próximos 60 minutos.
 */
object MonitorCitas {

    const val INTERVALO_REVISION_MS = 30_000L
    private const val TAG = "MonitorCitas"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val mutex = Mutex()
    private val notificadas = mutableSetOf<Int>()
    private var iniciado = false

    fun iniciar(context: Context) {
        if (iniciado) return
        iniciado = true
        val app = context.applicationContext

        // Revisión periódica mientras el proceso de la app está activo.
        scope.launch {
            while (isActive) {
                revisarAhora(app)
                delay(INTERVALO_REVISION_MS)
            }
        }

        // Revisión inmediata cuando cambian las atenciones.
        app.contentResolver.registerContentObserver(
            VeterinariaContentProvider.CONTENT_URI,
            true,
            object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean) {
                    scope.launch { revisarAhora(app) }
                }
            }
        )
    }

    /** Aplica la regla y publica un aviso por cada cita próxima. Devuelve los ids notificados. */
    suspend fun revisarAhora(context: Context, ahora: Long = System.currentTimeMillis()): List<Int> =
        try {
            mutex.withLock {
                val pedidos = VeterinariaServiceLocator.repositorioCompartido.obtenerPedidos()
                val proximas = ReglasNotificacion.citasProximasPorNotificar(pedidos, ahora, notificadas)
                for (pedido in proximas) {
                    val fecha = ValidacionesUtils.formatearFechaHora(pedido.fechaHoraCita ?: ahora)
                    Notificaciones.notificarCitaProxima(context, pedido.id, pedido.mascota.nombre, fecha)
                    notificadas += pedido.id
                }
                proximas.map { it.id }
            }
        } catch (e: Exception) {
            // Un fallo al revisar no debe cerrar la app: se registra y se reintenta en la próxima vuelta.
            Log.e(TAG, "No se pudieron revisar las citas próximas", e)
            emptyList()
        }
}

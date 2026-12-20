package com.example.veterinariaapp

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/** Canales y construcción de notificaciones compartidos por el Service, Receivers y Portal Cliente. */
object Notificaciones {

    const val CANAL_PEDIDOS = "canal_estado_pedidos"
    const val CANAL_SINCRONIZACION = "canal_sincronizacion"
    const val CANAL_SERVICIO = "canal_servicio_reparto"
    const val CANAL_RECORDATORIOS = "canal_recordatorios_citas"
    const val CANAL_PROMOCIONES = "canal_promociones_especiales"

    const val ID_SERVICIO_EN_CURSO = 1
    const val ID_SINCRONIZACION = 2
    const val ID_CITA_PROXIMA_BASE = 1000
    const val ID_RECORDATORIO_BASE = 2000
    const val ID_PROMOCION_BASE = 3000

    fun crearCanales(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannels(
            listOf(
                NotificationChannel(
                    CANAL_PEDIDOS,
                    "Estado de atenciones y pedidos",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply { description = "Avisos cuando una atención cambia de estado (en camino, finalizada, etc.)" },
                NotificationChannel(
                    CANAL_SINCRONIZACION,
                    "Sincronización de datos",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply { description = "Alertas de sincronización al conectarse a Wi-Fi" },
                NotificationChannel(
                    CANAL_SERVICIO,
                    "Seguimiento en curso",
                    NotificationManager.IMPORTANCE_LOW
                ).apply { description = "Notificación persistente del servicio de seguimiento" },
                NotificationChannel(
                    CANAL_RECORDATORIOS,
                    "Recordatorios de Citas y Controles",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply { description = "Notificaciones automáticas de citas próximas y controles preventivos de mascotas" },
                NotificationChannel(
                    CANAL_PROMOCIONES,
                    "Promociones y Ofertas Especiales",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply { description = "Notificaciones de descuentos y promociones especiales para clientes" }
            )
        )
    }

    fun puedeNotificar(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    /** PendingIntent (intent explícito) que abre el seguimiento del pedido indicado. */
    fun intentSeguimiento(context: Context, pedidoId: Int?): PendingIntent {
        val intent = Intent(context, SeguimientoAtencionActivity::class.java).apply {
            pedidoId?.let { putExtra(SeguimientoAtencionActivity.EXTRA_PEDIDO_ID, it) }
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            pedidoId ?: 0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun construir(
        context: Context,
        canal: String,
        titulo: String,
        texto: String,
        pedidoId: Int? = null,
        enCurso: Boolean = false
    ): Notification =
        NotificationCompat.Builder(context, canal)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setContentIntent(intentSeguimiento(context, pedidoId))
            .setPriority(
                if (enCurso) NotificationCompat.PRIORITY_LOW else NotificationCompat.PRIORITY_HIGH
            )
            .setOngoing(enCurso)
            .setAutoCancel(!enCurso)
            .build()

    /** Publica la notificación solo si el usuario concedió el permiso (API 33+). */
    fun mostrar(context: Context, id: Int, notificacion: Notification) {
        if (!puedeNotificar(context)) return
        try {
            NotificationManagerCompat.from(context).notify(id, notificacion)
        } catch (_: SecurityException) {
            // Permiso revocado entre la comprobación y la publicación: se omite el aviso.
        }
    }

    /** Avisos automáticos a clientes: Cita Próxima */
    fun notificarCitaProxima(context: Context, pedidoId: Int, nombreMascota: String, fechaHora: String) {
        mostrar(
            context,
            ID_CITA_PROXIMA_BASE + pedidoId,
            construir(
                context = context,
                canal = CANAL_RECORDATORIOS,
                titulo = "⏰ Cita próxima a realizarse",
                texto = "¡Hola! La atención médica de $nombreMascota está próxima a realizarse ($fechaHora). Te esperamos en la clínica.",
                pedidoId = pedidoId
            )
        )
    }

    /** Avisos automáticos a clientes: Recordatorio de Control / Vacuna */
    fun notificarRecordatorioControl(context: Context, id: Int, titulo: String, mensaje: String) {
        mostrar(
            context,
            ID_RECORDATORIO_BASE + id,
            construir(
                context = context,
                canal = CANAL_RECORDATORIOS,
                titulo = "🩺 $titulo",
                texto = mensaje
            )
        )
    }

    /** Avisos automáticos a clientes: Promoción Especial */
    fun notificarPromocionEspecial(context: Context, id: Int, titulo: String, mensaje: String) {
        mostrar(
            context,
            ID_PROMOCION_BASE + id,
            construir(
                context = context,
                canal = CANAL_PROMOCIONES,
                titulo = "🎁 $titulo",
                texto = mensaje
            )
        )
    }
}

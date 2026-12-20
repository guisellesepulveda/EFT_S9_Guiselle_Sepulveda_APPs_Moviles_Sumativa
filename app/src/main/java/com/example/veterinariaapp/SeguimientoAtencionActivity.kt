package com.example.veterinariaapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import com.example.veterinariaapp.data.model.EstadoAtencion
import com.example.veterinariaapp.data.model.Pedido
import com.example.veterinariaapp.ui.screens.PantallaSeguimiento
import com.example.veterinariaapp.ui.theme.VeterinariaAppTheme
import com.example.veterinariaapp.ui.viewmodel.SeguimientoUi
import com.example.veterinariaapp.ui.viewmodel.SeguimientoViewModel
import com.example.veterinariaapp.ui.viewmodel.VeterinariaViewModelFactory

/**
 * Pedidos y Resumen. Se abre de tres formas:
 * - Intent explícito con [EXTRA_PEDIDO_ID] (desde Pedidos, Main o una notificación).
 * - Intent filter (deep link) desde un enlace externo de confirmación:
 *   `veterinariaapp://confirmacion?id=102` o `https://veterinariaapp.example.com/confirmacion?id=102`.
 * - Sin id: muestra todos los repartos activos.
 */
class SeguimientoAtencionActivity : ComponentActivity() {

    private val viewModel: SeguimientoViewModel by viewModels { VeterinariaViewModelFactory() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        viewModel.cargar(pedidoIdDesde(intent))
        observarPedidos(this) { viewModel.refrescar() }

        setContent {
            VeterinariaAppTheme {
                val estado by viewModel.estado.observeAsState(SeguimientoUi.Cargando)
                PantallaSeguimiento(
                    estado = estado,
                    onIniciarReparto = { NotificacionAtencionService.avanzarReparto(this, it.id) },
                    onCompartir = { compartirPedido(it) },
                    onEnviarCorreo = { enviarPedidoPorCorreo(it) },
                    onVerDetalle = { abrirSeguimiento(it.id) },
                    onCambiarEstado = { pedido, nuevo ->
                        viewModel.cambiarEstado(pedido, nuevo) { anterior ->
                            notificarCambioEstado(pedido, anterior, nuevo)
                        }
                    },
                    onVolver = { finish() }
                )
            }
        }
    }

    /**
     * Avisa del cambio manual a las demás pantallas y notifica al cliente el nuevo estado
     * de su atención (en espera, en atención, finalizada o cancelada).
     */
    private fun notificarCambioEstado(pedido: Pedido, anterior: EstadoAtencion, nuevo: EstadoAtencion) {
        contentResolver.notifyChange(VeterinariaContentProvider.uriPedido(pedido.id), null)
        if (nuevo == anterior) return
        Notificaciones.mostrar(
            this,
            pedido.id,
            Notificaciones.construir(
                context = this,
                canal = Notificaciones.CANAL_PEDIDOS,
                titulo = "Atención #${pedido.id}: ${nuevo.etiqueta}",
                texto = "La atención de ${pedido.mascota.nombre} (${pedido.cliente.nombreDueno}) " +
                    "cambió de \"${anterior.etiqueta}\" a \"${nuevo.etiqueta}\".",
                pedidoId = pedido.id
            )
        )
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.cargar(pedidoIdDesde(intent))
    }

    companion object {
        const val EXTRA_PEDIDO_ID = "extra_pedido_id"

        /** Enlace de confirmación que abre esta Activity mediante su intent-filter. */
        fun enlaceConfirmacion(pedidoId: Int): String = "veterinariaapp://confirmacion?id=$pedidoId"

        /** Obtiene el id desde el extra (intent explícito) o desde el URI (deep link). */
        fun pedidoIdDesde(intent: Intent?): Int? {
            if (intent == null) return null
            if (intent.hasExtra(EXTRA_PEDIDO_ID)) {
                return intent.getIntExtra(EXTRA_PEDIDO_ID, -1).takeIf { it >= 0 }
            }
            val uri: Uri = intent.data ?: return null
            return uri.getQueryParameter("id")?.toIntOrNull()
                ?: uri.lastPathSegment?.toIntOrNull()
        }
    }
}

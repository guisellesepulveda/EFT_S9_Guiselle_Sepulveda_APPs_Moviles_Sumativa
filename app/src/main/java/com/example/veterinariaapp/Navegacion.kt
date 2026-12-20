package com.example.veterinariaapp

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.core.net.toUri
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.example.veterinariaapp.data.model.Pedido
import com.example.veterinariaapp.utils.ValidacionesUtils

// ---------------------------------------------------------------------------
// Intents explícitos: navegación entre Activities de la app.
// ---------------------------------------------------------------------------

fun Context.abrirPrincipal() =
    startActivity(
        Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    )

fun Context.abrirLogin() =
    startActivity(
        Intent(this, LoginActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
    )

fun Context.abrirFormularioPedido() =
    startActivity(Intent(this, FormularioPedidoActivity::class.java))

fun Context.abrirPedidos() =
    startActivity(
        Intent(this, PedidosActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    )

fun Context.abrirClientes() =
    startActivity(Intent(this, ClientesActivity::class.java))

fun Context.abrirPortalCliente() =
    startActivity(Intent(this, PortalClienteActivity::class.java))

fun Context.abrirSeguimiento(pedidoId: Int? = null) =
    startActivity(
        Intent(this, SeguimientoAtencionActivity::class.java).apply {
            pedidoId?.let { putExtra(SeguimientoAtencionActivity.EXTRA_PEDIDO_ID, it) }
        }
    )

// ---------------------------------------------------------------------------
// Intents implícitos: compartir con otras apps.
// ---------------------------------------------------------------------------

fun resumenPedido(pedido: Pedido): String =
    "VeterinariaApp · Atención #${pedido.id}\n" +
        "Cliente: ${pedido.cliente.nombreDueno} (${pedido.cliente.telefono})\n" +
        "Mascota: ${pedido.mascota.nombre} (${pedido.mascota.especie})\n" +
        "Motivo consulta: ${pedido.motivoConsulta}\n" +
        (if (pedido.diagnosticoTratamiento.isNotBlank()) "Diagnóstico/Tratamiento: ${pedido.diagnosticoTratamiento}\n" else "") +
        (if (pedido.indicacionesCuidado.isNotBlank()) "Indicaciones cuidado: ${pedido.indicacionesCuidado}\n" else "") +
        "Productos/Servicios: ${pedido.productos.joinToString { it.nombre }}\n" +
        "Estado: ${pedido.estado.etiqueta}\n" +
        "Total: ${ValidacionesUtils.formatearClp(pedido.calcularTotal())}\n" +
        "Confirmación: ${SeguimientoAtencionActivity.enlaceConfirmacion(pedido.id)}"

/** ACTION_SEND: el usuario elige la app (mensajería, SMS, correo...). */
fun Context.compartirTexto(asunto: String, texto: String, tituloSelector: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, asunto)
        putExtra(Intent.EXTRA_TEXT, texto)
    }
    startActivity(Intent.createChooser(intent, tituloSelector))
}

fun Context.compartirPedido(pedido: Pedido) =
    compartirTexto("Atención #${pedido.id} - VeterinariaApp", resumenPedido(pedido), "Compartir atención médica")

/** ACTION_SENDTO con mailto: solo responden apps de correo. */
fun Context.enviarPedidoPorCorreo(pedido: Pedido) {
    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = "mailto:".toUri()
        putExtra(Intent.EXTRA_SUBJECT, "Ficha de atención #${pedido.id} - VeterinariaApp")
        putExtra(Intent.EXTRA_TEXT, resumenPedido(pedido))
    }
    try {
        startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(this, "No hay una app de correo instalada", Toast.LENGTH_SHORT).show()
    }
}

// ---------------------------------------------------------------------------
// Content Provider: observar cambios para refrescar las pantallas.
// ---------------------------------------------------------------------------

/**
 * Registra un ContentObserver sobre los pedidos mientras la Activity está iniciada.
 * El Service, el Receiver y el propio Provider llaman a notifyChange tras cada cambio.
 */
fun LifecycleOwner.observarPedidos(context: Context, onCambio: () -> Unit) {
    val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) = onCambio()
    }
    lifecycle.addObserver(object : DefaultLifecycleObserver {
        override fun onStart(owner: LifecycleOwner) {
            context.contentResolver.registerContentObserver(
                VeterinariaContentProvider.CONTENT_URI, true, observer
            )
            onCambio() // refresca al volver a la pantalla
        }

        override fun onStop(owner: LifecycleOwner) {
            context.contentResolver.unregisterContentObserver(observer)
        }
    })
}

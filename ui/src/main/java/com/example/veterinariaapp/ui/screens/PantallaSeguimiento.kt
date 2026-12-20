package com.example.veterinariaapp.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.veterinariaapp.data.model.EstadoAtencion
import com.example.veterinariaapp.data.model.Pedido
import com.example.veterinariaapp.ui.viewmodel.SeguimientoUi
import com.example.veterinariaapp.utils.ValidacionesUtils

/** Pedidos y Resumen: detalle de un pedido o lista de pedidos activos. */
@Composable
fun PantallaSeguimiento(
    estado: SeguimientoUi,
    onIniciarReparto: (Pedido) -> Unit,
    onCompartir: (Pedido) -> Unit,
    onEnviarCorreo: (Pedido) -> Unit,
    onVerDetalle: (Pedido) -> Unit,
    onCambiarEstado: (Pedido, EstadoAtencion) -> Unit,
    onVolver: () -> Unit
) {
    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = "Atenciones y Seguimiento",
                subtitulo = when (estado) {
                    is SeguimientoUi.Detalle -> "Atención #${estado.pedido.id}"
                    is SeguimientoUi.Activos -> "Atenciones en curso"
                    else -> null
                },
                onVolver = onVolver
            )
        }
    ) { innerPadding ->
        ContenidoCentrado(modifier = Modifier.padding(innerPadding)) {
            // Transición suave (crossfade) entre "cargando", el detalle y la lista. Solo se anima
            // al cambiar de tipo de contenido, no en cada refresco de los datos.
            AnimatedContent(
                targetState = estado,
                contentKey = { it::class },
                transitionSpec = { fadeIn(Animaciones.fundido()) togetherWith fadeOut(Animaciones.fundido()) },
                label = "contenido_seguimiento"
            ) { estado ->
                when (estado) {
                    SeguimientoUi.Cargando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                    is SeguimientoUi.NoEncontrado -> Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AlertaErrorGlobal("No se encontró la atención #${estado.pedidoId}.")
                        OutlinedButton(onClick = onVolver, modifier = Modifier.fillMaxWidth()) { Text("Volver") }
                    }
                    is SeguimientoUi.Detalle -> DetalleSeguimiento(
                        pedido = estado.pedido,
                        onIniciarReparto = { onIniciarReparto(estado.pedido) },
                        onCompartir = { onCompartir(estado.pedido) },
                        onEnviarCorreo = { onEnviarCorreo(estado.pedido) },
                        onCambiarEstado = { onCambiarEstado(estado.pedido, it) }
                    )
                    is SeguimientoUi.Activos -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (estado.pedidos.isEmpty()) {
                            item { EstadoVacio("No hay atenciones activas.") }
                        }
                        items(estado.pedidos, key = { it.id }) { pedido ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(pedido.cliente.nombreDueno, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    EncabezadoEstado(pedido.estado) { onCambiarEstado(pedido, it) }
                                    LineaTiempo(pedido.estado)
                                    TextButton(onClick = { onVerDetalle(pedido) }) { Text("Ver detalle completo") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetalleSeguimiento(
    pedido: Pedido,
    onIniciarReparto: () -> Unit,
    onCompartir: () -> Unit,
    onEnviarCorreo: () -> Unit,
    onCambiarEstado: (EstadoAtencion) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(pedido.cliente.nombreDueno, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Teléfono: ${pedido.cliente.telefono}")
                    Text("Dirección: ${pedido.cliente.direccion}")
                    Text("Mascota: ${pedido.mascota.nombre} (${pedido.mascota.especie})")
                    Text("Antecedentes de la mascota: ${pedido.mascota.antecedentesRelevantes}")
                    pedido.veterinarioAsignado?.let { vet ->
                        Text("Médico Veterinario Asignado: ${vet.nombre} (${vet.cargo})", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                    Text("Motivo de consulta: ${pedido.motivoConsulta}")
                    pedido.fechaHoraCita?.let {
                        Text("Fecha y hora de la cita: ${ValidacionesUtils.formatearFechaHora(it)}", fontWeight = FontWeight.SemiBold)
                    }
                    if (pedido.diagnosticoTratamiento.isNotBlank()) {
                        Text("Diagnóstico / Tratamiento: ${pedido.diagnosticoTratamiento}", fontWeight = FontWeight.SemiBold)
                    }
                    if (pedido.indicacionesCuidado.isNotBlank()) {
                        Text("Indicaciones de cuidado: ${pedido.indicacionesCuidado}")
                    }
                    Text("Servicios / Productos: ${pedido.productos.joinToString { it.nombre }}")
                    Text(
                        "Total: ${ValidacionesUtils.formatearClp(pedido.calcularTotal())}",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    ChipEstado(pedido.estado)
                }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    EncabezadoEstado(pedido.estado, onCambiarEstado)
                    Spacer(Modifier.size(8.dp))
                    LineaTiempo(pedido.estado)
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (pedido.estado == EstadoAtencion.PENDIENTE || pedido.estado == EstadoAtencion.EN_PROCESO) {
                    Button(onClick = onIniciarReparto, modifier = Modifier.fillMaxWidth()) {
                        Text(textoActualizar(pedido.estado))
                    }
                }
                FilaBotones {
                    OutlinedButton(onClick = onCompartir, modifier = Modifier.weight(1f)) { Text("Compartir") }
                    OutlinedButton(onClick = onEnviarCorreo, modifier = Modifier.weight(1f)) { Text("Enviar por correo") }
                }
            }
        }
    }
}

/**
 * Título "Estado de la atención" con un selector para cambiar el estado manualmente.
 */
@Composable
private fun EncabezadoEstado(estado: EstadoAtencion, onCambiar: (EstadoAtencion) -> Unit) {
    var abierto by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(1f)) { TituloSeccion("Estado de la atención") }
        Box {
            OutlinedButton(
                onClick = { abierto = true },
                modifier = Modifier.testTag("selector_estado")
            ) {
                Text(estado.etiqueta)
                Icon(Icons.Default.ArrowDropDown, contentDescription = "Cambiar estado")
            }
            DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
                EstadoAtencion.entries.forEach { opcion ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                opcion.etiqueta,
                                fontWeight = if (opcion == estado) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        enabled = opcion != estado,
                        onClick = {
                            abierto = false
                            onCambiar(opcion)
                        },
                        modifier = Modifier.testTag("estado_${opcion.name}")
                    )
                }
            }
        }
    }
}

/** Línea de tiempo simple: En espera (Pendiente) → En atención → Finalizada. */
@Composable
private fun LineaTiempo(estado: EstadoAtencion) {
    val pasos = listOf("En espera", "En atención", "Finalizada")
    val alcanzado = when (estado) {
        EstadoAtencion.PENDIENTE -> 0
        EstadoAtencion.EN_PROCESO -> 1
        EstadoAtencion.COMPLETADA -> 2
        EstadoAtencion.CANCELADA -> -1
    }
    if (alcanzado < 0) {
        Text("Atención cancelada", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        pasos.forEachIndexed { i, paso ->
            val hecho = i <= alcanzado
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .background(
                            color = if (hecho) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant,
                            shape = CircleShape
                        )
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    paso,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (i == alcanzado) FontWeight.Bold else FontWeight.Normal,
                    color = if (hecho) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

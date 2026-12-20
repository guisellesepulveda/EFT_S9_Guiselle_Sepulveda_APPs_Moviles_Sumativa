package com.example.veterinariaapp.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.veterinariaapp.utils.ValidacionesUtils

enum class CriterioOrdenPedidos(val etiqueta: String) {
    RECIENTES("Más recientes (ID ⬇)"),
    ANTIGUOS("Más antiguos (ID ⬆)"),
    CLIENTE_AZ("Cliente (A-Z)"),
    MONTO_DESC("Monto (Mayor a menor)")
}

/** Texto del botón "Actualizar" según el estado actual del pedido. */
fun textoActualizar(estado: EstadoAtencion): String = when (estado) {
    EstadoAtencion.PENDIENTE -> "Iniciar atención"
    EstadoAtencion.EN_PROCESO -> "Finalizar atención"
    else -> "Actualizar"
}

/**
 * Listado de atenciones/pedidos con LazyColumn, con búsqueda, filtrado por estado y ordenamiento.
 */
@Composable
fun PantallaListadoPedidos(
    pedidos: List<Pedido>,
    cargando: Boolean,
    error: String?,
    wifiConectado: Boolean,
    mensajeRed: String,
    onActualizar: (Pedido) -> Unit,
    onCancelar: (Pedido) -> Unit,
    onEliminar: (Pedido) -> Unit = {},
    onCompartir: (Pedido) -> Unit,
    onSeguimiento: (Pedido) -> Unit,
    onNuevoPedido: () -> Unit,
    onExportar: () -> Unit,
    onVolver: () -> Unit
) {
    var pedidoAEliminar by remember { mutableStateOf<Pedido?>(null) }
    var textoBusqueda by remember { mutableStateOf("") }
    var estadoFiltro by remember { mutableStateOf<EstadoAtencion?>(null) }
    var criterioOrden by remember { mutableStateOf(CriterioOrdenPedidos.RECIENTES) }
    var mostrarMenuOrden by remember { mutableStateOf(false) }

    // Filtrado y Ordenamiento
    val pedidosFiltrados = remember(pedidos, textoBusqueda, estadoFiltro, criterioOrden) {
        pedidos
            .filter { p ->
                val coincideTexto = textoBusqueda.isBlank() ||
                    p.cliente.nombreDueno.contains(textoBusqueda, ignoreCase = true) ||
                    p.mascota.nombre.contains(textoBusqueda, ignoreCase = true) ||
                    p.motivoConsulta.contains(textoBusqueda, ignoreCase = true)
                val coincideEstado = estadoFiltro == null || p.estado == estadoFiltro
                coincideTexto && coincideEstado
            }
            .let { lista ->
                when (criterioOrden) {
                    CriterioOrdenPedidos.RECIENTES -> lista.sortedByDescending { it.id }
                    CriterioOrdenPedidos.ANTIGUOS -> lista.sortedBy { it.id }
                    CriterioOrdenPedidos.CLIENTE_AZ -> lista.sortedBy { it.cliente.nombreDueno.lowercase() }
                    CriterioOrdenPedidos.MONTO_DESC -> lista.sortedByDescending { it.calcularTotal() }
                }
            }
    }

    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = "Atenciones Médicas y Pedidos",
                subtitulo = "${pedidosFiltrados.size} de ${pedidos.size} registrados",
                onVolver = onVolver,
                mostrarProgreso = cargando
            ) {
                IconButton(onClick = onExportar) {
                    Icon(Icons.Default.FileUpload, contentDescription = "Exportar registros")
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNuevoPedido,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nueva atención") }
            )
        }
    ) { innerPadding ->
        ContenidoCentrado(modifier = Modifier.padding(innerPadding)) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("lista_pedidos"),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { BannerEstadoRed(wifiConectado, mensajeRed) }
                error?.let { item { AlertaErrorGlobal(it) } }

                // Barra de Búsqueda y Ordenamiento
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = textoBusqueda,
                            onValueChange = { textoBusqueda = it },
                            label = { Text("Buscar por cliente, mascota o motivo...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            trailingIcon = {
                                if (textoBusqueda.isNotBlank()) {
                                    IconButton(onClick = { textoBusqueda = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Limpiar búsqueda")
                                    }
                                }
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Filtrar estado:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Box {
                                OutlinedButton(onClick = { mostrarMenuOrden = true }) {
                                    Icon(Icons.Default.FilterList, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text(criterioOrden.etiqueta)
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                }
                                DropdownMenu(expanded = mostrarMenuOrden, onDismissRequest = { mostrarMenuOrden = false }) {
                                    CriterioOrdenPedidos.entries.forEach { op ->
                                        DropdownMenuItem(
                                            text = { Text(op.etiqueta, fontWeight = if (op == criterioOrden) FontWeight.Bold else FontWeight.Normal) },
                                            onClick = {
                                                criterioOrden = op
                                                mostrarMenuOrden = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Chips de filtrado por Estado
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = estadoFiltro == null,
                                onClick = { estadoFiltro = null },
                                label = { Text("Todos (${pedidos.size})") }
                            )
                            EstadoAtencion.entries.forEach { st ->
                                val cant = pedidos.count { it.estado == st }
                                FilterChip(
                                    selected = estadoFiltro == st,
                                    onClick = { estadoFiltro = if (estadoFiltro == st) null else st },
                                    label = { Text("${st.etiqueta} ($cant)") }
                                )
                            }
                        }
                    }
                }

                if (pedidosFiltrados.isEmpty() && !cargando) {
                    item(key = "sin_resultados") {
                        Box(animacionItem()) {
                            EstadoVacio("No se encontraron atenciones con los criterios seleccionados.")
                        }
                    }
                }

                // Al filtrar, buscar u ordenar, las tarjetas entran y salen con fade.
                items(pedidosFiltrados, key = { it.id }) { pedido ->
                    Box(animacionItem()) {
                        TarjetaPedido(
                            pedido = pedido,
                            onActualizar = { onActualizar(pedido) },
                            onCancelar = { onCancelar(pedido) },
                            onSolicitarEliminar = { pedidoAEliminar = pedido },
                            onCompartir = { onCompartir(pedido) },
                            onSeguimiento = { onSeguimiento(pedido) }
                        )
                    }
                }
            }
        }
    }

    pedidoAEliminar?.let { pedido ->
        AlertDialog(
            onDismissRequest = { pedidoAEliminar = null },
            title = { Text("Eliminar Atención Médica") },
            text = { Text("¿Estás seguro de que deseas eliminar la atención #${pedido.id} de ${pedido.mascota.nombre} (${pedido.cliente.nombreDueno})? Esta acción no se puede deshacer.") },
            confirmButton = {
                Button(
                    onClick = {
                        onEliminar(pedido)
                        pedidoAEliminar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { pedidoAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun TarjetaPedido(
    pedido: Pedido,
    onActualizar: () -> Unit,
    onCancelar: () -> Unit,
    onSolicitarEliminar: () -> Unit,
    onCompartir: () -> Unit,
    onSeguimiento: () -> Unit
) {
    val activo = pedido.estado == EstadoAtencion.PENDIENTE || pedido.estado == EstadoAtencion.EN_PROCESO

    Card(modifier = Modifier.fillMaxWidth().testTag("pedido_${pedido.id}")) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = pedido.cliente.nombreDueno,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "#${pedido.id}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            ChipEstado(pedido.estado)
            pedido.fechaHoraCita?.let {
                Text(
                    text = "Cita: ${ValidacionesUtils.formatearFechaHora(it)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            pedido.veterinarioAsignado?.let { vet ->
                Text(
                    text = "Médico asignado: ${vet.nombre} (${vet.cargo})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "Mascota: ${pedido.mascota.nombre} (${pedido.mascota.especie})",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Motivo: ${pedido.motivoConsulta}",
                style = MaterialTheme.typography.bodyMedium
            )

            if (pedido.diagnosticoTratamiento.isNotBlank()) {
                Text(
                    text = "Diagnóstico/Tratamiento: ${pedido.diagnosticoTratamiento}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (pedido.indicacionesCuidado.isNotBlank()) {
                Text(
                    text = "Indicaciones de cuidado: ${pedido.indicacionesCuidado}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = "Total: ${ValidacionesUtils.formatearClp(pedido.calcularTotal())}",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            FilaBotones {
                Button(
                    onClick = onActualizar,
                    enabled = activo,
                    modifier = Modifier.weight(1f)
                ) { Text(textoActualizar(pedido.estado)) }
                OutlinedButton(
                    onClick = onCancelar,
                    enabled = activo,
                    modifier = Modifier.weight(1f)
                ) { Text("Cancelar") }
            }
            FilaBotones {
                TextButton(onClick = onSeguimiento, modifier = Modifier.weight(1f)) {
                    Text("Seguimiento")
                }
                TextButton(onClick = onCompartir, modifier = Modifier.weight(1f)) {
                    Text("Compartir")
                }
                IconButton(onClick = onSolicitarEliminar) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar atención", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

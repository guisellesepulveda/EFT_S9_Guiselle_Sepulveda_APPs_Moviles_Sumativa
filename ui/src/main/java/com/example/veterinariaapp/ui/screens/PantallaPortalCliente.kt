package com.example.veterinariaapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.veterinariaapp.data.model.Cliente
import com.example.veterinariaapp.data.model.Pedido
import com.example.veterinariaapp.data.model.Promocion
import com.example.veterinariaapp.data.model.RecordatorioControl
import com.example.veterinariaapp.ui.viewmodel.PortalClienteUiState
import com.example.veterinariaapp.utils.ValidacionesUtils

@Composable
fun PantallaPortalCliente(
    uiState: PortalClienteUiState,
    onSeleccionarCliente: (Cliente) -> Unit,
    onNotificarCitaProxima: (Pedido) -> Unit = {},
    onNotificarRecordatorio: (RecordatorioControl) -> Unit = {},
    onNotificarPromocion: (Promocion) -> Unit = {},
    onVerSeguimiento: (Pedido) -> Unit = {},
    onVolver: () -> Unit
) {
    var pestañaSeleccionada by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = "Portal del Cliente",
                subtitulo = uiState.clienteSeleccionado?.let { "Tutor: ${it.nombreDueno}" } ?: "Consultas y Notificaciones",
                onVolver = onVolver,
                mostrarProgreso = uiState.cargando
            )
        }
    ) { innerPadding ->
        ContenidoCentrado(modifier = Modifier.padding(innerPadding)) {
            Column(modifier = Modifier.fillMaxSize()) {
                SelectorClienteHeader(
                    clientes = uiState.clientesDisponibles,
                    seleccionado = uiState.clienteSeleccionado,
                    onSeleccionar = onSeleccionarCliente
                )

                TabRow(selectedTabIndex = pestañaSeleccionada) {
                    Tab(
                        selected = pestañaSeleccionada == 0,
                        onClick = { pestañaSeleccionada = 0 },
                        text = { Text("Atenciones (${uiState.pedidosActivos.size})") }
                    )
                    Tab(
                        selected = pestañaSeleccionada == 1,
                        onClick = { pestañaSeleccionada = 1 },
                        text = { Text("Historial (${uiState.historialPedidos.size})") }
                    )
                    Tab(
                        selected = pestañaSeleccionada == 2,
                        onClick = { pestañaSeleccionada = 2 },
                        text = { Text("Recordatorios (${uiState.recordatorios.size})") }
                    )
                    Tab(
                        selected = pestañaSeleccionada == 3,
                        onClick = { pestañaSeleccionada = 3 },
                        text = { Text("Promociones (${uiState.promociones.size})") }
                    )
                }

                when (pestañaSeleccionada) {
                    0 -> ListaAtencionesActivas(
                        pedidos = uiState.pedidosActivos,
                        onVerSeguimiento = onVerSeguimiento,
                        onNotificarCita = onNotificarCitaProxima
                    )
                    1 -> ListaHistorialAtenciones(
                        pedidos = uiState.historialPedidos
                    )
                    2 -> ListaRecordatorios(
                        recordatorios = uiState.recordatorios,
                        onNotificar = onNotificarRecordatorio
                    )
                    3 -> ListaPromociones(
                        promociones = uiState.promociones,
                        onNotificar = onNotificarPromocion
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorClienteHeader(
    clientes: List<Cliente>,
    seleccionado: Cliente?,
    onSeleccionar: (Cliente) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Modo Vista Cliente / Tutor",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Bold
            )
            ExposedDropdownMenuBox(
                expanded = expandido,
                onExpandedChange = { expandido = it }
            ) {
                OutlinedTextField(
                    value = seleccionado?.let { "${it.nombreDueno} (${it.telefono})" } ?: "Seleccionar Tutor...",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tutor Autenticado") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandido,
                    onDismissRequest = { expandido = false }
                ) {
                    clientes.forEach { c ->
                        DropdownMenuItem(
                            text = { Text("${c.nombreDueno} (${c.telefono})") },
                            onClick = {
                                onSeleccionar(c)
                                expandido = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ListaAtencionesActivas(
    pedidos: List<Pedido>,
    onVerSeguimiento: (Pedido) -> Unit,
    onNotificarCita: (Pedido) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (pedidos.isEmpty()) {
            item { EstadoVacio("No tienes atenciones médicas ni citas en curso actualmente.") }
        }
        items(pedidos, key = { it.id }) { pedido ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Atención #${pedido.id}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        ChipEstado(pedido.estado)
                    }
                    Text("Mascota: ${pedido.mascota.nombre} (${pedido.mascota.especie})", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    Text("Motivo: ${pedido.motivoConsulta}")
                    pedido.fechaHoraCita?.let {
                        Text("Cita: ${ValidacionesUtils.formatearFechaHora(it)}", fontWeight = FontWeight.SemiBold)
                    }
                    pedido.veterinarioAsignado?.let { vet ->
                        Text("Médico asignado: ${vet.nombre}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    }
                    Text("Total: ${ValidacionesUtils.formatearClp(pedido.calcularTotal())}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                        Button(onClick = { onVerSeguimiento(pedido) }, modifier = Modifier.weight(1f)) {
                            Text("Ver Estado Vivo")
                        }
                        OutlinedButton(onClick = { onNotificarCita(pedido) }) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Aviso Cita")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ListaHistorialAtenciones(pedidos: List<Pedido>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (pedidos.isEmpty()) {
            item { EstadoVacio("Aún no registras atenciones pasadas en el historial.") }
        }
        items(pedidos, key = { it.id }) { pedido ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Atención #${pedido.id}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        ChipEstado(pedido.estado)
                    }
                    Text("Mascota: ${pedido.mascota.nombre} (${pedido.mascota.especie})")
                    Text("Motivo: ${pedido.motivoConsulta}")
                    if (pedido.diagnosticoTratamiento.isNotBlank()) {
                        Text("Diagnóstico/Tratamiento: ${pedido.diagnosticoTratamiento}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("Total pagado: ${ValidacionesUtils.formatearClp(pedido.calcularTotal())}", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun ListaRecordatorios(
    recordatorios: List<RecordatorioControl>,
    onNotificar: (RecordatorioControl) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (recordatorios.isEmpty()) {
            item { EstadoVacio("No tienes recordatorios de controles o vacunas pendientes.") }
        }
        items(recordatorios, key = { it.id }) { rec ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EventNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(rec.tipoControl, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text("Paciente: ${rec.nombreMascota}", fontWeight = FontWeight.SemiBold)
                    Text("Fecha sugerida: ${rec.fechaSugerida}", color = MaterialTheme.colorScheme.primary)
                    Text(rec.mensaje, style = MaterialTheme.typography.bodyMedium)

                    OutlinedButton(
                        onClick = { onNotificar(rec) },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Simular Alerta Automática")
                    }
                }
            }
        }
    }
}

@Composable
private fun ListaPromociones(
    promociones: List<Promocion>,
    onNotificar: (Promocion) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (promociones.isEmpty()) {
            item { EstadoVacio("No hay promociones disponibles en este momento.") }
        }
        items(promociones, key = { it.id }) { promo ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                        Spacer(Modifier.width(8.dp))
                        Text(promo.titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(promo.descripcion, style = MaterialTheme.typography.bodyMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Código: ${promo.codigoPromocional}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(promo.descuento, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { onNotificar(promo) },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Recibir Notificación Promocional")
                    }
                }
            }
        }
    }
}

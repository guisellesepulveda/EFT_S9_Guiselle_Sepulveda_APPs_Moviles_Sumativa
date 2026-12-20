package com.example.veterinariaapp.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.veterinariaapp.data.model.Cliente
import com.example.veterinariaapp.data.model.Mascota

enum class CriterioOrdenClientes(val etiqueta: String) {
    NOMBRE_AZ("Nombre (A-Z)"),
    NOMBRE_ZA("Nombre (Z-A)"),
    RECIENTES("Más recientes (ID ⬇)")
}

/**
 * Gestión de Clientes (Tutores) y Mascotas (Pacientes).
 * Incluye visualización de datos completos, CRUD interactivo y búsqueda/ordenamiento.
 */
@Composable
fun PantallaClientes(
    clientes: List<Cliente>,
    mascotas: List<Mascota>,
    cargando: Boolean,
    onAgregarCliente: (nombre: String, telefono: String, direccion: String) -> Unit = { _, _, _ -> },
    onEditarCliente: (id: Int, nombre: String, telefono: String, direccion: String) -> Unit = { _, _, _, _ -> },
    onEliminarCliente: (id: Int) -> Unit = {},
    onAgregarMascota: (nombre: String, especie: String, antecedentes: String, clienteId: Int) -> Unit = { _, _, _, _ -> },
    onEditarMascota: (id: Int, nombre: String, especie: String, antecedentes: String) -> Unit = { _, _, _, _ -> },
    onEliminarMascota: (id: Int) -> Unit = {},
    onVolver: () -> Unit
) {
    var textoBusqueda by remember { mutableStateOf("") }
    var criterioOrden by remember { mutableStateOf(CriterioOrdenClientes.NOMBRE_AZ) }
    var mostrarMenuOrden by remember { mutableStateOf(false) }

    var mostrarDialogoCliente by remember { mutableStateOf(false) }
    var clienteEditar by remember { mutableStateOf<Cliente?>(null) }
    var clienteEliminar by remember { mutableStateOf<Cliente?>(null) }

    var clienteMascotaNueva by remember { mutableStateOf<Cliente?>(null) }
    var mascotaEditar by remember { mutableStateOf<Mascota?>(null) }
    var mascotaEliminar by remember { mutableStateOf<Mascota?>(null) }

    val clientesFiltrados = remember(clientes, textoBusqueda, criterioOrden) {
        clientes
            .filter { c ->
                textoBusqueda.isBlank() ||
                    c.nombreDueno.contains(textoBusqueda, ignoreCase = true) ||
                    c.telefono.contains(textoBusqueda, ignoreCase = true) ||
                    c.direccion.contains(textoBusqueda, ignoreCase = true)
            }
            .let { lista ->
                when (criterioOrden) {
                    CriterioOrdenClientes.NOMBRE_AZ -> lista.sortedBy { it.nombreDueno.lowercase() }
                    CriterioOrdenClientes.NOMBRE_ZA -> lista.sortedByDescending { it.nombreDueno.lowercase() }
                    CriterioOrdenClientes.RECIENTES -> lista.sortedByDescending { it.id }
                }
            }
    }

    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = "Clientes y Mascotas",
                subtitulo = "${clientesFiltrados.size} de ${clientes.size} clientes registrados",
                onVolver = onVolver,
                mostrarProgreso = cargando
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    clienteEditar = null
                    mostrarDialogoCliente = true
                },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nuevo tutor") }
            )
        }
    ) { innerPadding ->
        ContenidoCentrado(modifier = Modifier.padding(innerPadding)) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Barra de Búsqueda y Ordenamiento de Clientes
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = textoBusqueda,
                            onValueChange = { textoBusqueda = it },
                            label = { Text("Buscar cliente por nombre, teléfono o dirección...") },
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
                            Text("Ordenar clientes por:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Box {
                                OutlinedButton(onClick = { mostrarMenuOrden = true }) {
                                    Icon(Icons.Default.FilterList, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text(criterioOrden.etiqueta)
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                }
                                DropdownMenu(expanded = mostrarMenuOrden, onDismissRequest = { mostrarMenuOrden = false }) {
                                    CriterioOrdenClientes.entries.forEach { op ->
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
                    }
                }

                if (clientesFiltrados.isEmpty() && !cargando) {
                    item(key = "sin_resultados") {
                        Box(animacionItem()) {
                            EstadoVacio("No se encontraron clientes con el filtro ingresado.")
                        }
                    }
                }

                // Al buscar, agregar o eliminar, las tarjetas entran y salen con fade.
                items(clientesFiltrados, key = { it.id }) { cliente ->
                    Box(animacionItem()) {
                        TarjetaCliente(
                            cliente = cliente,
                            mascotas = mascotas.filter { it.clienteId == cliente.id },
                            onEditar = {
                                clienteEditar = cliente
                                mostrarDialogoCliente = true
                            },
                            onEliminar = { clienteEliminar = cliente },
                            onAgregarMascota = { clienteMascotaNueva = cliente },
                            onEditarMascota = { mascotaEditar = it },
                            onEliminarMascota = { mascotaEliminar = it }
                        )
                    }
                }
            }
        }
    }

    // Diálogo de Cliente (Nuevo / Editar)
    if (mostrarDialogoCliente) {
        DialogoCliente(
            clienteExistente = clienteEditar,
            onGuardar = { nombre, fono, dir ->
                if (clienteEditar == null) {
                    onAgregarCliente(nombre, fono, dir)
                } else {
                    onEditarCliente(clienteEditar!!.id, nombre, fono, dir)
                }
                mostrarDialogoCliente = false
                clienteEditar = null
            },
            onCerrar = {
                mostrarDialogoCliente = false
                clienteEditar = null
            }
        )
    }

    // Confirmación de eliminación de Cliente
    clienteEliminar?.let { cliente ->
        AlertDialog(
            onDismissRequest = { clienteEliminar = null },
            title = { Text("Eliminar Cliente Tutor") },
            text = { Text("¿Deseas eliminar a ${cliente.nombreDueno} y todas sus mascotas registradas?") },
            confirmButton = {
                Button(
                    onClick = {
                        onEliminarCliente(cliente.id)
                        clienteEliminar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { clienteEliminar = null }) { Text("Cancelar") }
            }
        )
    }

    // Diálogo de Mascota (Nueva / Editar)
    if (clienteMascotaNueva != null || mascotaEditar != null) {
        DialogoMascota(
            mascotaExistente = mascotaEditar,
            clienteDueno = clienteMascotaNueva ?: clientes.firstOrNull { it.id == mascotaEditar?.clienteId },
            onGuardar = { nombre, especie, antecedentes ->
                if (mascotaEditar != null) {
                    onEditarMascota(mascotaEditar!!.id, nombre, especie, antecedentes)
                } else if (clienteMascotaNueva != null) {
                    onAgregarMascota(nombre, especie, antecedentes, clienteMascotaNueva!!.id)
                }
                clienteMascotaNueva = null
                mascotaEditar = null
            },
            onCerrar = {
                clienteMascotaNueva = null
                mascotaEditar = null
            }
        )
    }

    // Confirmación de eliminación de Mascota
    mascotaEliminar?.let { mascota ->
        AlertDialog(
            onDismissRequest = { mascotaEliminar = null },
            title = { Text("Eliminar Paciente Mascota") },
            text = { Text("¿Deseas eliminar el registro de ${mascota.nombre} (${mascota.especie})?") },
            confirmButton = {
                Button(
                    onClick = {
                        onEliminarMascota(mascota.id)
                        mascotaEliminar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { mascotaEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun TarjetaCliente(
    cliente: Cliente,
    mascotas: List<Mascota>,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
    onAgregarMascota: () -> Unit,
    onEditarMascota: (Mascota) -> Unit,
    onEliminarMascota: (Mascota) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(cliente.nombreDueno, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Teléfono: ${cliente.telefono}", style = MaterialTheme.typography.bodyMedium)
                    Text("Dirección: ${cliente.direccion}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onEditar) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar cliente")
                }
                IconButton(onClick = onEliminar) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar cliente", tint = MaterialTheme.colorScheme.error)
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Mascotas asociadas (${mascotas.size}):", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                TextButton(onClick = onAgregarMascota) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Mascota")
                }
            }

            if (mascotas.isEmpty()) {
                Text("Sin mascotas registradas", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                mascotas.forEach { m ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Pets, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${m.nombre} · ${m.especie}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text("Antecedentes: ${m.antecedentesRelevantes}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onEditarMascota(m) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar mascota")
                        }
                        IconButton(onClick = { onEliminarMascota(m) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar mascota", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DialogoCliente(
    clienteExistente: Cliente?,
    onGuardar: (nombre: String, telefono: String, direccion: String) -> Unit,
    onCerrar: () -> Unit
) {
    var nombre by remember { mutableStateOf(clienteExistente?.nombreDueno ?: "") }
    var telefono by remember { mutableStateOf(clienteExistente?.telefono ?: "") }
    var direccion by remember { mutableStateOf(clienteExistente?.direccion ?: "") }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(if (clienteExistente == null) "Nuevo Cliente Tutor" else "Editar Cliente Tutor") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre del dueño") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = telefono,
                    onValueChange = { telefono = it },
                    label = { Text("Teléfono") },
                    placeholder = { Text("Ej. +56912345678") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = direccion,
                    onValueChange = { direccion = it },
                    label = { Text("Dirección") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onGuardar(nombre, telefono, direccion) },
                enabled = nombre.isNotBlank() && telefono.isNotBlank()
            ) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onCerrar) { Text("Cancelar") }
        }
    )
}

@Composable
private fun DialogoMascota(
    mascotaExistente: Mascota?,
    clienteDueno: Cliente?,
    onGuardar: (nombre: String, especie: String, antecedentes: String) -> Unit,
    onCerrar: () -> Unit
) {
    var nombre by remember { mutableStateOf(mascotaExistente?.nombre ?: "") }
    var especie by remember { mutableStateOf(mascotaExistente?.especie ?: "") }
    var antecedentes by remember { mutableStateOf(mascotaExistente?.antecedentesRelevantes ?: "") }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(if (mascotaExistente == null) "Nueva Mascota (${clienteDueno?.nombreDueno ?: ""})" else "Editar Mascota") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre de la mascota") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = especie,
                    onValueChange = { especie = it },
                    label = { Text("Especie / Raza") },
                    placeholder = { Text("Ej. Perro - Golden Retriever") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = antecedentes,
                    onValueChange = { antecedentes = it },
                    label = { Text("Antecedentes clínicos / Preferencias") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onGuardar(nombre, especie, antecedentes) },
                enabled = nombre.isNotBlank() && especie.isNotBlank()
            ) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onCerrar) { Text("Cancelar") }
        }
    )
}

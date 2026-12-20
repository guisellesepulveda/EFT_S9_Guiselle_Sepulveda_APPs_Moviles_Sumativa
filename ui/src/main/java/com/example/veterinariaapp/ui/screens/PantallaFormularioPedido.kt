package com.example.veterinariaapp.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.veterinariaapp.data.model.Producto
import com.example.veterinariaapp.data.model.Usuario
import com.example.veterinariaapp.ui.viewmodel.CampoFormulario
import com.example.veterinariaapp.ui.viewmodel.FormularioPedidoUi
import com.example.veterinariaapp.ui.viewmodel.HorarioCita
import com.example.veterinariaapp.utils.ValidacionesUtils

/**
 * Formulario de registro de atención o consulta médica con asignación de médico y datos completos de cliente/mascota.
 */
@Composable
fun PantallaFormularioPedido(
    formulario: FormularioPedidoUi,
    catalogo: List<Producto>,
    veterinarios: List<Usuario> = emptyList(),
    registrando: Boolean,
    errorGeneral: String?,
    onNombreDuenoChange: (String) -> Unit,
    onTelefonoChange: (String) -> Unit,
    onDireccionChange: (String) -> Unit = {},
    onNombreMascotaChange: (String) -> Unit,
    onEspecieChange: (String) -> Unit,
    onAntecedentesChange: (String) -> Unit = {},
    onMotivoChange: (String) -> Unit,
    onServicioChange: (Producto) -> Unit,
    onDiagnosticoChange: (String) -> Unit = {},
    onIndicacionesChange: (String) -> Unit = {},
    onVeterinarioChange: (Usuario) -> Unit = {},
    onHorarioCitaChange: (HorarioCita) -> Unit = {},
    onConfirmar: () -> Unit,
    onVolver: () -> Unit
) {
    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = "Nueva atención / consulta",
                subtitulo = "Tutor, paciente y asignación médica",
                onVolver = onVolver,
                mostrarProgreso = registrando
            )
        }
    ) { innerPadding ->
        ContenidoCentrado(modifier = Modifier.padding(innerPadding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TituloSeccion("Asignación de Médico Veterinario")
                SelectorVeterinario(
                    veterinarios = veterinarios,
                    seleccionado = formulario.veterinarioAsignado,
                    onSeleccionar = onVeterinarioChange
                )

                TituloSeccion("Servicio o producto solicitado")
                SelectorServicio(
                    catalogo = catalogo,
                    seleccionado = formulario.servicio,
                    error = formulario.errorVisible(CampoFormulario.SERVICIO),
                    onSeleccionar = onServicioChange
                )

                TituloSeccion("Horario de la cita")
                SelectorHorario(seleccionado = formulario.horarioCita, onSeleccionar = onHorarioCitaChange)

                TituloSeccion("Datos del cliente / tutor")
                CampoValidado(
                    valor = formulario.nombreDueno,
                    onChange = onNombreDuenoChange,
                    etiqueta = "Nombre del dueño (Tutor)",
                    error = formulario.errorVisible(CampoFormulario.DUENO),
                    tag = "campo_dueno",
                    capitalizacion = KeyboardCapitalization.Words
                )
                CampoValidado(
                    valor = formulario.telefono,
                    onChange = onTelefonoChange,
                    etiqueta = "Teléfono de contacto",
                    ayuda = "Ej. +56912345678",
                    error = formulario.errorVisible(CampoFormulario.TELEFONO),
                    tag = "campo_telefono",
                    tipoTeclado = KeyboardType.Phone
                )
                CampoValidado(
                    valor = formulario.direccion,
                    onChange = onDireccionChange,
                    etiqueta = "Dirección de domicilio",
                    error = formulario.errorVisible(CampoFormulario.DIRECCION),
                    tag = "campo_direccion",
                    capitalizacion = KeyboardCapitalization.Words
                )

                TituloSeccion("Mascota (Paciente)")
                CampoValidado(
                    valor = formulario.nombreMascota,
                    onChange = onNombreMascotaChange,
                    etiqueta = "Nombre de la mascota",
                    error = formulario.errorVisible(CampoFormulario.MASCOTA),
                    tag = "campo_mascota",
                    capitalizacion = KeyboardCapitalization.Words
                )
                CampoValidado(
                    valor = formulario.especie,
                    onChange = onEspecieChange,
                    etiqueta = "Especie / Raza",
                    ayuda = "Ej. Perro - Golden Retriever, Gato - Siames",
                    error = formulario.errorVisible(CampoFormulario.ESPECIE),
                    tag = "campo_especie",
                    capitalizacion = KeyboardCapitalization.Words
                )
                CampoValidado(
                    valor = formulario.antecedentesRelevantes,
                    onChange = onAntecedentesChange,
                    etiqueta = "Antecedentes clínicos / Preferencias",
                    ayuda = "Ej. Alergias a medicamentos, cirugías previas",
                    error = formulario.errorVisible(CampoFormulario.ANTECEDENTES),
                    tag = "campo_antecedentes",
                    unaLinea = false
                )
                CampoValidado(
                    valor = formulario.motivo,
                    onChange = onMotivoChange,
                    etiqueta = "Motivo de consulta",
                    error = formulario.errorVisible(CampoFormulario.MOTIVO),
                    tag = "campo_motivo",
                    unaLinea = false
                )

                TituloSeccion("Detalles de atención médica")
                CampoValidado(
                    valor = formulario.diagnosticoTratamiento,
                    onChange = onDiagnosticoChange,
                    etiqueta = "Diagnóstico / Tratamiento",
                    ayuda = "Ej. Chequeo preventivo, administración de vacuna",
                    error = formulario.errorVisible(CampoFormulario.DIAGNOSTICO),
                    tag = "campo_diagnostico",
                    unaLinea = false
                )
                CampoValidado(
                    valor = formulario.indicacionesCuidado,
                    onChange = onIndicacionesChange,
                    etiqueta = "Preferencias / Indicaciones de cuidado",
                    ayuda = "Ej. Reposo por 48h, hidratación adecuada",
                    error = formulario.errorVisible(CampoFormulario.INDICACIONES),
                    tag = "campo_indicaciones",
                    unaLinea = false,
                    imeAction = ImeAction.Done
                )

                MensajeAnimado(errorGeneral) { AlertaErrorGlobal(it) }

                Button(
                    onClick = onConfirmar,
                    enabled = formulario.esValido && !registrando,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("boton_confirmar")
                ) {
                    Text(if (registrando) "Registrando..." else "Confirmar atención médica")
                }
                AparicionGradual(visible = !formulario.esValido) {
                    Text(
                        text = "Completa todos los campos obligatorios para agendar la atención.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun CampoValidado(
    valor: String,
    onChange: (String) -> Unit,
    etiqueta: String,
    error: String?,
    tag: String,
    ayuda: String? = null,
    tipoTeclado: KeyboardType = KeyboardType.Text,
    capitalizacion: KeyboardCapitalization = KeyboardCapitalization.Sentences,
    unaLinea: Boolean = true,
    imeAction: ImeAction = ImeAction.Next
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onChange,
        label = { Text(etiqueta) },
        isError = error != null,
        supportingText = {
            // El mensaje de error entra y sale con un fundido en vez de cambiar de golpe.
            Crossfade(targetState = error, animationSpec = Animaciones.fundido(), label = "error_$tag") { mensaje ->
                when {
                    mensaje != null -> Text(mensaje, modifier = Modifier.testTag("${tag}_error"))
                    ayuda != null -> Text(ayuda)
                }
            }
        },
        singleLine = unaLinea,
        minLines = if (unaLinea) 1 else 2,
        keyboardOptions = KeyboardOptions(
            keyboardType = tipoTeclado,
            capitalization = capitalizacion,
            imeAction = imeAction
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
    )
}

/** Horario de la cita. Si es dentro de la próxima hora, el cliente recibe el aviso de cita próxima. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SelectorHorario(seleccionado: HorarioCita, onSeleccionar: (HorarioCita) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        HorarioCita.entries.forEach { horario ->
            FilterChip(
                selected = horario == seleccionado,
                onClick = { onSeleccionar(horario) },
                label = { Text(horario.etiqueta) },
                modifier = Modifier.testTag("horario_${horario.name}")
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorVeterinario(
    veterinarios: List<Usuario>,
    seleccionado: Usuario?,
    onSeleccionar: (Usuario) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expandido,
        onExpandedChange = { expandido = it }
    ) {
        OutlinedTextField(
            value = seleccionado?.let { "${it.nombre} (${it.cargo})" } ?: "Seleccionar Médico Veterinario...",
            onValueChange = {},
            readOnly = true,
            label = { Text("Médico Veterinario Asignado") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            veterinarios.forEach { vet ->
                DropdownMenuItem(
                    text = { Text("${vet.nombre} · ${vet.cargo}") },
                    onClick = {
                        onSeleccionar(vet)
                        expandido = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorServicio(
    catalogo: List<Producto>,
    seleccionado: Producto?,
    error: String?,
    onSeleccionar: (Producto) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expandido,
        onExpandedChange = { expandido = it }
    ) {
        OutlinedTextField(
            value = seleccionado?.let { "${it.nombre} · ${ValidacionesUtils.formatearClp(it.precio)}" } ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text("Servicio / producto") },
            isError = error != null,
            supportingText = error?.let { { Text(it) } },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            catalogo.forEach { producto ->
                DropdownMenuItem(
                    text = {
                        Text("${producto.nombre} (${producto.categoria}) · ${ValidacionesUtils.formatearClp(producto.precio)}")
                    },
                    onClick = {
                        onSeleccionar(producto)
                        expandido = false
                    }
                )
            }
        }
    }
}

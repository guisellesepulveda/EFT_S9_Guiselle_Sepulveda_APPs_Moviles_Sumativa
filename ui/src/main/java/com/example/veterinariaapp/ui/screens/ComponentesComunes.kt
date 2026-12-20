package com.example.veterinariaapp.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.veterinariaapp.data.model.EstadoAtencion

/** Ancho máximo del contenido: en tablets y horizontal el contenido queda centrado y legible. */
val AnchoMaximoContenido = 840.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSuperior(
    titulo: String,
    subtitulo: String? = null,
    onVolver: (() -> Unit)? = null,
    onAbrirMenu: (() -> Unit)? = null,
    mostrarProgreso: Boolean = false,
    acciones: @Composable RowScope.() -> Unit = {}
) {
    Column {
        TopAppBar(
            title = {
                Column {
                    Text(titulo, fontWeight = FontWeight.Bold)
                    subtitulo?.let {
                        Text(it, style = MaterialTheme.typography.labelMedium)
                    }
                }
            },
            navigationIcon = {
                if (onVolver != null) {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                } else if (onAbrirMenu != null) {
                    IconButton(onClick = onAbrirMenu) {
                        Icon(Icons.Default.Menu, contentDescription = "Abrir menú")
                    }
                }
            },
            actions = acciones,
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        )
        if (mostrarProgreso) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
    }
}

/** Centra el contenido y limita su ancho para pantallas grandes. */
@Composable
fun ContenidoCentrado(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Box(
            modifier = Modifier
                .widthIn(max = AnchoMaximoContenido)
                .fillMaxSize(),
            content = content
        )
    }
}

@Composable
fun BannerEstadoRed(wifiConectado: Boolean, mensajeRed: String) {
    // Al conectarse o desconectarse del Wi-Fi, el aviso cambia con un fundido.
    Crossfade(
        targetState = wifiConectado to mensajeRed,
        animationSpec = Animaciones.fundido(),
        label = "banner_red"
    ) { (conectado, mensaje) ->
        ContenidoBannerRed(conectado, mensaje)
    }
}

@Composable
private fun ContenidoBannerRed(wifiConectado: Boolean, mensajeRed: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (wifiConectado) {
                MaterialTheme.colorScheme.tertiaryContainer
            } else {
                MaterialTheme.colorScheme.errorContainer
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (wifiConectado) Icons.Default.Wifi else Icons.Default.CloudOff,
                contentDescription = "Estado de red"
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = mensajeRed,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun AlertaErrorGlobal(error: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Text(
            text = error,
            color = MaterialTheme.colorScheme.onErrorContainer,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(12.dp)
        )
    }
}

@Composable
fun TituloSeccion(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun TarjetaResumen(
    titulo: String,
    valor: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = titulo, style = MaterialTheme.typography.labelSmall)
            Text(
                text = valor,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/** Chip de estado con un color de rol M3 distinto para cada estado. */
@Composable
fun ChipEstado(estado: EstadoAtencion) {
    val esquema = MaterialTheme.colorScheme
    val (fondo, texto) = when (estado) {
        EstadoAtencion.PENDIENTE -> esquema.secondaryContainer to esquema.onSecondaryContainer
        EstadoAtencion.EN_PROCESO -> esquema.primaryContainer to esquema.onPrimaryContainer
        EstadoAtencion.COMPLETADA -> esquema.tertiaryContainer to esquema.onTertiaryContainer
        EstadoAtencion.CANCELADA -> esquema.errorContainer to esquema.onErrorContainer
    }
    AssistChip(
        onClick = {},
        label = { Text(estado.etiqueta) },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = fondo,
            labelColor = texto
        ),
        border = null
    )
}

/** Fila de botones que se reparte el ancho en partes iguales. */
@Composable
fun FilaBotones(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

@Composable
fun EstadoVacio(mensaje: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

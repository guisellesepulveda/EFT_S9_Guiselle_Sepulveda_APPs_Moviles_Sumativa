package com.example.veterinariaapp.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.veterinariaapp.data.model.ResumenVeterinaria
import com.example.veterinariaapp.data.model.Usuario
import kotlinx.coroutines.launch

/**
 * Pantalla principal: logotipo, resumen, datos de personal autorizado,
 * menú hamburguesa y tarjetas de atajo rápido.
 */
@Composable
fun PantallaPrincipal(
    @DrawableRes logoResId: Int,
    resumen: ResumenVeterinaria,
    cargando: Boolean,
    wifiConectado: Boolean,
    mensajeRed: String,
    usuarioActual: Usuario? = null,
    onNuevoPedido: () -> Unit,
    onVerPedidos: () -> Unit,
    onVerClientes: () -> Unit,
    onVerSeguimiento: () -> Unit,
    onVerPortalCliente: () -> Unit = {},
    onCerrarSesion: () -> Unit = {}
) {
    val estadoMenu = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // Cierra el menú y luego navega.
    val navegar: (() -> Unit) -> () -> Unit = { accion ->
        {
            scope.launch { estadoMenu.close() }
            accion()
        }
    }

    // Menú hamburguesa: alternativa desplegable al menú completo.
    ModalNavigationDrawer(
        drawerState = estadoMenu,
        drawerContent = {
            ModalDrawerSheet {
                Column(modifier = Modifier.padding(horizontal = 28.dp, vertical = 20.dp)) {
                    Text(
                        text = "VeterinariaApp",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    usuarioActual?.let {
                        Text(
                            text = "${it.nombre} · ${it.cargo}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))
                OpcionMenu("Registrar atención", Icons.Default.AddCircle, "menu_registrar", navegar(onNuevoPedido))
                OpcionMenu("Atenciones y Pedidos", Icons.AutoMirrored.Filled.ReceiptLong, "menu_pedidos", navegar(onVerPedidos))
                OpcionMenu("Clientes", Icons.Default.People, "menu_clientes", navegar(onVerClientes))
                OpcionMenu("Portal Cliente y Promociones", Icons.Default.CardGiftcard, "menu_portal", navegar(onVerPortalCliente))
                OpcionMenu("Seguimiento y Resumen", Icons.Default.DeliveryDining, "menu_seguimiento", navegar(onVerSeguimiento))
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                OpcionMenu("Cerrar sesión", Icons.AutoMirrored.Filled.ExitToApp, "menu_cerrar_sesion", navegar(onCerrarSesion))
            }
        }
    ) {
        Scaffold(
            topBar = {
                BarraSuperior(
                    titulo = "VeterinariaApp",
                    subtitulo = usuarioActual?.let { "Sesión: ${it.nombre}" } ?: "Gestión de atenciones y pedidos",
                    onAbrirMenu = { scope.launch { estadoMenu.open() } },
                    mostrarProgreso = cargando
                )
            }
        ) { innerPadding ->
            ContenidoCentrado(modifier = Modifier.padding(innerPadding)) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val esAncha = maxWidth >= 600.dp
                    val scroll = rememberScrollState()

                    val cabecera: @Composable () -> Unit = {
                        CabeceraLogo(logoResId = logoResId, resumen = resumen, usuarioActual = usuarioActual)
                    }
                    val acciones: @Composable () -> Unit = {
                        SeccionAtajosRapidos(
                            onNuevoPedido = onNuevoPedido,
                            onVerPedidos = onVerPedidos,
                            onVerClientes = onVerClientes,
                            onVerSeguimiento = onVerSeguimiento,
                            onVerPortalCliente = onVerPortalCliente
                        )
                    }

                    if (esAncha) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("layout_expandido")
                                .verticalScroll(scroll)
                                .padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            BannerEstadoRed(wifiConectado = wifiConectado, mensajeRed = mensajeRed)
                            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                                Column(modifier = Modifier.weight(1f)) { cabecera() }
                                Column(modifier = Modifier.weight(1f)) { acciones() }
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("layout_compacto")
                                .verticalScroll(scroll)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            BannerEstadoRed(wifiConectado = wifiConectado, mensajeRed = mensajeRed)
                            cabecera()
                            acciones()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OpcionMenu(texto: String, icono: ImageVector, tag: String, onClick: () -> Unit) {
    NavigationDrawerItem(
        label = { Text(texto) },
        icon = { Icon(icono, contentDescription = null) },
        selected = false,
        onClick = onClick,
        modifier = Modifier
            .padding(NavigationDrawerItemDefaults.ItemPadding)
            .testTag(tag)
    )
}

@Composable
private fun CabeceraLogo(@DrawableRes logoResId: Int, resumen: ResumenVeterinaria, usuarioActual: Usuario?) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = logoResId),
                    contentDescription = "Logotipo de la clínica veterinaria",
                    modifier = Modifier
                        .size(112.dp)
                        .testTag("logo")
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Clínica Veterinaria Integral",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                usuarioActual?.let {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Personal Autorizado: ${it.nombre} (${it.cargo})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Gestión integral de consultas, diagnóstico, tratamiento, atenciones médicas y portal de clientes con notificaciones automáticas y promociones.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TarjetaResumen("CLIENTES", "${resumen.totalClientes}", Modifier.weight(1f))
            TarjetaResumen("ATENCIONES", "${resumen.totalPedidos}", Modifier.weight(1f))
        }
        TarjetaResumen("ÚLTIMO CLIENTE", resumen.ultimoCliente, Modifier.fillMaxWidth())
    }
}

@Composable
private fun SeccionAtajosRapidos(
    onNuevoPedido: () -> Unit,
    onVerPedidos: () -> Unit,
    onVerClientes: () -> Unit,
    onVerSeguimiento: () -> Unit,
    onVerPortalCliente: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Bolt,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "Atajos Rápidos",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Card(
            onClick = onNuevoPedido,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("boton_registrar"),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.AddCircle,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Registrar atención médica",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Nueva consulta, vacuna, diagnóstico o tratamiento",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            CardAtajoSecundario(
                titulo = "Atenciones",
                subtitulo = "Historial y estados",
                icono = Icons.AutoMirrored.Filled.ReceiptLong,
                tag = "boton_pedidos",
                onClick = onVerPedidos,
                modifier = Modifier.weight(1f)
            )
            CardAtajoSecundario(
                titulo = "Clientes",
                subtitulo = "Directorio y mascotas",
                icono = Icons.Default.People,
                tag = "boton_clientes",
                onClick = onVerClientes,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            CardAtajoSecundario(
                titulo = "Portal Cliente",
                subtitulo = "Historial y Promos",
                icono = Icons.Default.CardGiftcard,
                tag = "boton_portal",
                onClick = onVerPortalCliente,
                modifier = Modifier.weight(1f)
            )
            CardAtajoSecundario(
                titulo = "Seguimiento",
                subtitulo = "Monitoreo en vivo",
                icono = Icons.Default.DeliveryDining,
                tag = "boton_seguimiento",
                onClick = onVerSeguimiento,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun CardAtajoSecundario(
    titulo: String,
    subtitulo: String,
    icono: ImageVector,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.testTag(tag),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(24.dp)
            )
            Column {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = subtitulo,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                )
            }
        }
    }
}

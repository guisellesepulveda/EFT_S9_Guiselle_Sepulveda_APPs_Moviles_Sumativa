package com.example.veterinariaapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.veterinariaapp.data.model.EstadoAtencion
import com.example.veterinariaapp.ui.screens.PantallaListadoPedidos
import com.example.veterinariaapp.ui.theme.VeterinariaAppTheme
import com.example.veterinariaapp.ui.viewmodel.MainViewModel
import com.example.veterinariaapp.ui.viewmodel.VeterinariaViewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Gestión de atenciones y pedidos: listado con acciones para actualizar, cancelar,
 * eliminar (CRUD completo) y compartir.
 */
class PedidosActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels { VeterinariaViewModelFactory() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        observarPedidos(this) { mainViewModel.refrescarDatos() }

        setContent {
            VeterinariaAppTheme {
                val pedidos by mainViewModel.pedidos.observeAsState(emptyList())
                val cargando by mainViewModel.cargando.observeAsState(false)
                val error by mainViewModel.errorMensaje.observeAsState(null)
                val red by MonitorRed.estado.collectAsStateWithLifecycle()

                PantallaListadoPedidos(
                    pedidos = pedidos.sortedByDescending { it.id },
                    cargando = cargando,
                    error = error,
                    wifiConectado = red.wifiConectado,
                    mensajeRed = red.mensaje,
                    onActualizar = { NotificacionAtencionService.avanzarReparto(this, it.id) },
                    onCancelar = { pedido ->
                        mainViewModel.cancelarPedido(pedido.id)
                        contentResolver.notifyChange(VeterinariaContentProvider.CONTENT_URI, null)
                        Toast.makeText(this, "Atención #${pedido.id} cancelada", Toast.LENGTH_SHORT).show()
                    },
                    onEliminar = { pedido ->
                        mainViewModel.eliminarPedido(pedido.id)
                        contentResolver.notifyChange(VeterinariaContentProvider.CONTENT_URI, null)
                        Toast.makeText(this, "Atención #${pedido.id} eliminada", Toast.LENGTH_SHORT).show()
                    },
                    onCompartir = { compartirPedido(it) },
                    onSeguimiento = { abrirSeguimiento(it.id) },
                    onNuevoPedido = { abrirFormularioPedido() },
                    onExportar = { exportarPedidos() },
                    onVolver = { finish() }
                )
            }
        }
    }

    /** Lee los registros mediante el Content Provider y los comparte como CSV (intent implícito). */
    private fun exportarPedidos() {
        lifecycleScope.launch {
            val csv = withContext(Dispatchers.IO) {
                contentResolver.query(
                    VeterinariaContentProvider.CONTENT_URI,
                    VeterinariaContentProvider.COLUMNAS_DEFECTO,
                    null, null, null
                )?.use { cursor ->
                    buildString {
                        appendLine(VeterinariaContentProvider.COLUMNAS_DEFECTO.joinToString(","))
                        while (cursor.moveToNext()) {
                            val fila = (0 until cursor.columnCount).map { i ->
                                val valor = cursor.getString(i).orEmpty()
                                if (i == cursor.getColumnIndex(VeterinariaContentProvider.COL_ESTADO)) {
                                    EstadoAtencion.valueOf(valor).etiqueta
                                } else {
                                    valor
                                }.let { "\"" + it.replace("\"", "\"\"") + "\"" }
                            }
                            appendLine(fila.joinToString(","))
                        }
                    }
                }
            }
            if (csv == null) {
                Toast.makeText(this@PedidosActivity, "No se pudieron leer los registros", Toast.LENGTH_SHORT).show()
            } else {
                compartirTexto("Exportación de atenciones - VeterinariaApp", csv, "Exportar registros")
            }
        }
    }
}

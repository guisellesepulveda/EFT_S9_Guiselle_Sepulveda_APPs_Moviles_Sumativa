package com.example.veterinariaapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import com.example.veterinariaapp.ui.screens.PantallaPortalCliente
import com.example.veterinariaapp.ui.theme.VeterinariaAppTheme
import com.example.veterinariaapp.utils.ValidacionesUtils
import com.example.veterinariaapp.ui.viewmodel.PortalClienteUiState
import com.example.veterinariaapp.ui.viewmodel.PortalClienteViewModel
import com.example.veterinariaapp.ui.viewmodel.VeterinariaViewModelFactory

/** Activity del Portal del Cliente: consultas de atenciones, historial, recordatorios y promociones. */
class PortalClienteActivity : ComponentActivity() {

    private val viewModel: PortalClienteViewModel by viewModels { VeterinariaViewModelFactory() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            VeterinariaAppTheme {
                val uiState by viewModel.uiState.observeAsState(PortalClienteUiState())

                PantallaPortalCliente(
                    uiState = uiState,
                    onSeleccionarCliente = viewModel::seleccionarCliente,
                    onNotificarCitaProxima = { pedido ->
                        Notificaciones.notificarCitaProxima(
                            context = this,
                            pedidoId = pedido.id,
                            nombreMascota = pedido.mascota.nombre,
                            fechaHora = pedido.fechaHoraCita
                                ?.let { ValidacionesUtils.formatearFechaHora(it) }
                                ?: "horario por confirmar"
                        )
                        Toast.makeText(this, "Notificación de cita próxima enviada", Toast.LENGTH_SHORT).show()
                    },
                    onNotificarRecordatorio = { rec ->
                        Notificaciones.notificarRecordatorioControl(
                            context = this,
                            id = rec.id,
                            titulo = rec.tipoControl,
                            mensaje = rec.mensaje
                        )
                        Toast.makeText(this, "Recordatorio enviado", Toast.LENGTH_SHORT).show()
                    },
                    onNotificarPromocion = { promo ->
                        Notificaciones.notificarPromocionEspecial(
                            context = this,
                            id = promo.id,
                            titulo = promo.titulo,
                            mensaje = "${promo.descripcion} (Usa código: ${promo.codigoPromocional})"
                        )
                        Toast.makeText(this, "Notificación de promoción enviada", Toast.LENGTH_SHORT).show()
                    },
                    onVerSeguimiento = { abrirSeguimiento(it.id) },
                    onVolver = { finish() }
                )
            }
        }
    }
}

package com.example.veterinariaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.veterinariaapp.data.model.EstadoAtencion
import com.example.veterinariaapp.data.model.Pedido
import com.example.veterinariaapp.data.repository.PedidoRepository
import kotlinx.coroutines.launch

/** Estado de la pantalla de seguimiento. */
sealed interface SeguimientoUi {
    data object Cargando : SeguimientoUi
    /** Detalle de un pedido concreto (desde un intent explícito, notificación o deep link). */
    data class Detalle(val pedido: Pedido) : SeguimientoUi
    /** Sin id: lista de pedidos activos (pendientes o en camino). */
    data class Activos(val pedidos: List<Pedido>) : SeguimientoUi
    data class NoEncontrado(val pedidoId: Int) : SeguimientoUi
}

class SeguimientoViewModel(
    private val pedidoRepository: PedidoRepository
) : ViewModel() {

    private val _estado = MutableLiveData<SeguimientoUi>(SeguimientoUi.Cargando)
    val estado: LiveData<SeguimientoUi> = _estado

    private var pedidoId: Int? = null

    fun cargar(id: Int?) {
        pedidoId = id
        refrescar()
    }

    /**
     * Cambio manual de estado (app de ejemplo). Tras guardar, [alCambiar] recibe el estado anterior
     * para que la Activity publique la notificación local y avise del cambio.
     */
    fun cambiarEstado(
        pedido: Pedido,
        nuevoEstado: EstadoAtencion,
        alCambiar: (anterior: EstadoAtencion) -> Unit
    ) {
        if (pedido.estado == nuevoEstado) return
        viewModelScope.launch {
            pedidoRepository.actualizarEstadoPedido(pedido.id, nuevoEstado)
            alCambiar(pedido.estado)
            refrescar()
        }
    }

    fun refrescar() {
        viewModelScope.launch {
            val id = pedidoId
            _estado.value = if (id == null) {
                SeguimientoUi.Activos(
                    pedidoRepository.obtenerPedidos().filter {
                        it.estado == EstadoAtencion.PENDIENTE || it.estado == EstadoAtencion.EN_PROCESO
                    }
                )
            } else {
                pedidoRepository.obtenerPedidoPorId(id)
                    ?.let { SeguimientoUi.Detalle(it) }
                    ?: SeguimientoUi.NoEncontrado(id)
            }
        }
    }
}

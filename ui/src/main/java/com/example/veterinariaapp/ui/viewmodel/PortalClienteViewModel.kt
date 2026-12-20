package com.example.veterinariaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.veterinariaapp.data.model.Cliente
import com.example.veterinariaapp.data.model.Pedido
import com.example.veterinariaapp.data.model.Promocion
import com.example.veterinariaapp.data.model.RecordatorioControl
import com.example.veterinariaapp.data.repository.ClienteRepository
import com.example.veterinariaapp.data.repository.PedidoRepository
import kotlinx.coroutines.launch

data class PortalClienteUiState(
    val clientesDisponibles: List<Cliente> = emptyList(),
    val clienteSeleccionado: Cliente? = null,
    val pedidosActivos: List<Pedido> = emptyList(),
    val historialPedidos: List<Pedido> = emptyList(),
    val recordatorios: List<RecordatorioControl> = emptyList(),
    val promociones: List<Promocion> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null
)

class PortalClienteViewModel(
    private val clienteRepository: ClienteRepository,
    private val pedidoRepository: PedidoRepository
) : ViewModel() {

    private val _uiState = MutableLiveData(PortalClienteUiState())
    val uiState: LiveData<PortalClienteUiState> = _uiState

    private val actual get() = _uiState.value ?: PortalClienteUiState()

    init {
        cargarDatos()
    }

    fun cargarDatos() {
        viewModelScope.launch {
            _uiState.value = actual.copy(cargando = true)
            try {
                val clientes = clienteRepository.obtenerClientes()
                val clienteActual = actual.clienteSeleccionado ?: clientes.firstOrNull()
                val promociones = clienteRepository.obtenerPromociones()

                _uiState.value = actual.copy(
                    clientesDisponibles = clientes,
                    clienteSeleccionado = clienteActual,
                    promociones = promociones,
                    cargando = false
                )
                clienteActual?.let { seleccionarCliente(it) }
            } catch (e: Exception) {
                _uiState.value = actual.copy(cargando = false, error = "Error al cargar portal cliente: ${e.message}")
            }
        }
    }

    fun seleccionarCliente(cliente: Cliente) {
        viewModelScope.launch {
            _uiState.value = actual.copy(cargando = true, clienteSeleccionado = cliente)
            try {
                val todosPedidos = pedidoRepository.obtenerHistorialPorCliente(cliente.id)
                val recordatorios = clienteRepository.obtenerRecordatoriosPorCliente(cliente.id)

                val activos = todosPedidos.filter { it.estado.name == "PENDIENTE" || it.estado.name == "EN_PROCESO" }
                val historial = todosPedidos.filter { it.estado.name == "COMPLETADA" || it.estado.name == "CANCELADA" }

                _uiState.value = actual.copy(
                    clienteSeleccionado = cliente,
                    pedidosActivos = activos,
                    historialPedidos = historial,
                    recordatorios = recordatorios,
                    cargando = false
                )
            } catch (e: Exception) {
                _uiState.value = actual.copy(cargando = false, error = "Error al actualizar datos del cliente: ${e.message}")
            }
        }
    }
}

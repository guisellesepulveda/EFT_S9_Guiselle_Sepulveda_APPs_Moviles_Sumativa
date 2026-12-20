package com.example.veterinariaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.veterinariaapp.data.model.Cliente
import com.example.veterinariaapp.data.model.EstadoAtencion
import com.example.veterinariaapp.data.model.Mascota
import com.example.veterinariaapp.data.model.Pedido
import com.example.veterinariaapp.data.model.ResumenVeterinaria
import com.example.veterinariaapp.data.repository.ClienteRepository
import com.example.veterinariaapp.data.repository.PedidoRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainViewModel(
    private val clienteRepository: ClienteRepository,
    private val pedidoRepository: PedidoRepository
) : ViewModel() {

    private val _clientes = MutableLiveData<List<Cliente>>(emptyList())
    val clientes: LiveData<List<Cliente>> = _clientes

    private val _mascotas = MutableLiveData<List<Mascota>>(emptyList())
    val mascotas: LiveData<List<Mascota>> = _mascotas

    private val _pedidos = MutableLiveData<List<Pedido>>(emptyList())
    val pedidos: LiveData<List<Pedido>> = _pedidos

    private val _resumen = MutableLiveData(ResumenVeterinaria())
    val resumen: LiveData<ResumenVeterinaria> = _resumen

    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    private val _mensajeProgreso = MutableLiveData("Cargando datos...")
    val mensajeProgreso: LiveData<String> = _mensajeProgreso

    private val _errorMensaje = MutableLiveData<String?>(null)
    val errorMensaje: LiveData<String?> = _errorMensaje

    init {
        cargarDatosIniciales()
    }

    fun cargarDatosIniciales() {
        viewModelScope.launch {
            _cargando.value = true
            _mensajeProgreso.value = "Cargando datos de la veterinaria..."
            try {
                val listaClientes = clienteRepository.obtenerClientes()
                val listaMascotas = clienteRepository.obtenerMascotas()
                val listaPedidos = pedidoRepository.obtenerPedidos()

                _mensajeProgreso.value = "Generando resumen..."
                delay(350)

                actualizarEstado(listaClientes, listaMascotas, listaPedidos)
                _errorMensaje.value = null
            } catch (e: Exception) {
                _errorMensaje.value = "Error al cargar datos: ${e.message}"
            } finally {
                _cargando.value = false
            }
        }
    }

    fun refrescarDatos() {
        viewModelScope.launch {
            try {
                val listaClientes = clienteRepository.obtenerClientes()
                val listaMascotas = clienteRepository.obtenerMascotas()
                val listaPedidos = pedidoRepository.obtenerPedidos()
                actualizarEstado(listaClientes, listaMascotas, listaPedidos)
                _errorMensaje.value = null
            } catch (e: Exception) {
                _errorMensaje.value = "Error al actualizar datos: ${e.message}"
            }
        }
    }

    // ---------------------------------------------------------------- Cliente CRUD

    fun agregarCliente(nombre: String, telefono: String, direccion: String) {
        viewModelScope.launch {
            try {
                clienteRepository.agregarCliente(nombre, telefono, direccion)
                refrescarDatos()
            } catch (e: Exception) {
                _errorMensaje.value = "Error al agregar cliente: ${e.message}"
            }
        }
    }

    fun actualizarCliente(clienteId: Int, nombre: String, telefono: String, direccion: String) {
        viewModelScope.launch {
            try {
                clienteRepository.actualizarCliente(clienteId, nombre, telefono, direccion)
                refrescarDatos()
            } catch (e: Exception) {
                _errorMensaje.value = "Error al actualizar cliente: ${e.message}"
            }
        }
    }

    fun eliminarCliente(clienteId: Int) {
        viewModelScope.launch {
            try {
                clienteRepository.eliminarCliente(clienteId)
                refrescarDatos()
            } catch (e: Exception) {
                _errorMensaje.value = "Error al eliminar cliente: ${e.message}"
            }
        }
    }

    // ---------------------------------------------------------------- Mascota CRUD

    fun agregarMascota(nombre: String, especie: String, antecedentes: String, clienteId: Int) {
        viewModelScope.launch {
            try {
                clienteRepository.agregarMascota(nombre, especie, antecedentes, clienteId)
                refrescarDatos()
            } catch (e: Exception) {
                _errorMensaje.value = "Error al agregar mascota: ${e.message}"
            }
        }
    }

    fun actualizarMascota(mascotaId: Int, nombre: String, especie: String, antecedentes: String) {
        viewModelScope.launch {
            try {
                clienteRepository.actualizarMascota(mascotaId, nombre, especie, antecedentes)
                refrescarDatos()
            } catch (e: Exception) {
                _errorMensaje.value = "Error al actualizar mascota: ${e.message}"
            }
        }
    }

    fun eliminarMascota(mascotaId: Int) {
        viewModelScope.launch {
            try {
                clienteRepository.eliminarMascota(mascotaId)
                refrescarDatos()
            } catch (e: Exception) {
                _errorMensaje.value = "Error al eliminar mascota: ${e.message}"
            }
        }
    }

    // ---------------------------------------------------------------- Pedido CRUD

    fun actualizarEstadoPedido(pedidoId: Int, nuevoEstado: EstadoAtencion) {
        viewModelScope.launch {
            try {
                pedidoRepository.actualizarEstadoPedido(pedidoId, nuevoEstado)
                refrescarDatos()
            } catch (e: Exception) {
                _errorMensaje.value = "Error al actualizar estado: ${e.message}"
            }
        }
    }

    fun cancelarPedido(pedidoId: Int) {
        viewModelScope.launch {
            try {
                pedidoRepository.cancelarPedido(pedidoId)
                refrescarDatos()
            } catch (e: Exception) {
                _errorMensaje.value = "Error al cancelar pedido: ${e.message}"
            }
        }
    }

    fun eliminarPedido(pedidoId: Int) {
        viewModelScope.launch {
            try {
                pedidoRepository.eliminarPedido(pedidoId)
                refrescarDatos()
            } catch (e: Exception) {
                _errorMensaje.value = "Error al eliminar atención: ${e.message}"
            }
        }
    }

    fun limpiarError() {
        _errorMensaje.value = null
    }

    private fun actualizarEstado(
        listaClientes: List<Cliente>,
        listaMascotas: List<Mascota>,
        listaPedidos: List<Pedido>
    ) {
        _clientes.value = listaClientes
        _mascotas.value = listaMascotas
        _pedidos.value = listaPedidos
        _resumen.value = ResumenVeterinaria(
            totalClientes = listaClientes.size,
            totalPedidos = listaPedidos.size,
            ultimoCliente = listaClientes.lastOrNull()?.nombreDueno ?: "Sin registros"
        )
    }
}

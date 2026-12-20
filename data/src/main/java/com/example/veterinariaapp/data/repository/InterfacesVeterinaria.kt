package com.example.veterinariaapp.data.repository

import com.example.veterinariaapp.data.model.Cliente
import com.example.veterinariaapp.data.model.EstadoAtencion
import com.example.veterinariaapp.data.model.Mascota
import com.example.veterinariaapp.data.model.Pedido
import com.example.veterinariaapp.data.model.Producto
import com.example.veterinariaapp.data.model.Promocion
import com.example.veterinariaapp.data.model.RecordatorioControl
import com.example.veterinariaapp.data.model.Usuario

interface AuthRepository {
    suspend fun iniciarSesion(usuarioOEmail: String, clave: String): Usuario?
    suspend fun recuperarPassword(usuarioOEmail: String): String
    fun obtenerUsuarioActual(): Usuario?
    fun obtenerVeterinarios(): List<Usuario>
    fun cerrarSesion()
}

interface ClienteRepository {
    suspend fun obtenerClientes(): List<Cliente>
    suspend fun obtenerClientePorId(clienteId: Int): Cliente?
    suspend fun agregarCliente(nombreDueno: String, telefono: String, direccion: String): Cliente
    suspend fun actualizarCliente(clienteId: Int, nombreDueno: String, telefono: String, direccion: String): Boolean
    suspend fun eliminarCliente(clienteId: Int): Boolean

    suspend fun obtenerMascotas(): List<Mascota>
    suspend fun obtenerMascotasPorCliente(clienteId: Int): List<Mascota>
    suspend fun agregarMascota(nombre: String, especie: String, antecedentesRelevantes: String, clienteId: Int): Mascota
    suspend fun actualizarMascota(mascotaId: Int, nombre: String, especie: String, antecedentesRelevantes: String): Boolean
    suspend fun eliminarMascota(mascotaId: Int): Boolean

    suspend fun obtenerPromociones(): List<Promocion>
    suspend fun obtenerRecordatoriosPorCliente(clienteId: Int): List<RecordatorioControl>
}

interface ProductoRepository {
    fun obtenerCatalogo(): List<Producto>
}

interface PedidoRepository {
    suspend fun obtenerPedidos(): List<Pedido>
    suspend fun obtenerPedidoPorId(pedidoId: Int): Pedido?
    suspend fun obtenerHistorialPorCliente(clienteId: Int): List<Pedido>
    suspend fun registrarClienteYConsulta(
        nombreDueno: String,
        telefono: String,
        direccion: String = "",
        nombreMascota: String,
        especie: String,
        antecedentesRelevantes: String = "",
        motivo: String,
        productoSeleccionado: Producto?,
        diagnosticoTratamiento: String = "",
        indicacionesCuidado: String = "",
        veterinarioAsignado: Usuario? = null,
        fechaHoraCita: Long? = null
    ): Pedido
    suspend fun actualizarEstadoPedido(pedidoId: Int, nuevoEstado: EstadoAtencion)
    suspend fun asignarVeterinario(pedidoId: Int, veterinario: Usuario?): Boolean
    suspend fun cancelarPedido(pedidoId: Int)
    suspend fun eliminarPedido(pedidoId: Int): Boolean
}

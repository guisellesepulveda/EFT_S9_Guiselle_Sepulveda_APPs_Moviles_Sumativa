package com.example.veterinariaapp.data.model

import com.example.veterinariaapp.utils.ValidacionesUtils

/** Personal autorizado del sistema (médicos veterinarios, recepcionistas, etc.). */
data class Usuario(
    val id: Int,
    val usuario: String,
    val email: String,
    val password: String,
    val nombre: String,
    val cargo: String
) {
    init {
        ValidacionesUtils.validarTextoNoVacio(usuario, "Usuario")
        ValidacionesUtils.validarTextoNoVacio(nombre, "Nombre del personal")
    }
}

/** Cliente (Tutor del paciente). */
data class Cliente(
    val id: Int,
    val nombreDueno: String,
    val telefono: String,
    val direccion: String = "Sin dirección registrada"
) {
    init {
        ValidacionesUtils.validarTextoNoVacio(nombreDueno, "Nombre del dueño")
        ValidacionesUtils.validarTelefono(telefono)
    }
}

/** Mascota (Paciente). */
data class Mascota(
    val id: Int,
    val nombre: String,
    val especie: String, // Especie / Raza
    val antecedentesRelevantes: String = "Sin antecedentes clínicos previos",
    val clienteId: Int
) {
    init {
        ValidacionesUtils.validarTextoNoVacio(nombre, "Nombre de la mascota")
        ValidacionesUtils.validarTextoNoVacio(especie, "Especie / Raza")
    }
}

data class Producto(
    val id: Int,
    val nombre: String,
    val categoria: String,
    val precio: Int
) {
    init {
        ValidacionesUtils.validarTextoNoVacio(nombre, "Nombre del servicio/producto")
        ValidacionesUtils.validarMontoPositivo(precio, "Precio")
    }
}

/** Promoción especial ofrecida por la veterinaria para fomentar la lealtad del cliente. */
data class Promocion(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val descuento: String,
    val codigoPromocional: String
)

/** Recordatorio de control preventivo o vacuna para un paciente. */
data class RecordatorioControl(
    val id: Int,
    val clienteId: Int,
    val nombreMascota: String,
    val tipoControl: String,
    val fechaSugerida: String,
    val mensaje: String
)

/** Estado de la atención médica o consulta. */
enum class EstadoAtencion(val etiqueta: String) {
    PENDIENTE("En espera"),
    EN_PROCESO("En atención"),
    COMPLETADA("Finalizada"),
    CANCELADA("Cancelada")
}

/** Atención médica o pedido registrado en el sistema. */
data class Pedido(
    val id: Int,
    val cliente: Cliente,
    val mascota: Mascota,
    val productos: List<Producto>,
    val motivoConsulta: String,
    val diagnosticoTratamiento: String = "",
    val indicacionesCuidado: String = "",
    val veterinarioAsignado: Usuario? = null,
    val estado: EstadoAtencion = EstadoAtencion.PENDIENTE,
    /** Fecha y hora agendada de la cita, en milisegundos (null si aún no tiene horario). */
    val fechaHoraCita: Long? = null
) {
    fun calcularTotal(): Int = productos.sumOf { it.precio }
}

data class ResumenVeterinaria(
    val totalClientes: Int = 0,
    val totalPedidos: Int = 0,
    val ultimoCliente: String = "Sin registros"
)

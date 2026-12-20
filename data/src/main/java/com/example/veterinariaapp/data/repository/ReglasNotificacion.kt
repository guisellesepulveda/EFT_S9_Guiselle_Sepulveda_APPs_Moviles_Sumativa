package com.example.veterinariaapp.data.repository

import com.example.veterinariaapp.data.model.EstadoAtencion
import com.example.veterinariaapp.data.model.Pedido

/**
 * Condiciones predefinidas para los avisos automáticos a clientes.
 * Es lógica pura (sin Android) para poder probarla con pruebas unitarias.
 */
object ReglasNotificacion {

    /** Se avisa al cliente cuando faltan 60 minutos o menos para su cita. */
    const val ANTICIPACION_CITA_MS: Long = 60 * 60 * 1000L

    /**
     * Citas a las que corresponde enviar el aviso de "cita próxima":
     * - la atención sigue "En espera" (no empezó, no se finalizó ni se canceló),
     * - tiene fecha y hora agendada,
     * - la cita aún no pasa y falta como máximo [ANTICIPACION_CITA_MS],
     * - y todavía no se le avisó (cada cita se notifica una sola vez).
     */
    fun citasProximasPorNotificar(
        pedidos: List<Pedido>,
        ahora: Long,
        yaNotificadas: Set<Int>
    ): List<Pedido> = pedidos.filter { pedido ->
        val fecha = pedido.fechaHoraCita
        pedido.estado == EstadoAtencion.PENDIENTE &&
            fecha != null &&
            fecha - ahora in 0..ANTICIPACION_CITA_MS &&
            pedido.id !in yaNotificadas
    }
}

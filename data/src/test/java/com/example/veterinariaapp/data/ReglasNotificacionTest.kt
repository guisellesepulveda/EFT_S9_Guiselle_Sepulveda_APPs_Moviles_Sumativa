package com.example.veterinariaapp.data

import com.example.veterinariaapp.data.model.Cliente
import com.example.veterinariaapp.data.model.EstadoAtencion
import com.example.veterinariaapp.data.model.Mascota
import com.example.veterinariaapp.data.model.Pedido
import com.example.veterinariaapp.data.repository.ReglasNotificacion
import org.junit.Assert.assertEquals
import org.junit.Test

/** Condición predefinida del aviso automático de "cita próxima". */
class ReglasNotificacionTest {

    private val ahora = 1_800_000_000_000L
    private val minuto = 60_000L

    private fun pedido(id: Int, enMinutos: Long?, estado: EstadoAtencion = EstadoAtencion.PENDIENTE) = Pedido(
        id = id,
        cliente = Cliente(1, "Camila Rojas", "+56911112222", "Santiago"),
        mascota = Mascota(1, "Max", "Perro", "", 1),
        productos = emptyList(),
        motivoConsulta = "Control",
        estado = estado,
        fechaHoraCita = enMinutos?.let { ahora + it * minuto }
    )

    private fun idsPorNotificar(vararg pedidos: Pedido, yaNotificadas: Set<Int> = emptySet()) =
        ReglasNotificacion.citasProximasPorNotificar(pedidos.toList(), ahora, yaNotificadas).map { it.id }

    @Test
    fun `cita en espera dentro de la proxima hora se notifica`() {
        assertEquals(listOf(1, 2, 3), idsPorNotificar(pedido(1, 0), pedido(2, 30), pedido(3, 60)))
    }

    @Test
    fun `cita lejana o ya pasada no se notifica`() {
        assertEquals(emptyList<Int>(), idsPorNotificar(pedido(1, 61), pedido(2, 24 * 60), pedido(3, -5)))
    }

    @Test
    fun `solo se notifican atenciones en espera`() {
        val ids = idsPorNotificar(
            pedido(1, 30, EstadoAtencion.EN_PROCESO),
            pedido(2, 30, EstadoAtencion.COMPLETADA),
            pedido(3, 30, EstadoAtencion.CANCELADA),
            pedido(4, 30, EstadoAtencion.PENDIENTE)
        )
        assertEquals(listOf(4), ids)
    }

    @Test
    fun `cita sin horario no se notifica`() {
        assertEquals(emptyList<Int>(), idsPorNotificar(pedido(1, null)))
    }

    @Test
    fun `cada cita se notifica una sola vez`() {
        assertEquals(listOf(2), idsPorNotificar(pedido(1, 10), pedido(2, 20), yaNotificadas = setOf(1)))
    }
}

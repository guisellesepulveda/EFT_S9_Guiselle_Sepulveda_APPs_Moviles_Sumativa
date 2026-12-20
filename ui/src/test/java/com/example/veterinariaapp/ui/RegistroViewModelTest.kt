package com.example.veterinariaapp.ui

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.veterinariaapp.data.model.Cliente
import com.example.veterinariaapp.data.model.EstadoAtencion
import com.example.veterinariaapp.data.model.Mascota
import com.example.veterinariaapp.data.model.Pedido
import com.example.veterinariaapp.data.model.Producto
import com.example.veterinariaapp.data.model.Usuario
import com.example.veterinariaapp.data.repository.PedidoRepository
import com.example.veterinariaapp.ui.viewmodel.CampoFormulario
import com.example.veterinariaapp.ui.viewmodel.HorarioCita
import com.example.veterinariaapp.ui.viewmodel.RegistroViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RegistroViewModelTest {

    @get:Rule
    val instantTaskRule = InstantTaskExecutorRule()

    private val servicio = Producto(1, "Consulta General", "Consulta", 18000)

    /** Repositorio falso sin cambios de dispatcher, para que el test sea determinista. */
    private class RepoFalso : PedidoRepository {
        val registrados = mutableListOf<Pedido>()
        override suspend fun obtenerPedidos() = registrados.toList()
        override suspend fun obtenerPedidoPorId(pedidoId: Int) = registrados.firstOrNull { it.id == pedidoId }
        override suspend fun obtenerHistorialPorCliente(clienteId: Int) = registrados.filter { it.cliente.id == clienteId }
        override suspend fun registrarClienteYConsulta(
            nombreDueno: String, telefono: String, direccion: String, nombreMascota: String,
            especie: String, antecedentesRelevantes: String, motivo: String, productoSeleccionado: Producto?,
            diagnosticoTratamiento: String, indicacionesCuidado: String, veterinarioAsignado: Usuario?,
            fechaHoraCita: Long?
        ): Pedido {
            val pedido = Pedido(
                id = 200 + registrados.size,
                cliente = Cliente(1, nombreDueno, telefono, direccion),
                mascota = Mascota(1, nombreMascota, especie, antecedentesRelevantes, 1),
                productos = listOfNotNull(productoSeleccionado),
                motivoConsulta = motivo,
                diagnosticoTratamiento = diagnosticoTratamiento,
                indicacionesCuidado = indicacionesCuidado,
                veterinarioAsignado = veterinarioAsignado,
                fechaHoraCita = fechaHoraCita
            )
            registrados += pedido
            return pedido
        }
        override suspend fun actualizarEstadoPedido(pedidoId: Int, nuevoEstado: EstadoAtencion) = Unit
        override suspend fun asignarVeterinario(pedidoId: Int, veterinario: Usuario?): Boolean = true
        override suspend fun cancelarPedido(pedidoId: Int) = Unit
        override suspend fun eliminarPedido(pedidoId: Int): Boolean {
            return registrados.removeAll { it.id == pedidoId }
        }
    }

    private lateinit var repo: RepoFalso
    private lateinit var vm: RegistroViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repo = RepoFalso()
        vm = RegistroViewModel(repo, reloj = { AHORA })
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun completarFormulario() {
        vm.onServicioChange(servicio)
        vm.onNombreDuenoChange("Ana Perez")
        vm.onTelefonoChange("+56987654321")
        vm.onDireccionChange("Av. Providencia 100")
        vm.onNombreMascotaChange("Kira")
        vm.onEspecieChange("Gato")
        vm.onAntecedentesChange("Saludable")
        vm.onMotivoChange("Vacunacion anual")
        vm.onDiagnosticoChange("Saludable")
        vm.onIndicacionesChange("Reposo")
    }

    @Test
    fun `formulario inicial es invalido y sin errores visibles`() {
        val form = vm.formulario.value!!
        assertFalse(form.esValido)
        assertNull(form.errorVisible(CampoFormulario.DUENO))
    }

    @Test
    fun `error en tiempo real solo en el campo tocado`() {
        vm.onTelefonoChange("12")
        val form = vm.formulario.value!!
        assertNotNull(form.errorVisible(CampoFormulario.TELEFONO))
        assertNull(form.errorVisible(CampoFormulario.DUENO))
    }

    @Test
    fun `formulario completo es valido`() {
        completarFormulario()
        assertTrue(vm.formulario.value!!.esValido)
    }

    @Test
    fun `confirmar invalido marca todos los campos y no registra`() {
        vm.registrarPedido()
        assertTrue(repo.registrados.isEmpty())
        assertNotNull(vm.errorFormulario.value)
        assertNotNull(vm.formulario.value!!.errorVisible(CampoFormulario.DUENO))
    }

    @Test
    fun `confirmar valido registra y limpia el formulario`() {
        completarFormulario()
        var registrado: Pedido? = null
        vm.registrarPedido { registrado = it }

        assertEquals(1, repo.registrados.size)
        assertEquals("Ana Perez", registrado?.cliente?.nombreDueno)
        assertEquals("Saludable", registrado?.diagnosticoTratamiento)
        assertEquals("", vm.formulario.value!!.nombreDueno)
        assertEquals(servicio, vm.formulario.value!!.servicio) // conserva el servicio elegido
    }

    @Test
    fun `el horario elegido define la fecha de la cita`() {
        completarFormulario()
        vm.onHorarioCitaChange(HorarioCita.EN_30_MIN)
        var registrado: Pedido? = null
        vm.registrarPedido { registrado = it }

        assertEquals(AHORA + 30 * 60_000L, registrado?.fechaHoraCita)
    }

    @Test
    fun `por defecto la cita queda para manana`() {
        completarFormulario()
        var registrado: Pedido? = null
        vm.registrarPedido { registrado = it }

        assertEquals(AHORA + 24 * 60 * 60_000L, registrado?.fechaHoraCita)
    }

    private companion object {
        const val AHORA = 1_800_000_000_000L
    }
}

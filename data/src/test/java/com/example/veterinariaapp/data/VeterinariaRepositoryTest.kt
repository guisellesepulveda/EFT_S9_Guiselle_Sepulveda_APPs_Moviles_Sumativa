package com.example.veterinariaapp.data

import com.example.veterinariaapp.data.model.EstadoAtencion
import com.example.veterinariaapp.data.repository.VeterinariaRepositoryImpl
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VeterinariaRepositoryTest {

    private val repo = VeterinariaRepositoryImpl(latenciaMs = 0)

    @Test
    fun `inicio de sesion con credenciales correctas`() = runTest {
        val user = repo.iniciarSesion("admin", "admin123")
        assertNotNull(user)
        assertEquals("Dr. Roberto Gómez", user?.nombre)
    }

    @Test
    fun `inicio de sesion invalido devuelve null`() = runTest {
        val user = repo.iniciarSesion("admin", "clave_incorrecta")
        assertNull(user)
    }

    @Test
    fun `recuperacion de contrasena genera mensaje`() = runTest {
        val msg = repo.recuperarPassword("admin@veterinaria.com")
        assertTrue(msg.contains("Se han enviado"))
    }

    @Test
    fun `datos iniciales disponibles`() = runTest {
        assertEquals(3, repo.obtenerPedidos().size)
        assertEquals(3, repo.obtenerClientes().size)
        assertEquals(4, repo.obtenerCatalogo().size)
    }

    @Test
    fun `obtener pedido por id`() = runTest {
        assertEquals("Matias Soto", repo.obtenerPedidoPorId(102)?.cliente?.nombreDueno)
        assertNull(repo.obtenerPedidoPorId(999))
    }

    @Test
    fun `registrar crea cliente mascota y atencion medica`() = runTest {
        val pedido = repo.registrarClienteYConsulta(
            nombreDueno = "Ana Perez",
            telefono = "+56987654321",
            direccion = "Av. Italia 456",
            nombreMascota = "Kira",
            especie = "Gato - Mestizo",
            antecedentesRelevantes = "Esterilizada",
            motivo = "Vacunacion anual",
            productoSeleccionado = repo.obtenerCatalogo()[1],
            diagnosticoTratamiento = "Examen preliminar normal",
            indicacionesCuidado = "Reposo por 24 horas"
        )
        assertEquals(104, pedido.id)
        assertEquals(EstadoAtencion.PENDIENTE, pedido.estado)
        assertEquals(22000, pedido.calcularTotal())
        assertEquals("Examen preliminar normal", pedido.diagnosticoTratamiento)
        assertNotNull(repo.obtenerPedidoPorId(104))
        assertTrue(repo.obtenerClientes().any { it.nombreDueno == "Ana Perez" })
    }

    @Test(expected = IllegalArgumentException::class)
    fun `registrar sin producto falla`() = runTest {
        repo.registrarClienteYConsulta("Ana Perez", "+56987654321", "Av. Italia 456", "Kira", "Gato", "Ninguno", "Vacuna", null)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `registrar con telefono invalido falla`() = runTest {
        repo.registrarClienteYConsulta("Ana Perez", "12", "Av. Italia 456", "Kira", "Gato", "Ninguno", "Vacuna", repo.obtenerCatalogo()[0])
    }

    @Test
    fun `actualizar y cancelar cambian el estado`() = runTest {
        repo.actualizarEstadoPedido(102, EstadoAtencion.EN_PROCESO)
        assertEquals(EstadoAtencion.EN_PROCESO, repo.obtenerPedidoPorId(102)?.estado)

        repo.cancelarPedido(102)
        assertEquals(EstadoAtencion.CANCELADA, repo.obtenerPedidoPorId(102)?.estado)
    }

    @Test
    fun `eliminar pedido borra la atencion`() = runTest {
        assertTrue(repo.eliminarPedido(101))
        assertNull(repo.obtenerPedidoPorId(101))
        assertEquals(2, repo.obtenerPedidos().size)
    }

    @Test
    fun `crud cliente funciona correctamente`() = runTest {
        val nuevo = repo.agregarCliente("Mario Lopez", "+56977778888", "Calle Falsa 123")
        assertEquals("Mario Lopez", repo.obtenerClientePorId(nuevo.id)?.nombreDueno)

        assertTrue(repo.actualizarCliente(nuevo.id, "Mario Lopez Silva", "+56977778888", "Calle Nueva 456"))
        assertEquals("Mario Lopez Silva", repo.obtenerClientePorId(nuevo.id)?.nombreDueno)

        assertTrue(repo.eliminarCliente(nuevo.id))
        assertNull(repo.obtenerClientePorId(nuevo.id))
    }

    @Test
    fun `crud mascota funciona correctamente`() = runTest {
        val nueva = repo.agregarMascota("Fifi", "Perro - Caniche", "Sin alergias", 1)
        assertEquals("Fifi", repo.obtenerMascotas().firstOrNull { it.id == nueva.id }?.nombre)

        assertTrue(repo.actualizarMascota(nueva.id, "Fifi Jr.", "Perro - Caniche", "Alergia a la pulga"))
        assertEquals("Fifi Jr.", repo.obtenerMascotas().firstOrNull { it.id == nueva.id }?.nombre)

        assertTrue(repo.eliminarMascota(nueva.id))
        assertTrue(repo.obtenerMascotas().none { it.id == nueva.id })
    }
}

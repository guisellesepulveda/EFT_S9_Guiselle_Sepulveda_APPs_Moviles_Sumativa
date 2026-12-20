package com.example.veterinariaapp

import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.PermissionInfo
import android.net.Uri
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.veterinariaapp.data.model.EstadoAtencion
import com.example.veterinariaapp.data.repository.VeterinariaServiceLocator
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de integración de los componentes Android: Content Provider, Service
 * y Broadcast Receiver, conectados a través del repositorio compartido.
 *
 * Cada prueba usa un pedido distinto porque el repositorio es un singleton del proceso.
 */
@RunWith(AndroidJUnit4::class)
class ComponentesAndroidTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val resolver = context.contentResolver
    private val repo = VeterinariaServiceLocator.repositorioCompartido

    private fun esperarHasta(timeoutMs: Long = 10_000, condicion: () -> Boolean) {
        val limite = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < limite) {
            if (condicion()) return
            Thread.sleep(100)
        }
        throw AssertionError("La condición no se cumplió en $timeoutMs ms")
    }

    // ---------------------------------------------------------------- Content Provider

    @Test
    fun provider_consultaTodosLosPedidos() {
        resolver.query(VeterinariaContentProvider.CONTENT_URI, null, null, null, null).use { c ->
            assertNotNull(c)
            assertTrue(c!!.count >= 2)
            assertEquals(VeterinariaContentProvider.COLUMNAS_DEFECTO.toList(), c.columnNames.toList())
        }
    }

    @Test
    fun provider_consultaUnPedidoPorId() {
        resolver.query(VeterinariaContentProvider.uriPedido(102), null, null, null, null).use { c ->
            assertEquals(1, c!!.count)
            c.moveToFirst()
            assertEquals("Matias Soto", c.getString(c.getColumnIndexOrThrow(VeterinariaContentProvider.COL_DUENO)))
        }
    }

    @Test
    fun provider_tiposMime() {
        assertEquals(VeterinariaContentProvider.MIME_LISTA, resolver.getType(VeterinariaContentProvider.CONTENT_URI))
        assertEquals(VeterinariaContentProvider.MIME_ITEM, resolver.getType(VeterinariaContentProvider.uriPedido(101)))
    }

    @Test
    fun provider_actualizaEstado() {
        // Se restaura el estado original para no afectar a las demás pruebas del proceso.
        val original = runBlocking { repo.obtenerPedidoPorId(101) }!!.estado
        try {
            val valores = ContentValues().apply {
                put(VeterinariaContentProvider.COL_ESTADO, EstadoAtencion.CANCELADA.name)
            }
            assertEquals(1, resolver.update(VeterinariaContentProvider.uriPedido(101), valores, null, null))
            assertEquals(EstadoAtencion.CANCELADA, runBlocking { repo.obtenerPedidoPorId(101) }?.estado)
        } finally {
            runBlocking { repo.actualizarEstadoPedido(101, original) }
        }
    }

    @Test
    fun provider_eliminaPedidoPorId() {
        // Se crea una atención propia para no borrar los datos de ejemplo que usan otras pruebas.
        val nuevo = runBlocking {
            repo.registrarClienteYConsulta(
                nombreDueno = "Paciente Prueba",
                telefono = "+56900000000",
                direccion = "Calle Test 123",
                nombreMascota = "Rocky",
                especie = "Perro - Mestizo",
                antecedentesRelevantes = "",
                motivo = "Consulta creada por la prueba",
                productoSeleccionado = repo.obtenerCatalogo().first(),
                diagnosticoTratamiento = "",
                indicacionesCuidado = "",
                veterinarioAsignado = null
            )
        }
        assertEquals(1, resolver.delete(VeterinariaContentProvider.uriPedido(nuevo.id), null, null))
        assertNull(runBlocking { repo.obtenerPedidoPorId(nuevo.id) })
    }

    @Test(expected = UnsupportedOperationException::class)
    fun provider_insertNoSoportado() {
        resolver.insert(VeterinariaContentProvider.CONTENT_URI, ContentValues())
    }

    @Test
    fun provider_protegidoConPermisosPropios() {
        val pm = context.packageManager
        val info = pm.resolveContentProvider(VeterinariaContentProvider.AUTHORITY, 0)!!
        assertEquals("com.example.veterinariaapp.permission.READ_PEDIDOS", info.readPermission)
        assertEquals("com.example.veterinariaapp.permission.WRITE_PEDIDOS", info.writePermission)

        val lectura = pm.getPermissionInfo(info.readPermission, 0)
        val escritura = pm.getPermissionInfo(info.writePermission, 0)
        assertEquals(PermissionInfo.PROTECTION_DANGEROUS, lectura.protection)
        assertEquals(PermissionInfo.PROTECTION_SIGNATURE, escritura.protection)
    }

    // ---------------------------------------------------------------- Service

    @Test
    fun service_llevaElPedidoDeEnCaminoALlegado() {
        // El servicio en primer plano se inicia con la app visible, como en el uso real.
        ActivityScenario.launch(MainActivity::class.java).use {
            NotificacionAtencionService.avanzarReparto(context, pedidoId = 103, demoraMs = 1_500)

            esperarHasta { runBlocking { repo.obtenerPedidoPorId(103) }?.estado == EstadoAtencion.EN_PROCESO }
            esperarHasta { runBlocking { repo.obtenerPedidoPorId(103) }?.estado == EstadoAtencion.COMPLETADA }
        }
    }

    // ---------------------------------------------------------------- Broadcast Receiver

    @Test
    fun receiver_sincronizaAlRecibirLaAccion() {
        val antes = MonitorRed.ultimaSincronizacion.value ?: 0L
        context.sendBroadcast(
            Intent(SincronizacionPedidosReceiver.ACCION_SINCRONIZAR_PEDIDOS).setPackage(context.packageName)
        )
        esperarHasta { (MonitorRed.ultimaSincronizacion.value ?: 0L) > antes }
    }

    @Test
    fun receiver_declaradoConIntentFilter() {
        val intent = Intent(SincronizacionPedidosReceiver.ACCION_SINCRONIZAR_PEDIDOS).setPackage(context.packageName)
        val receptores = context.packageManager.queryBroadcastReceivers(intent, 0)
        assertTrue(receptores.any { it.activityInfo.name == SincronizacionPedidosReceiver::class.java.name })
    }

    // ---------------------------------------------------------------- Intent filter / deep link

    @Test
    fun deepLink_resuelveASeguimiento() {
        listOf(
            "veterinariaapp://confirmacion?id=102",
            "https://veterinariaapp.example.com/confirmacion?id=102"
        ).forEach { enlace ->
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(enlace)).setPackage(context.packageName)
            val actividades = context.packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
            assertTrue(
                "No se resolvió $enlace",
                actividades.any { it.activityInfo.name == SeguimientoAtencionActivity::class.java.name }
            )
            assertEquals(102, SeguimientoAtencionActivity.pedidoIdDesde(intent))
        }
    }
}

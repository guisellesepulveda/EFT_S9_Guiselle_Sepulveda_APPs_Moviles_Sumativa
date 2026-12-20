package com.example.veterinariaapp

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import com.example.veterinariaapp.data.repository.VeterinariaServiceLocator
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Aviso automático de "cita próxima": una atención en espera con cita dentro de la próxima
 * hora genera la notificación; una cita lejana no.
 */
@RunWith(AndroidJUnit4::class)
class NotificacionCitasTest {

    @get:Rule
    val permisos: GrantPermissionRule =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            GrantPermissionRule.grant(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            GrantPermissionRule.grant()
        }

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val repo = VeterinariaServiceLocator.repositorioCompartido
    private val minuto = 60_000L

    private fun registrarCita(mascota: String, enMinutos: Long) = runBlocking {
        repo.registrarClienteYConsulta(
            nombreDueno = "Tutor Prueba",
            telefono = "+56900000001",
            direccion = "Calle Test 1",
            nombreMascota = mascota,
            especie = "Perro - Mestizo",
            antecedentesRelevantes = "",
            motivo = "Control de prueba",
            productoSeleccionado = repo.obtenerCatalogo().first(),
            diagnosticoTratamiento = "",
            indicacionesCuidado = "",
            veterinarioAsignado = null,
            fechaHoraCita = System.currentTimeMillis() + enMinutos * minuto
        )
    }

    /** La publicación de notificaciones es asíncrona: se espera hasta [timeoutMs]. */
    private fun avisoVisiblePara(mascota: String, timeoutMs: Long = 5_000): Boolean {
        val manager = context.getSystemService(NotificationManager::class.java)
        val limite = System.currentTimeMillis() + timeoutMs
        do {
            val visible = manager.activeNotifications.any { sbn ->
                val extras = sbn.notification.extras
                extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() == "⏰ Cita próxima a realizarse" &&
                    extras.getCharSequence(Notification.EXTRA_TEXT)?.contains(mascota) == true
            }
            if (visible) return true
            Thread.sleep(200)
        } while (System.currentTimeMillis() < limite)
        return false
    }

    @Test
    fun citaEnLaProximaHora_generaAvisoUnaSolaVez() {
        val pedido = registrarCita("Pelusa", enMinutos = 20)

        runBlocking { MonitorCitas.revisarAhora(context) }
        assertTrue("Debería verse el aviso de cita próxima", avisoVisiblePara("Pelusa"))

        // Ya se avisó: una segunda revisión no la vuelve a notificar.
        val segundaVuelta = runBlocking { MonitorCitas.revisarAhora(context) }
        assertFalse(pedido.id in segundaVuelta)
    }

    @Test
    fun citaLejana_noGeneraAviso() {
        val pedido = registrarCita("Canela", enMinutos = 5 * 60)

        val notificadas = runBlocking { MonitorCitas.revisarAhora(context) }
        assertFalse(pedido.id in notificadas)
        assertFalse(avisoVisiblePara("Canela", timeoutMs = 1_000))
    }
}

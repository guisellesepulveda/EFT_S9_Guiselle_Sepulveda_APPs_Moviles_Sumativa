package com.example.veterinariaapp.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidacionesUtilsTest {

    @Test
    fun `nombre valido no tiene error`() {
        assertNull(ValidacionesUtils.errorNombre("Camila Rojas"))
        assertNull(ValidacionesUtils.errorNombre("José Peña"))
    }

    @Test
    fun `nombre vacio corto o con numeros tiene error`() {
        assertNotNull(ValidacionesUtils.errorNombre(""))
        assertNotNull(ValidacionesUtils.errorNombre("Al"))
        assertNotNull(ValidacionesUtils.errorNombre("Camila 123"))
    }

    @Test
    fun `telefono valido con y sin prefijo`() {
        assertNull(ValidacionesUtils.errorTelefono("+56912345678"))
        assertNull(ValidacionesUtils.errorTelefono("912345678"))
        assertNull(ValidacionesUtils.errorTelefono("+56 9 1234 5678"))
    }

    @Test
    fun `telefono invalido`() {
        assertNotNull(ValidacionesUtils.errorTelefono(""))
        assertNotNull(ValidacionesUtils.errorTelefono("1234"))
        assertNotNull(ValidacionesUtils.errorTelefono("+56abc12345"))
        assertNotNull(ValidacionesUtils.errorTelefono("1234567890123"))
    }

    @Test
    fun `texto requerido respeta el minimo`() {
        assertNotNull(ValidacionesUtils.errorTextoRequerido("   ", "Motivo"))
        assertNotNull(ValidacionesUtils.errorTextoRequerido("abc", "Motivo", minimo = 5))
        assertNull(ValidacionesUtils.errorTextoRequerido("Control anual", "Motivo", minimo = 5))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `validarTelefono lanza excepcion si es invalido`() {
        ValidacionesUtils.validarTelefono("12")
    }

    @Test
    fun `formatea montos en pesos chilenos`() {
        assertEquals("$ 18.000", ValidacionesUtils.formatearClp(18000))
    }

    @Test
    fun `formatea fecha y hora de la cita`() {
        // 2026-12-18 18:30:00 UTC
        val millis = 1_797_618_600_000L
        assertEquals("18-12-2026 18:30", ValidacionesUtils.formatearFechaHora(millis, java.util.TimeZone.getTimeZone("UTC")))
    }
}
